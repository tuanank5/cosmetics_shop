# Bàn giao nhánh qa/audit

Owner chạy từ thư mục gốc BeautyShop sau khi review danh sách file và từng hunk. Manifest ở `docs/qa/AUDIT/final-review/staged.json` trong working tree gốc. Giữ purge tắt đến khi nguồn bảo lưu và quyền cấp clearance được nghiệm thu.

```powershell
Set-Location -LiteralPath 'target/qa-audit'
$parent = '4fa226210c95a4539ccb4279a2a78df54af7577f'
$tree = 'd78755f2dec54ed0d30093e7c17742cafe446c3e'
if ((git branch --show-current) -ne 'qa/audit') { throw 'Sai branch' }
if ((git rev-parse HEAD) -ne $parent) { throw 'Sai parent' }
if ((git write-tree) -ne $tree) { throw 'Staged tree đã đổi' }
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Kiểm tra staged diff thất bại' }
git diff --cached --name-status
git diff --cached
```

Sau khi duyệt diff, chạy tiếp trong cùng cửa sổ PowerShell.

```powershell
if ((git write-tree) -ne $tree -or (git rev-parse HEAD) -ne $parent -or (git branch --show-current) -ne 'qa/audit') { throw 'Candidate đã đổi' }
git commit -m "Implement Admin audit events and guarded retention"
if ($LASTEXITCODE -ne 0) { throw 'Commit thất bại' }
if ((git rev-parse 'HEAD^{tree}') -ne $tree -or (git rev-parse 'HEAD^') -ne $parent) { throw 'Commit khác candidate' }
git push -u origin qa/audit
if ($LASTEXITCODE -ne 0) { throw 'Push thất bại' }
gh pr create --draft --repo tuanank5/cosmetics_shop --base main --head qa/audit --title "AUDIT: Admin audit events and guarded retention" --body-file docs/qa/AUDIT/final-review/review.md
```
