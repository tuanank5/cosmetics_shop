# Xuất bản candidate ORDER

Chạy trong PowerShell từ gốc BeautyShop khi owner duyệt xuất bản. GitHub HTTPS không truy cập được trong phiên chuẩn bị; kiểm tra main trực tiếp trước khi commit.

```powershell
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath 'target/qa-order'
$parent = '3da645dd76f22b8f83351d63ca419bd5646af6e8'
$tree = 'd8f347e95b1a5b29e1a1caf92741938f043d26e7'
git fetch origin main
if ($LASTEXITCODE -ne 0) { throw 'Chưa xác minh được GitHub main' }
if ((git rev-parse FETCH_HEAD) -ne $parent) { throw 'Main đã thay đổi; dừng để owner quyết định' }
if ((git branch --show-current) -ne 'qa/order' -or (git rev-parse HEAD) -ne $parent) { throw 'Sai nhánh hoặc parent' }
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Staged diff lỗi' }
git diff --cached --name-status
if ((git write-tree) -ne $tree) { throw 'Sai tree đã kiểm' }
git commit -m "Complete customer order filters and safe reorder into cart"
if ($LASTEXITCODE -ne 0) { throw 'Commit lỗi' }
if ((git rev-parse 'HEAD^') -ne $parent -or (git rev-parse 'HEAD^{tree}') -ne $tree) { throw 'Sai revision sau commit' }
git push -u origin qa/order
if ($LASTEXITCODE -ne 0) { throw 'Push lỗi' }
gh pr create --draft --repo tuanank5/cosmetics_shop --base main --head qa/order --title "ORDER · Danh sách đơn và mua lại vào giỏ" --body-file docs/qa/ORDER/final-review/review.md
```
