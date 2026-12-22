#requires -Version 7.2
[CmdletBinding()]
param([switch]$Offline)
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
    if ((node --version) -ne 'v26.13.1' -or
        (npm.cmd --offline --no-update-notifier --logs-max=0 --version) -ne '11.20.0') {
        throw 'Check the Node and npm pins in ADR-002.'
    }
    $npmFlags = @('--ignore-scripts','--no-audit','--no-fund','--no-update-notifier','--registry=https://registry.npmjs.org/')
    $mavenFlags = @('-B','-ntp','-C')
    if ($Offline) {
        $npmFlags += '--offline'
        $mavenFlags += '-o'
    }
    Push-Location frontend
    try {
        npm.cmd ci @npmFlags
        if ($LASTEXITCODE) { throw 'Locked npm installation failed.' }
        npm.cmd --offline --no-update-notifier run lint
        if ($LASTEXITCODE) { throw 'ESLint failed.' }
        npm.cmd --offline --no-update-notifier run build
        if ($LASTEXITCODE) { throw 'Frontend type check or production build failed.' }
    } finally { Pop-Location }

    .\mvnw.cmd @mavenFlags clean verify
    if ($LASTEXITCODE) { throw 'Maven verification failed.' }
    $imports = jdeps --print-module-deps worker/target/worker.jar
    if ($LASTEXITCODE -or $imports -cne 'java.base') { throw 'Unexpected worker dependency.' }
    $packages = jar tf worker/target/worker.jar
    if ($LASTEXITCODE -or (($packages -match '\.class$') -join ',') -cne 'local/airedteam/worker/IdleWorker.class') {
        throw 'The idle worker artifact must contain only IdleWorker.'
    }
    Write-Host 'Worker artifact verified. Only IdleWorker and java.base.'
} finally { Pop-Location }
