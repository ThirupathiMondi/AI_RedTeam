#requires -Version 7.2
[CmdletBinding()]
param([switch]$KeepRunning)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$project = 'airedd02' + [guid]::NewGuid().ToString('N')
$compose = @('compose','--project-name',$project,'--file','infra/compose.yaml','--profile','migration')

function Invoke-Day2Compose {
    docker @compose @args
    if ($LASTEXITCODE) { throw "Compose $($args[0]) failed." }
}

function Get-Day2SqlResult([string]$Sql) {
    Invoke-Day2Compose exec -T db psql -X -v ON_ERROR_STOP=1 -U postgres -d assurance -Atc $Sql
}

function Test-Day2Migration([int]$Expected) {
    $lines = $password | docker @compose run --rm --no-deps -T migration
    if ($LASTEXITCODE -ne 0 -or $lines -cnotcontains ('{"schema":"validated","applied":' + $Expected + '}')) {
        throw 'Flyway migration or validation failed.'
    }
    $result = Get-Day2SqlResult "SELECT count(*) FROM flyway_schema_history WHERE version='1' AND success AND checksum IS NOT NULL AND to_regclass('public.audit_event') IS NOT NULL"
    if ($result -ne '1') { throw 'Missing V1 schema or migration history.' }
    Write-Host "Flyway validated V1. Migrations applied: $Expected"
}

function Test-Day2Isolation {
    $worker = Invoke-Day2Compose ps -q worker
    $db = Invoke-Day2Compose ps -q db
    if (!$worker -or !$db) { throw 'Missing project services.' }
    $state = docker inspect --format '{{.State.Running}} {{.HostConfig.NetworkMode}} {{.HostConfig.ReadonlyRootfs}} {{.Config.User}} {{len .Mounts}} {{len .HostConfig.PortBindings}} {{json .HostConfig.CapDrop}} {{json .HostConfig.SecurityOpt}}' $worker
    if ($state -cne 'true none true 10001:10001 0 0 ["ALL"] ["no-new-privileges:true"]') {
        throw 'Worker isolation check failed.'
    }
    $events = @(docker logs $worker)
    if ($LASTEXITCODE -or $events.Count -ne 1 -or $events[0] -cne '{"component":"worker","status":"idle","dispatch":false}') {
        throw 'Expected only the idle worker event.'
    }
    $network = "${project}_data"
    if ((docker network inspect --format '{{.Internal}}' $network) -ne 'true' -or
        (docker inspect --format '{{len .HostConfig.PortBindings}} {{len .NetworkSettings.Networks}} {{.HostConfig.NetworkMode}}' $db) -ne "0 1 $network") {
        throw 'Database network or port check failed.'
    }
    Write-Host 'Worker idle with no network, ports, mounts or capabilities. Database private.'
}

