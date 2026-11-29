# Bàn giao qa/voucher

Chạy từ gốc BeautyShop khi owner cho phép phát hành candidate. Manifest local `staged.json` liệt kê 55 blob. Hướng dẫn này và manifest tree nằm ngoài index candidate để tránh tự tham chiếu.

```powershell
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath 'target/qa-voucher'
$parent = '5bdada6bb370b281319ff671fd8a9b62b5673560'
$tree = 'f2f20430fb115c3f97401659ca8c6502de392028'
if ((git branch --show-current) -ne 'qa/voucher') { throw 'Sai nhánh QA' }
if ((git rev-parse HEAD) -ne $parent) { throw 'Sai revision nền' }
git diff --cached --check
if ($LASTEXITCODE -ne 0) { throw 'Staged diff lỗi' }
git diff --cached --name-status
git diff --cached --stat
if ((git write-tree) -ne $tree) { throw 'Sai tree đã review' }
git commit -m "Implement scoped order and shipping vouchers"
if ($LASTEXITCODE -ne 0) { throw 'Commit lỗi' }
if ((git rev-parse 'HEAD^') -ne $parent -or (git rev-parse 'HEAD^{tree}') -ne $tree) { throw 'Sai candidate sau commit' }
git push -u origin qa/voucher
if ($LASTEXITCODE -ne 0) { throw 'Push lỗi' }
gh pr create --draft --repo tuanank5/cosmetics_shop --base main --head qa/voucher --title "VOUCHER · Hai slot giảm giá và kiểm soát quota" --body-file docs/qa/VOUCHER/final-review/review.md
```
