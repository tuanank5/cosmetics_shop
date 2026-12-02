param(
    [Parameter(Mandatory)]
    [ValidatePattern('^beautyshop_demo(?:_[a-z0-9]+)?$')]
    [string] $Database,
    [Parameter(Mandatory)]
    [string] $User,
    [ValidateRange(1, 65535)]
    [int] $Port = 3306,
    [string] $Client = 'mariadb.exe',
    [switch] $DockerTeam,
    [switch] $ImagesOnly
)

$ErrorActionPreference = 'Stop'
if (-not $env:DB_PASSWORD) { throw 'Set DB_PASSWORD for the local demo database.' }
$server = '127.0.0.1'
if ($DockerTeam) {
    . (Join-Path $PSScriptRoot 'docker-team-seed-target.ps1')
    $server = Get-BeautyShopTeamSeedServer $Database $User $Port
}
$csv = Join-Path $PSScriptRoot '../../docs/data/product-research.csv'
$rows = @(Import-Csv -LiteralPath $csv -Encoding UTF8 | Where-Object verified -eq 'yes')
$imageRoot = Join-Path $PSScriptRoot '../../assets-raw/products'
$manifestPath = Join-Path $imageRoot 'manifest.json'
$imageBySku = @{}
if (Test-Path -LiteralPath $manifestPath -PathType Leaf) {
    $entries = Get-Content -LiteralPath $manifestPath -Raw -Encoding UTF8 | ConvertFrom-Json
    foreach ($entry in $entries) {
        if ($entry.status -ne 'AI_ILLUSTRATION' -or $entry.sku -notmatch '^DEMO-[0-9]{3}(?:-[A-Z])?$' -or
            $entry.image -cne "assets-raw/products/$($entry.sku)/main.png") {
            throw "Invalid product image manifest entry: $($entry.sku)"
        }
        $file = Join-Path (Join-Path $imageRoot $entry.sku) 'main.png'
        if (-not (Test-Path -LiteralPath $file -PathType Leaf)) { throw "Product image missing for $($entry.sku)" }
        if ($imageBySku.ContainsKey($entry.sku)) { throw "Duplicate manifest SKU: $($entry.sku)" }
        $imageBySku[$entry.sku] = "/product-images/$($entry.sku)/main.png"
    }
}
$products = @($rows | Group-Object research_id)
if ($products.Count -lt 30 -or $products.Count -gt 50) { throw 'Expected 30 to 50 sourced products.' }
if (($rows.variant_sku | Sort-Object -Unique).Count -ne $rows.Count) { throw 'Duplicate demo SKU.' }

function SqlText([string] $Value) {
    $hex = -join ([Text.Encoding]::UTF8.GetBytes($Value) | ForEach-Object { $_.ToString('x2') })
    return "CONVERT(X'$hex' USING utf8mb4)"
}

# Demo SKU illustrations are served from the configured external product-image directory.
function ImageSql([string] $Path) {
    if ([string]::IsNullOrWhiteSpace($Path)) { return 'NULL' }
    if ($Path -cnotmatch '^/product-images/DEMO-[0-9]{3}(?:-[A-Z])?/main\.png$') { throw "Invalid image_path: $Path" }
    $sku = [IO.Path]::GetFileName([IO.Path]::GetDirectoryName($Path))
    $file = Join-Path (Join-Path $imageRoot $sku) 'main.png'
    if (-not (Test-Path -LiteralPath $file -PathType Leaf)) { throw "Product image not found: $Path" }
    return "'$Path'"
}

function Slug([string] $Value) {
    $ascii = $Value.Normalize([Text.NormalizationForm]::FormD).ToLowerInvariant() -replace '\p{Mn}', ''
    $ascii = $ascii.Replace([char]0x0111, [char]'d')
    return 'demo-' + ($ascii -replace '[^a-z0-9]+', '-').Trim('-')
}

