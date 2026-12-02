# Run after reviewing the task, in a session with normal write access to .git.
# No permissions/config changes, alternate metadata, branch creation or merge.
$ErrorActionPreference='Stop'
function Invoke-UxGit {
    & git @args
    if($LASTEXITCODE -ne 0) {throw 'Git operation failed; preserve current state and inspect its error.'}
}
$uxRoot=& git rev-parse --show-toplevel
if($LASTEXITCODE -ne 0 -or [IO.Path]::GetFullPath($uxRoot) -ine [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))) {throw 'Run in the current repository root.'}
if((& git branch --show-current) -cne 'feat/ai-knowledge-bulk-01') {throw 'Unexpected branch; no switch performed.'}
if((& git remote get-url origin) -cne 'https://github.com/tuanank5/cosmetics_shop.git') {throw 'Unexpected origin.'}
if((& git diff --cached --name-only)) {throw 'Existing staged changes; preserve them and review manually.'}
$uxFiles=@('src/main/resources/static/js/ai-knowledge.js',
    'src/main/resources/static/css/ai-knowledge.css',
    'src/main/resources/templates/admin/chat/knowledge.html',
    'src/test/java/com/beautyshop/service/KienThucBulkMariaDbTest.java',
    'docs/DECISIONS.md','docs/03-roadmap-and-team.md',
    'docs/reviews/AI-KNOWLEDGE-UX-01-chon-hang-loat-bo-loc.md',
    'docs/qa/AI-KNOWLEDGE-UX-01/',
    'docs/reviews/AI-KNOWLEDGE-UX-02-truong-bi-chan.md',
    'docs/qa/AI-KNOWLEDGE-UX-02/')
Invoke-UxGit diff --check
Invoke-UxGit add -- @uxFiles
Invoke-UxGit diff --cached --check
Invoke-UxGit diff --cached --stat
Invoke-UxGit commit -m 'fix(ai): confirm bulk source verification and align knowledge filters'
Invoke-UxGit push origin feat/ai-knowledge-bulk-01
Invoke-UxGit rev-parse HEAD
Invoke-UxGit status --short
