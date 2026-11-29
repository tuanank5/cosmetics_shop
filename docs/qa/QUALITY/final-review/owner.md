# Bàn giao index cho owner

Tree đã review là `9f973ff3a902967e3f349ffae25fc0b33d98ff6b`, parent `0ed547b5d4c18eab46fb3a194fbbdd327c37d827`. Biên nhận này và [danh sách đủ 20 tệp](staged.json) nằm ở workspace gốc để ghi được SHA sau khi chốt index. Kiểm phạm vi và quét toàn bộ staged blob đạt. Lệnh dưới đây dành cho owner sau khi cho phép xuất bản. Chạy từ thư mục gốc BeautyShop.

```powershell
Set-Location -LiteralPath 'target/qa-quality'
$tree = '9f973ff3a902967e3f349ffae25fc0b33d98ff6b'
if ((git branch --show-current) -ne 'qa/quality' -or
    (git rev-parse HEAD) -ne '0ed547b5d4c18eab46fb3a194fbbdd327c37d827' -or
    (git write-tree) -ne $tree) { throw 'Sai branch, parent hoặc staged tree' }
git diff --cached --check
if ($LASTEXITCODE) { throw 'Lỗi staged diff' }
git diff --cached --name-status
git commit -m 'QUALITY: dùng một lần đọc trạng thái MoMo trên trang chi tiết đơn'
if ($LASTEXITCODE -or (git rev-parse 'HEAD^{tree}') -ne $tree) { throw 'Kiểm lại commit' }
git push -u origin qa/quality
if ($LASTEXITCODE) { throw 'Push chưa thành công' }
gh pr create --draft --base main --head qa/quality --title 'QUALITY: dùng lại trạng thái MoMo trên trang chi tiết đơn' --body-file docs/qa/QUALITY/final-review/review.md
if ($LASTEXITCODE) { throw 'Kiểm tra trạng thái draft PR' }
git rev-parse HEAD
gh pr checks qa/quality --watch
```

Đối chiếu head SHA của PR với commit vừa in và kiểm kết quả workflow trên revision tương ứng. QUALITY vẫn IN_PROGRESS đến khi owner nghiệm thu.