$statements = [Collections.Generic.List[string]]::new()
$statements.Add('START TRANSACTION;')
if ($ImagesOnly -and ($rows.Count -ne 32 -or $products.Count -ne 31 -or $imageBySku.Count -ne 32)) {
    throw 'IMG-35 requires the complete verified catalog and image manifest.'
}
foreach ($product in $products) {
    $row = $product.Group[0]
    $id = $row.research_id.ToLowerInvariant()
    if ($id -notmatch '^r[0-9]{3}$') { throw "Invalid product ID: $id" }
    $slug = "demo-$id"
    if ($ImagesOnly) {
        foreach ($variant in $product.Group) {
            $sku = $variant.variant_sku
            if (!$imageBySku.ContainsKey($sku)) { throw "Missing manifest SKU: $sku" }
            $image = ImageSql $imageBySku[$sku]
            $statements.Add("UPDATE bien_the_san_pham b JOIN san_pham s USING(ma_san_pham) SET b.url_hinh_anh=$image WHERE BINARY b.sku='$sku' AND s.duong_dan='$slug' AND (b.url_hinh_anh IS NULL OR b.url_hinh_anh LIKE '/img/products/%');")
        }
        continue
    }
    $brand = SqlText $row.brand
    $category = SqlText $row.category
    $brandSlug = SqlText (Slug $row.brand)
    $categorySlug = SqlText (Slug $row.category)
    $name = SqlText $row.product_name
    $description = SqlText ("{0} Giá và tồn dùng cho demo. Nguồn đối chiếu: {1} ({2})." -f $row.description, $row.source_url, $row.reviewed_at)
    $ingredients = if ($row.ingredients) { SqlText $row.ingredients } else { 'NULL' }
    $usage = if ($row.usage) { SqlText $row.usage } else { 'NULL' }
    $skin = if ($row.skin_type) { SqlText $row.skin_type } else { 'NULL' }
    $statements.Add("INSERT INTO danh_muc (ten_danh_muc, duong_dan) VALUES ($category, $categorySlug) ON DUPLICATE KEY UPDATE ma_danh_muc=ma_danh_muc;")
    $statements.Add("INSERT INTO thuong_hieu (ten_thuong_hieu, duong_dan) VALUES ($brand, $brandSlug) ON DUPLICATE KEY UPDATE ma_thuong_hieu=ma_thuong_hieu;")
    $statements.Add(@"
INSERT INTO san_pham (ma_danh_muc, ma_thuong_hieu, ten_san_pham, duong_dan, mo_ta, thanh_phan, loai_da_phu_hop, huong_dan_su_dung)
SELECT dm.ma_danh_muc, th.ma_thuong_hieu, $name, '$slug', $description, $ingredients, $skin, $usage
FROM danh_muc dm CROSS JOIN thuong_hieu th
WHERE dm.duong_dan=$categorySlug AND th.duong_dan=$brandSlug
ON DUPLICATE KEY UPDATE ma_san_pham=ma_san_pham;
"@)
    foreach ($variant in $product.Group) {
        if ($variant.variant_sku -notmatch '^DEMO-[0-9]{3}(?:-[A-Z])?$' -or
            $variant.demo_price_vnd -notmatch '^[1-9][0-9]{0,8}$' -or
            $variant.source_url -notmatch '^https://' -or $variant.reviewed_at -notmatch '^\d{4}-\d{2}-\d{2}$') {
            throw "Invalid source or demo SKU: $($variant.variant_sku)"
        }
        $label = SqlText $variant.variant_label
        $sku = $variant.variant_sku
        $price = $variant.demo_price_vnd
        $stock = switch ($sku) { 'DEMO-013' { 0 } 'DEMO-004' { 1 } default { 12 } }
        $image = 'NULL'
        if ($imageBySku.ContainsKey($sku)) { $image = ImageSql $imageBySku[$sku] }
        # Re-running the seed refreshes demo images only; an Admin-uploaded /uploads/sku image is never overwritten.
        $statements.Add(@"
INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho, url_hinh_anh)
SELECT sp.ma_san_pham, '$sku', $label, $price, $stock, $image FROM san_pham sp WHERE sp.duong_dan='$slug'
ON DUPLICATE KEY UPDATE url_hinh_anh = IF(url_hinh_anh IS NULL OR url_hinh_anh LIKE '/img/products/%', VALUES(url_hinh_anh), url_hinh_anh);
"@)
    }
}
if (!$ImagesOnly) { $statements.Add(@'
INSERT INTO phieu_giam_gia (ma_ap_dung, loai_giam_gia, gia_tri_giam, muc_giam_toi_da, don_toi_thieu,
    gioi_han_su_dung, bat_dau_luc, ket_thuc_luc)
VALUES ('DEMO10', 'PERCENT', 10, 50000, 200000, 20, TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) - INTERVAL 1 DAY, TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) + INTERVAL 30 DAY)
ON DUPLICATE KEY UPDATE ma_phieu_giam_gia=ma_phieu_giam_gia;
'@)
}
$statements.Add('COMMIT;')

$oldPassword = $env:MYSQL_PWD
try {
    $env:MYSQL_PWD = $env:DB_PASSWORD
    $statements -join "`n" | & $Client --no-defaults --protocol=tcp --skip-ssl -h $server -P $Port -u $User --default-character-set=utf8mb4 $Database
    if ($LASTEXITCODE -ne 0) { throw "MariaDB seed failed (exit $LASTEXITCODE)." }
    if ($ImagesOnly) { Write-Output "Image URL update executed for $($rows.Count) requested SKUs." }
    else { Write-Output "Demo catalog imported: $($products.Count) products, $($rows.Count) SKUs." }
} finally {
    $env:MYSQL_PWD = $oldPassword
}