Push-Location $root
$started = $false
$server = $null
try {
    $endpoint = docker context inspect --format '{{.Endpoints.docker.Host}}'
    if ($endpoint -ne 'npipe:////./pipe/dockerDesktopLinuxEngine' -or
        ($env:DOCKER_HOST -and $env:DOCKER_HOST -ne $endpoint)) {
        throw 'This verification script requires the local Docker Desktop Linux engine.'
    }
    if ($env:D02_ADMIN_PASSWORD -or $env:D02_DB_PASSWORD -or (Test-Path .env) -or (Test-Path infra/.env)) {
        throw 'Run in a clean environment without local credential overrides.'
    }
    if ([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners().Port -contains 8080) {
        throw 'Port 8080 is occupied. No existing service will be used.'
    }
    if (!(Test-Path backend/runtime/target/quarkus-app/quarkus-run.jar)) { throw 'Run the Day 2 build first.' }
    Invoke-Day2Compose config --quiet
    Invoke-Day2Compose build worker migration
    $password = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
    try {
        $env:D02_ADMIN_PASSWORD = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
        $env:D02_DB_PASSWORD = $password
        $started = $true
        $timer = [Diagnostics.Stopwatch]::StartNew()
        Invoke-Day2Compose up --wait --wait-timeout 90 -d --no-build db worker
    } finally {
        $env:D02_ADMIN_PASSWORD = $null
        $env:D02_DB_PASSWORD = $null
    }
    Test-Day2Isolation
    if ((Get-Day2SqlResult "SELECT count(*) FROM pg_tables WHERE schemaname='public'") -ne '0') {
        throw 'Expected an empty public schema.'
    }
    Test-Day2Migration 1
    if ((Get-Day2SqlResult "SELECT rolsuper FROM pg_roles WHERE rolname='migration_owner'") -ne 'f') {
        throw 'The migration role must be unprivileged.'
    }
    # The invalid insert must fail. The anonymous block also rolls back on unexpected success.
    $rejectInvalidMetadata = @'
DO $$
BEGIN
    INSERT INTO audit_event (id, actor_id, action, entity_type, entity_id, correlation_id, metadata)
        VALUES (gen_random_uuid(), gen_random_uuid(), 'test', 'test', gen_random_uuid(), gen_random_uuid(), '[]');
    RAISE EXCEPTION 'Invalid audit metadata was accepted';
EXCEPTION WHEN check_violation THEN NULL;
END $$;
'@
    Get-Day2SqlResult $rejectInvalidMetadata | Out-Null
    Write-Host 'Non-superuser migration role and audit constraint verified.'
    $before = Get-Day2SqlResult 'SELECT system_identifier FROM pg_control_system()'
    Invoke-Day2Compose restart db
    Invoke-Day2Compose up --wait --wait-timeout 90 --no-recreate --no-build -d db
    if (!$before -or $before -ne (Get-Day2SqlResult 'SELECT system_identifier FROM pg_control_system()')) {
        throw 'Database identity changed during restart.'
    }
    Test-Day2Migration 0
    $password = $null
    Test-Day2Isolation
    docker @compose run --rm -T --no-deps worker unexpected 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 2) { throw 'Worker did not reject unexpected arguments.' }
    Write-Host 'Worker rejected unexpected arguments.'

    $info = [Diagnostics.ProcessStartInfo]::new()
    $info.FileName = (Get-Command java.exe).Source
    $info.Arguments = '-jar backend/runtime/target/quarkus-app/quarkus-run.jar'
    $info.WorkingDirectory = $root
    $info.CreateNoWindow = $true
    $info.UseShellExecute = $false
    foreach ($key in @($info.Environment.Keys)) {
        if ($key -notin @('SystemRoot','TEMP','TMP')) { $info.Environment.Remove($key) | Out-Null }
    }
    $server = [Diagnostics.Process]::Start($info)
    $wait = [Diagnostics.Stopwatch]::StartNew()
    do {
        if ($server.HasExited) { throw 'Packaged backend failed to start.' }
        Start-Sleep -Milliseconds 250
        $bound = @(Get-NetTCPConnection -OwningProcess $server.Id -State Listen -ErrorAction SilentlyContinue)
    } until ($bound.Count -or $wait.Elapsed.TotalSeconds -ge 30)
    if ($bound.Count -ne 1 -or $bound[0].LocalAddress -ne '127.0.0.1' -or $bound[0].LocalPort -ne 8080) {
        throw 'Unexpected backend or UI listener.'
    }
    $reply = Invoke-RestMethod -NoProxy -MaximumRedirection 0 -TimeoutSec 5 'http://127.0.0.1:8080/q/health'
    if ($reply.status -cne 'UP') { throw 'Backend health failed.' }
    $timer.Stop()
    Write-Host "Local services ready in $($timer.ElapsedMilliseconds) ms including migration and restart."
    Push-Location frontend
    try {
        npm.cmd --offline --no-update-notifier test
        if ($LASTEXITCODE) { throw 'Browser verification failed.' }
    } finally { Pop-Location }
    if ($KeepRunning) { Read-Host 'Open http://127.0.0.1:8080/ locally. Press Enter to end this disposable session' | Out-Null }
} finally {
    $password = $null
    if ($server) {
        if (!$server.HasExited) { $server.Kill(); $server.WaitForExit() }
        $server.Dispose()
    }
    try {
        # Only this invocation's fresh, randomly named Compose project is disposable.
        if ($started) { Invoke-Day2Compose down --volumes --timeout 10 }
    } finally { Pop-Location }
}
