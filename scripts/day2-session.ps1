# Day 2 has a closed, disposable topology. Compare typed values, ignoring JSON
# object order. Report only the expected field path, never a rendered value.
function Assert-Day2Field($Expected, $Actual, [string]$Path) {
    if ($Expected -is [System.Collections.IDictionary]) {
        if ($Actual -isnot [System.Collections.IDictionary] -or
            $Actual.psbase.Count -ne $Expected.Count) { throw "Unexpected Compose fields at $Path" }
        foreach ($key in $Expected.Keys) {
            if ($Actual.psbase.Keys -cnotcontains $key) { throw "Missing Compose field at $Path.$key" }
            Assert-Day2Field $Expected[$key] $Actual[$key] "$Path.$key"
        }
    } elseif ($Expected -is [array]) {
        if ($Actual -isnot [array] -or $Actual.Length -ne $Expected.Length) {
            throw "Unexpected Compose list at $Path"
        }
        for ($i = 0; $i -lt $Expected.Length; $i++) {
            Assert-Day2Field $Expected[$i] $Actual[$i] "$Path[$i]"
        }
    } elseif (![object]::Equals($Expected, $Actual)) {
        throw "Unexpected Compose value at $Path"
    }
}

function Assert-Day2ComposePolicy([string]$Json, [string]$ProjectName, [string]$Repository) {
    try {
        $model = ConvertFrom-Json -AsHashtable -NoEnumerate -InputObject $Json -ErrorAction Stop
    } catch { throw 'Cannot parse the resolved Compose model.' }

    # Pin the reviewed Compose 5.8.1 representation independently of the input YAML.
    # Closed keys exclude ports, extra capabilities, devices and host namespace access.
    $base = @{ platform = 'linux/amd64'; command = $null; entrypoint = $null }
    $java = $base + @{
        cap_drop = @('ALL'); read_only = $true; security_opt = @('no-new-privileges:true')
    }
    $build = @{ context = $Repository; dockerfile = 'infra/Dockerfile'; network = 'none' }
    $private = @{ data = $null }
    $expected = @{
        name = $ProjectName
        networks = @{ data = @{ name = "${ProjectName}_data"; internal = $true; ipam = @{} } }
        volumes = @{ data = @{ name = "${ProjectName}_data" } }
        secrets = @{
            admin_password = @{ name = "${ProjectName}_admin_password"; environment = 'D02_ADMIN_PASSWORD' }
            db_password = @{ name = "${ProjectName}_db_password"; environment = 'D02_DB_PASSWORD' }
        }
        services = @{
            worker = $java + @{
                build = $build + @{ target = 'worker' }
                network_mode = 'none'; mem_limit = '134217728'; pids_limit = 80L
            }
            migration = $java + @{
                build = $build + @{ target = 'migration' }
                networks = $private; profiles = @('migration'); tmpfs = @('/tmp')
                depends_on = @{ db = @{ condition = 'service_healthy'; required = $true } }
            }
            db = $base + @{
                image = 'postgres:17.12@sha256:453e9d90d9d4b57b9d83871a4dcbf0e1f54e1e5b86d7fbe88164610933e64d66'
                networks = $private
                environment = @{
                    POSTGRES_DB = 'assurance'; POSTGRES_INITDB_ARGS = '--auth-host=scram-sha-256'
                    POSTGRES_PASSWORD_FILE = '/run/secrets/admin_password'
                }
                secrets = @(
                    @{ source = 'admin_password'; target = '/run/secrets/admin_password' }
                    @{ source = 'db_password'; target = '/run/secrets/db_password' }
                )
                volumes = @(
                    @{ type = 'volume'; source = 'data'; target = '/var/lib/postgresql/data'; volume = @{} }
                    @{ type = 'bind'; source = (Join-Path $Repository 'infra/init.sql')
                       target = '/docker-entrypoint-initdb.d/01-owner.sql'; read_only = $true; bind = @{} }
                )
                healthcheck = @{
                    test = @('CMD','pg_isready','-h','127.0.0.1','-U','postgres','-d','assurance')
                    interval = '2s'; timeout = '3s'; retries = 30L
                }
            }
        }
    }
    Assert-Day2Field $expected $model 'project'
}

function Stop-Day2Session($Server, [bool]$Started, [bool]$Completed) {
    # Always attempt every independent cleanup. Preserve the original exception
    # when verification itself failed and avoid printing process or Docker details.
    $failed = $false
    try {
        if ($Server) {
            try {
                if (!$Server.HasExited) {
                    $Server.Kill()
                    if (!$Server.WaitForExit(10000)) { throw 'Process stop timed out.' }
                }
            } catch { $failed = $true; Write-Warning 'Backend stop failed.' }
            try { $Server.Dispose() }
            catch { $failed = $true; Write-Warning 'Backend handle cleanup failed.' }
        }
    } finally {
        try {
            # Only the randomly named project created by this invocation is disposable.
            if ($Started) { Invoke-Day2Compose down --volumes --timeout 10 }
        } catch { $failed = $true; Write-Warning 'Disposable project cleanup failed.' }
        finally { Pop-Location }
    }
    if ($Completed -and $failed) { throw 'Day 2 session cleanup incomplete.' }
}
