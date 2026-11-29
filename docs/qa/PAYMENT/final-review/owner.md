# Xuất bản PAYMENT sau khi owner duyệt

Bắt đầu ở thư mục gốc BeautyShop. Nhánh QA có 24 tệp trong index. Kiểm tra parent, tên nhánh và tree trước khi commit. Biên nhận chứa Git blob ID và SHA-256 của từng tệp. [Manifest](staged.json)

```powershell
Set-Location -LiteralPath 'target/qa-payment'
$parent = '98d2fa3da4e10ae030f99c3e9a5899de17e2cf28'
$tree = 'f390fbe1fa14e934d92abc969ae5f675d1abb559'
if ((git branch --show-current) -ne 'qa/payment' -or (git rev-parse HEAD) -ne $parent -or (git write-tree) -ne $tree) { throw 'Sai nhánh, parent hoặc staged tree' }
git diff --cached --check
if ($LASTEXITCODE) { throw 'Staged diff check thất bại' }
git diff --cached --name-status
git commit -m 'PAYMENT: hiển thị lịch sử từng lần thanh toán theo quyền'
if ($LASTEXITCODE -or (git rev-parse 'HEAD^{tree}') -ne $tree -or (git rev-parse 'HEAD^') -ne $parent) { throw 'Kiểm tra lại commit' }
git push -u origin qa/payment
if ($LASTEXITCODE) { throw 'Push chưa thành công' }
gh pr create --draft --repo tuanank5/cosmetics_shop --head qa/payment --base main --title 'PAYMENT: lịch sử từng lần thanh toán theo quyền' --body-file docs/qa/PAYMENT/final-review/review.md
```

Local root giữ manifest và hướng dẫn xuất bản ngoài staged tree vì cả hai tham chiếu chính SHA của tree. Sổ tiến độ trong clone lấy từ parent và chỉ ghép dòng PAYMENT cùng nhật ký PAYMENT-FINAL. Những hunk nghiệm thu AUTH, QUALITY và PERF, roadmap hỗn hợp, tài liệu đồ án, dữ liệu database, cache và backup đều ở ngoài phạm vi stage.
