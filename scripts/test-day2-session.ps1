#requires -Version 7.2
# Render the real model once. Mutations are data only. The verifier gets a Docker
# double that refuses all build, start, exec and teardown commands.
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'day2-session.ps1')
$repository = Split-Path $PSScriptRoot -Parent
$baseline = docker compose --project-name airedd02test --file (Join-Path $repository 'infra/compose.yaml') --profile '*' config --format json
if ($LASTEXITCODE) { throw 'Could not render the test baseline.' }
$baseline = $baseline -join "`n"
Assert-Day2ComposePolicy $baseline 'airedd02test' $repository
Assert-Day2Field @{component='worker'; status='idle'; dispatch=$false} (
    ConvertFrom-Json -AsHashtable -InputObject '{"dispatch":false, "status":"idle", "component":"worker"}'
) 'worker.event'

function Test-Day2Denial([scriptblock]$Change) {
    $calls = [Collections.Generic.List[string]]::new()
    function docker {
        Set-Variable -Name LASTEXITCODE -Value 0 -Scope 1
        if ($args[0] -eq 'context') { return 'npipe:////./pipe/dockerDesktopLinuxEngine' }
        if ($args -notcontains 'config') { $calls.Add('side-effect'); throw 'Unexpected Docker call.' }
        if ($args -contains '--quiet') { return }
        $calls.Add('render')
        $data = ConvertFrom-Json -AsHashtable -InputObject ($baseline.Replace('airedd02test', $args[2]))
        & $Change $data
        ConvertTo-Json -Depth 20 -InputObject $data
    }
    $denied = $false
    try { & (Join-Path $PSScriptRoot 'verify-day2.ps1') }
    catch {
        if ($_.Exception.Message -notmatch '^(Missing|Unexpected) Compose') { throw }
        $denied = $true
    }
    if (!$denied -or ($calls -join ',') -ne 'render') { throw 'Expected rejection before any build or launch.' }
}

$changes = @(
    { param($m) $m.networks.data.internal = $false }
    { param($m) $m.networks.data.external = $true }
    { param($m) $m.services.db.ports = @(@{published = '5432'}) }
    { param($m) $m.services.db.volumes[1].read_only = $false }
    { param($m) $m.services.db.volumes[1].source = 'unexpected' }
    { param($m) $m.volumes.data.name = 'different' }
    { param($m) $m.services.worker.network_mode = 'host' }
    { param($m) $m.services.worker.privileged = $true }
    { param($m) $m.services.worker.volumes = @(@{type = 'bind'}) }
    { param($m) $m.services.worker.cap_drop = @() }
    { param($m) $m.services.migration.networks.other = $null }
    { param($m) $m.services.migration.read_only = $false }
    { param($m) $m.services.migration.build.network = 'default' }
    { param($m) $m.services.migration.security_opt = @() }
    { param($m) $m.services.migration.ports = @(80) }
    { param($m) $m.services.extra = @{} }
    { param($m) $m.services.Remove('db') }
)
foreach ($change in $changes) { Test-Day2Denial $change }
Write-Host "Compose baseline and $($changes.Count) pre-launch denials passed."

function Test-Day2Cleanup([string]$Failure, [bool]$Completed) {
    $calls = [Collections.Generic.List[string]]::new()
    function Invoke-Day2Compose {
        $calls.Add("compose $args")
        if ($Failure -eq 'compose') { throw 'Simulated Compose failure' }
    }
    $process = [pscustomobject]@{ HasExited = $false }
    $process | Add-Member ScriptMethod Kill { if ($Failure -eq 'kill') { throw 'Simulated stop failure' } }
    $process | Add-Member ScriptMethod WaitForExit {
        if ($Failure -eq 'wait') { throw 'Simulated wait failure' }
        return ($Failure -ne 'timeout')
    }
    $process | Add-Member ScriptMethod Dispose {
        $calls.Add('dispose')
        if ($Failure -eq 'dispose') { throw 'Simulated dispose failure' }
    }
    $before = Get-Location
    Push-Location $PSScriptRoot
    $message = ''
    try {
        try { if (!$Completed) { throw 'Original error' } }
        finally { Stop-Day2Session $process $true $Completed }
    } catch { $message = $_.Exception.Message }
    $expected = if (!$Completed) { 'Original error' } elseif ($Failure) { 'Day 2 session cleanup incomplete.' } else { '' }
    if ($message -cne $expected -or (Get-Location).Path -ne $before.Path -or
        ($calls -join ',') -cne 'dispose,compose down --volumes --timeout 10') {
        throw "Cleanup case failed: $Failure, completed=$Completed"
    }
}
foreach ($failure in '', 'kill', 'wait', 'timeout', 'dispose', 'compose') {
    Test-Day2Cleanup $failure $true
    Test-Day2Cleanup $failure $false
}
Write-Host '12 cleanup cases passed (warnings above are simulated).'
