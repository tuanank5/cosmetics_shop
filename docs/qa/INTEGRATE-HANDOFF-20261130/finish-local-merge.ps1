# Run this in the original cosmetics_shop_sync checkout. This step is offline.
$ErrorActionPreference = 'Stop'
function Invoke-RepoGit {
    & git @args
    if ($LASTEXITCODE) { throw "Git command failed: $($args[0])" }
}
$branch = 'integrate/handoff-20261130'
$base = 'b5d48c01e1fd0edec449a6e79ca2e7e101a1b626'
$handoff = 'd8b64cc519635a864c18154b997303f489c5d1f8'
$tree = '543374d9799e50d799335ac890c6575fc0be1da1'
$files = [ordered]@{
    'docs/03-roadmap-and-team.md' = 'C5A297A6C1E83307F133E26FF2B2572B4EA44C02337BBF9C4CEF25F75036A364'
    'src/main/resources/templates/auth/account.html' = '06D964B4B6497A5D67761867675A31643E325E2539D189C8A7DE4A78BE775130'
}
if ((Invoke-RepoGit branch --show-current) -ne $branch -or (Invoke-RepoGit rev-parse HEAD) -ne $base -or
    (Invoke-RepoGit rev-parse MERGE_HEAD) -ne $handoff) { throw 'The local merge has changed. Review manually.' }
$changed = @(Invoke-RepoGit diff --name-only | Sort-Object -Unique)
if ($changed.Count -ne 2 -or @(Compare-Object @($files.Keys) $changed).Count) { throw 'Unexpected unstaged changes.' }
foreach ($file in $files.Keys) {
    if ((Get-FileHash -LiteralPath $file).Hash -ne $files[$file]) { throw "Local edits detected in $file" }
}
$testedRepo = (Resolve-Path (Join-Path $PSScriptRoot '../../../target/integrate-handoff-20261130')).Path
Invoke-RepoGit fetch --no-tags $testedRepo "refs/heads/$branch"
$commit = Invoke-RepoGit rev-parse FETCH_HEAD
if ($commit -ne 'ff6579054e2da2e45eabaad6f4ce59e4703a467b' -or
    (Invoke-RepoGit rev-parse "$commit^{tree}") -ne $tree -or
    (Invoke-RepoGit show -s --format=%P $commit) -ne "$base $handoff") { throw 'Tested resolution changed.' }
foreach ($file in $files.Keys) { Invoke-RepoGit restore "--source=$commit" --staged --worktree -- $file }
if ((Invoke-RepoGit write-tree) -ne $tree) { throw 'Staged files differ. Review before continuing.' }
Invoke-RepoGit diff --quiet
Invoke-RepoGit update-ref "refs/heads/$branch" $commit $base
Invoke-RepoGit merge --quit
Invoke-RepoGit status --short --branch
