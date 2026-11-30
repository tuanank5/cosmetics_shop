# Run from a network-enabled Windows session after checking external deployment triggers.
$ErrorActionPreference = 'Stop'
$repo = 'tuanank5/cosmetics_shop'
$checkout = (Resolve-Path (Join-Path $PSScriptRoot '../../../target/git-release-stack')).Path
$main = '63f5888773bafc23dd8a294117871a9e460cc570'
$core = '62ee7feb4922875080d9b1bc6074f771ab448877'
$admin = '1ba4a49e58ba40bd8d78924dc59c4a7b7eda466b'
$coreBranch = 'feat/core-01-business-codes'
$adminBranch = 'feat/admin-plus'

function Invoke-GitRelease {
    & git -C $checkout @args
    if ($LASTEXITCODE) { throw 'Git command failed. Review the preceding output.' }
}

function Publish-Branch([string]$branch, [string]$sha) {
    $ref = "refs/heads/$branch"
    if ((Invoke-GitRelease rev-parse $ref) -ne $sha) { throw "Unexpected local SHA for $branch" }
    $remote = Invoke-GitRelease ls-remote --heads origin $ref
    if ($remote) {
        if (($remote -split '\s+')[0] -ne $sha) { throw "Existing remote branch differs: $branch" }
    } else {
        Invoke-GitRelease push origin "${sha}:$ref"
    }
    if (((Invoke-GitRelease ls-remote --heads origin $ref) -split '\s+')[0] -ne $sha) {
        throw "Remote SHA verification failed for $branch"
    }
}

function Open-ReleasePr([string]$branch, [string]$base, [string]$title, [string]$body, [bool]$draft) {
    $json = & gh pr list --repo $repo --state open --head $branch --json url,baseRefName,isDraft,headRepositoryOwner
    if ($LASTEXITCODE) { throw 'Failed to check existing PRs' }
    $existing = @((ConvertFrom-Json $json) | Where-Object { $_.headRepositoryOwner.login -eq 'tuanank5' })
    if ($existing.Count) {
        if ($existing.Count -ne 1 -or $existing[0].baseRefName -ne $base -or ($draft -and !$existing[0].isDraft)) {
            throw "Review existing PR for $branch"
        }
        $existing[0].url
        return
    }
    $options = @('pr','create','--repo',$repo,'--base',$base,'--head',$branch,'--title',$title,
        '--body-file',(Join-Path $PSScriptRoot $body))
    if ($draft) { $options += '--draft' }
    & gh @options
    if ($LASTEXITCODE) { throw "Failed to open PR for $branch" }
}

if ((Invoke-GitRelease remote get-url --push origin) -ne "https://github.com/$repo.git") { throw 'Unexpected push remote' }
& gh auth status --hostname github.com
if ($LASTEXITCODE) { throw 'GitHub CLI authentication is required' }
if (((Invoke-GitRelease ls-remote origin refs/heads/main) -split '\s+')[0] -ne $main) { throw 'main changed. Review the baseline before publishing.' }
if ((Invoke-GitRelease rev-parse "$core^") -ne $main -or (Invoke-GitRelease merge-base $core $admin) -ne $core -or
    (Invoke-GitRelease rev-list --count "$core..$admin") -ne '5') { throw 'Unexpected branch ancestry' }
Publish-Branch $coreBranch $core
Open-ReleasePr $coreBranch 'main' 'CORE-01 · Mã nghiệp vụ và Flyway V15–V16' 'core-pr.md' $false
Publish-Branch $adminBranch $admin
Open-ReleasePr $adminBranch $coreBranch 'ADMIN-PLUS · Voucher, quyền Admin, chiến dịch email và backup' 'admin-pr.md' $true
