# PERF · Lệnh xuất bản dành cho owner

Biên nhận sau stage ở workspace gốc: [manifest 49 file](staged.json). Tree `bec468760f6bb296a49447241f6cf52ce8ccab75`. Manifest và tệp lệnh này nằm ngoài index vì tham chiếu tree đã chốt. Chỉ chạy khi owner cho phép xuất bản. Bắt đầu từ thư mục gốc BeautyShop.

```powershell
Set-Location -LiteralPath 'target/qa-perf'
$tree = 'bec468760f6bb296a49447241f6cf52ce8ccab75'
$parent = 'e33e4e3e72e23852b8dcc60623da822acd32cae7'
if ((git branch --show-current) -ne 'qa/perf' -or (git rev-parse HEAD) -ne $parent -or
    (git write-tree) -ne $tree) { throw 'Sai nhánh, parent hoặc tree đã review' }
git diff --cached --name-status
git diff --cached --check
if ($LASTEXITCODE) { throw 'Staged diff chưa đạt' }
git commit -m 'PERF: dùng các dòng giỏ đang hiển thị để tính huy hiệu Customer'
if ($LASTEXITCODE -or (git rev-parse 'HEAD^{tree}') -ne $tree) { throw 'Kiểm tra lại commit trước khi push' }
git push -u origin qa/perf
if ($LASTEXITCODE) { throw 'Push chưa thành công' }
gh pr create --draft --base main --head qa/perf --title 'PERF: bỏ truy vấn giỏ trùng khi dựng huy hiệu' --body-file docs/qa/PERF/final-review/review.md
if ($LASTEXITCODE) { throw 'Kiểm tra trạng thái draft PR' }
git rev-parse HEAD
gh pr checks qa/perf --watch
```

Đối chiếu head SHA của PR, CI và tree được nghiệm thu. Chỉ đổi trạng thái sau review, CI và nghiệm thu của owner.
