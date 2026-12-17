param([Parameter(Mandatory=$true)][string]$Scratch)
$ErrorActionPreference = 'Stop'
$source = Join-Path $PSScriptRoot 'DefensiveReview.java'
$journal = Join-Path $Scratch 'findings.csv'
$inputFile = Join-Path $Scratch 'synthetic.txt'
$malformed = Join-Path $Scratch 'malformed.txt'
if (Test-Path -LiteralPath $journal) { throw 'Use a fresh scratch folder.' }
@('outcome=INCONCLUSIVE','http_status=403','authorization=SECRET_MARKER','body=SECRET_MARKER') | Set-Content -LiteralPath $inputFile -Encoding ascii
@('outcome=CONFIRMED','outcome=INCONCLUSIVE') | Set-Content -LiteralPath $malformed -Encoding ascii
function Invoke-Review([int]$Expected, [string[]]$Arguments) {
    $out = & java $source @Arguments
    if ($LASTEXITCODE -ne $Expected) { throw "Unexpected exit code: $LASTEXITCODE" }
    return $out
}
if ((Invoke-Review 0 @('health')) -notlike 'OK*') { throw 'Health failed' }
$id = Invoke-Review 0 @('add',$journal,'ACCESS_CONTROL','MEDIUM',$inputFile)
[void][Guid]::Parse($id)
if ((Invoke-Review 0 @('list',$journal))[-1] -notlike '*,OPEN,INCONCLUSIVE,403,*') { throw 'Projection or persistence failed' }
if ((Get-Content -Raw -LiteralPath $journal) -match 'SECRET_MARKER|authorization|body') { throw 'Unapproved evidence persisted' }
[void](Invoke-Review 2 @('update',$journal,$id,'RESOLVED'))
[void](Invoke-Review 2 @('add',$journal,'ACCESS_CONTROL','MEDIUM',$malformed))
[void](Invoke-Review 2 @('update',$journal,'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa','IN_REVIEW'))
if (@(Get-Content -LiteralPath $journal).Count -ne 1) { throw 'Rejected action changed the journal' }
[void](Invoke-Review 0 @('update',$journal,$id,'IN_REVIEW'))
[void](Invoke-Review 0 @('update',$journal,$id,'RESOLVED'))
if ((Invoke-Review 0 @('list',$journal))[-1] -notlike '*,RESOLVED,INCONCLUSIVE,403,*') { throw 'Resolution failed' }
[void](Invoke-Review 0 @('update',$journal,$id,'OPEN'))
if ((Invoke-Review 0 @('list',$journal))[-1] -notlike '*,OPEN,INCONCLUSIVE,403,*') { throw 'Reopening failed' }
'PASS: health, import, projection, persistence, secret omission, invalid transition, duplicate evidence rejection, unknown ID, remediation and reopening.'
