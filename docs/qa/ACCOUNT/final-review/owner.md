# Xuất bản candidate ACCOUNT sau khi owner review

Chạy PowerShell từ root repository. Manifest bàn giao cục bộ nằm cạnh tệp này. Lệnh dừng nếu không đọc được main trên GitHub, parent hoặc staged tree đã đổi.

```powershell
$root = (git rev-parse --show-toplevel)
$m = Get-Content -Raw -Encoding utf8 (Join-Path $root 'docs/qa/ACCOUNT/final-review/staged.json') | ConvertFrom-Json
Set-Location -LiteralPath (Join-Path $root 'target/qa-account')
if ((git branch --show-current) -ne 'qa/account') { throw 'Sai branch' }
$remoteMain = git ls-remote --exit-code origin refs/heads/main
if ($LASTEXITCODE -ne 0 -or ($remoteMain -split '\s+')[0] -ne $m.parent) { throw 'Cần xác minh lại main' }
if ((git rev-parse HEAD) -ne $m.parent -or (git write-tree) -ne $m.tree) { throw 'Parent hoặc staged tree đã đổi' }
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Staged diff có lỗi' }
git diff --cached --stat
git diff --cached
```

Sau khi owner duyệt diff, chạy tiếp trong cùng checkout.

```powershell
git commit -m "feat(account): audit account locks and queue status emails"
if ($LASTEXITCODE -ne 0) { throw 'Commit thất bại' }
if ((git rev-parse 'HEAD^{tree}') -ne $m.tree -or (git rev-parse 'HEAD^') -ne $m.parent) { throw 'Commit khác candidate' }
git push -u origin qa/account
if ($LASTEXITCODE -ne 0) { throw 'Push thất bại' }
gh pr create --draft --base main --head qa/account --title "05-ACCOUNT: khóa/mở, audit và outbox" --body "Owner review ACCOUNT-1–5. Xem docs/qa/ACCOUNT/final-review/review.md và kết quả regression. Gửi SMTP thật và đối soát thủ công chưa mở."
```
