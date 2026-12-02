[CmdletBinding()]
param([string]$JavaHome='C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot')

# Run in the owner's normal Windows PowerShell after reviewing commit-files.txt.
# No ACL/config changes, alternate Git metadata, stash, reset, clean or force push.
$ErrorActionPreference='Stop'
function Invoke-TaskGit {
    $nativePreference=$ErrorActionPreference
    try {$ErrorActionPreference='Continue'; & git @args; $nativeExit=$LASTEXITCODE}
    finally {$ErrorActionPreference=$nativePreference}
    if($nativeExit -ne 0) {throw "Git stopped (exit $nativeExit): git $($args -join ' '). Preserve the current state and resolve the reported issue in this repository."}
}
function Invoke-TaskGh {
    $nativePreference=$ErrorActionPreference
    try {$ErrorActionPreference='Continue'; & gh @args; $nativeExit=$LASTEXITCODE}
    finally {$ErrorActionPreference=$nativePreference}
    if($nativeExit -ne 0) {throw "GitHub CLI stopped (exit $nativeExit): gh $($args -join ' '). Inspect actual remote state before retrying."}
}
$releaseRoot=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
if($releaseRoot -ine 'E:\Nam 4 HK 1\WWW\cosmetics_shop') {throw 'Unexpected repository location.'}
Push-Location $releaseRoot
try {
    $gitRoot=& git rev-parse --show-toplevel
    if($LASTEXITCODE -ne 0 -or [IO.Path]::GetFullPath($gitRoot) -ine $releaseRoot) {throw 'Unexpected Git root.'}
    if((& git remote get-url origin) -cne 'https://github.com/tuanank5/cosmetics_shop.git') {throw 'Unexpected origin.'}
    if((& git diff --cached --name-only)) {throw 'Existing staged changes detected; leave them intact and review before running this script.'}
    $releaseBranch=& git branch --show-current
    if($releaseBranch -eq 'main') {
        Invoke-TaskGit switch -c feat/ai-knowledge-bulk-01
    } elseif($releaseBranch -ne 'feat/ai-knowledge-bulk-01') {throw 'Run from main or the intended feature branch.'}

    $releaseFiles=@(Get-Content -LiteralPath (Join-Path $PSScriptRoot 'commit-files.txt') -Encoding UTF8 | Where-Object {$_})
    if(!$releaseFiles.Count) {throw 'Empty task allowlist.'}
    foreach($releaseFile in $releaseFiles) {
        $releaseResolved=[IO.Path]::GetFullPath((Join-Path $releaseRoot $releaseFile))
        if($releaseFile -match '(^[./\\]|:|(^|/)\.git(/|$)|(^|/)\.env)' -or
            !$releaseResolved.StartsWith($releaseRoot+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase) -or
            !(Test-Path -LiteralPath $releaseResolved -PathType Leaf)) {throw "Invalid task path: $releaseFile"}
    }
    Invoke-TaskGit add -- @releaseFiles
    $releaseStaged=@(& git diff --cached --name-only)
    if(@($releaseStaged | Where-Object {$_ -cnotin $releaseFiles}).Count) {throw 'A staged path is outside this task allowlist.'}
    Invoke-TaskGit diff --cached --check
    Invoke-TaskGit diff --cached --stat
    if($releaseStaged.Count) {Invoke-TaskGit commit -m 'feat(ai): bulk knowledge review with source confirmation and QA'}
    $releasePreserved=& git rev-parse HEAD
    Write-Output "Preserved task commit: $releasePreserved"

    # Preserve the task commit before fetching or integrating newer main.
    Invoke-TaskGit fetch origin
    Invoke-TaskGit merge --no-edit origin/main
    # A conflicting merge stops here without deleting/stashing local files. Resolve it
    # in this checkout, commit the resolution, and rerun the remaining verification/publish steps.
    $releaseLabel='post-merge-'+(Get-Date).ToUniversalTime().ToString('yyyyMMddHHmmss')
    & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'verify.ps1') -Mode Full -RunLabel $releaseLabel -JavaHome $JavaHome
    if($LASTEXITCODE -ne 0) {throw 'Post-merge Maven tests failed; feature commit remains preserved.'}
    & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $PSScriptRoot 'verify.ps1') -Mode Package -RunLabel $releaseLabel -JavaHome $JavaHome
    if($LASTEXITCODE -ne 0) {throw 'Post-merge package failed; do not publish.'}
    $releaseEvidence=@("docs/qa/AI-KNOWLEDGE-BULK-02/full-$releaseLabel-tests.txt",
        "docs/qa/AI-KNOWLEDGE-BULK-02/package-$releaseLabel-tests.txt")
    if((& git diff --cached --name-only)) {throw 'Unexpected staged changes appeared during verification; leave them intact for owner review.'}
    Invoke-TaskGit add -- @releaseEvidence
    Invoke-TaskGit diff --cached --check
    Invoke-TaskGit commit -m 'docs(qa): record post-merge bulk knowledge verification'
    Invoke-TaskGit push --set-upstream origin feat/ai-knowledge-bulk-01

    $releasePrJson=Invoke-TaskGh pr list --head feat/ai-knowledge-bulk-01 --base main --state open --json url,isDraft
    $releasePrs=@($releasePrJson | ConvertFrom-Json)
    if($releasePrs.Count -gt 1) {throw 'Multiple matching PRs require review.'}
    if($releasePrs.Count -eq 1) {
        if(!$releasePrs[0].isDraft) {throw 'Matching PR is not a draft; leave its state intact for owner review.'}
        $releasePrUrl=$releasePrs[0].url
    } else {
        $releasePrUrl=Invoke-TaskGh pr create --draft --base main --head feat/ai-knowledge-bulk-01 --title 'feat(ai): bulk knowledge review with source confirmation' --body-file (Join-Path $PSScriptRoot 'draft-pr-body.md')
    }
    Write-Output "Draft PR: $releasePrUrl"
    Invoke-TaskGit rev-parse HEAD
    Invoke-TaskGit show --format=fuller --stat HEAD
    Invoke-TaskGit status --short
    # Checks may still be pending or not yet scheduled. Report their actual returned state.
    try {
        $ErrorActionPreference='Continue'
        & gh pr checks $releasePrUrl
        Write-Output "GitHub checks query exit code: $LASTEXITCODE"
    } finally {$ErrorActionPreference='Stop'}
} finally {Pop-Location}
