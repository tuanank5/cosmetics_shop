param([switch]$Integrated)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
Set-Location $root
$evidence = if ($Integrated) { (Resolve-Path 'docs/qa/NOTIFY').Path } else { $PSScriptRoot }

function Read-Surefire($directory) {
    $files = @(Get-ChildItem -LiteralPath $directory -Filter 'TEST-*.xml')
    if (!$files.Count) { throw "Missing test XML in $directory" }
    foreach ($file in $files) {
        $suite = ([xml](Get-Content -Encoding utf8 -Raw -LiteralPath $file.FullName)).testsuite
        foreach ($case in $suite.testcase) {
            $class = $case.classname
            $method = $case.name -replace '\(.*$|\[.*$', ''
            if ($class -like 'com.beautyshop.integration.*' -and
                $method -in @('doiTraNhieuMucChiNhapPhanDuBanVaGiuNguyenThanhToan', 'haiYeuCauDongThoiKhongVuotSoLuongDaMua')) {
                $class = 'com.beautyshop.integration.DoiTraFixture'
            }
            $status = if ($null -ne $case.skipped) { 'SKIP' }
                elseif ($null -ne $case.failure -or $null -ne $case.error) { 'FAIL' }
                else { 'PASS' }
            [pscustomobject]@{ method = "$class.$method"; invocation = "$class.$($case.name)"; status = $status }
        }
    }
}

function Counts($cases) {
    $executed = @($cases | Where-Object status -ne 'SKIP')
    $uniqueMethods = @($executed.method | Sort-Object -Unique).Count
    [ordered]@{
        PASS = @($cases | Where-Object status -eq 'PASS').Count
        FAIL = @($cases | Where-Object status -eq 'FAIL').Count
        SKIP = @($cases | Where-Object status -eq 'SKIP').Count
        uniqueMethodsDiscovered = @($cases.method | Sort-Object -Unique).Count
        uniqueMethodsExecuted = $uniqueMethods
        repeatedMethodExecutions = $executed.Count - $uniqueMethods
        repeatedInvocationExecutions = $executed.Count - @($executed.invocation | Sort-Object -Unique).Count
    }
}

$paths = [ordered]@{
    maven = if ($Integrated) { 'target/batch-default-xml' } else { 'target/refund-default-xml' }
    migrations = (Get-Content target/refund-migration-xml.txt -Raw).Trim()
    kpi = (Get-Content target/refund-kpi-xml.txt -Raw).Trim()
    mariadb = (Get-Content target/refund-integration-xml.txt -Raw).Trim()
}
$cases = @()
$runs = [ordered]@{}
foreach ($suite in $paths.Keys) {
    $run = @(Read-Surefire $paths[$suite])
    $runs[$suite] = Counts $run
    $cases += $run
}
$notRun = @('Merchant Sandbox refund/query', 'Timeout and refund callback after provider dispatch',
    'Production independent COD evidence source', 'Candidate CI', 'Owner UAT')
$owner = @()
if ($Integrated) {
    $notRun += @('AUTH-LIVE fixtures against real providers', 'PAY-LIVE provider Sandbox', 'SHOP-12 publication', 'BACKUP release rehearsal')
    $owner += 'NOTIFY-11 production audience policy'
}
$total = Counts $cases
$total.NOT_RUN = $notRun.Count
$total.BLOCKED_OWNER = $owner.Count
$executed = @($cases | Where-Object status -ne 'SKIP' | Select-Object -ExpandProperty method -Unique)
$skippedOnly = @($cases | Where-Object { $_.status -eq 'SKIP' -and $_.method -notin $executed } |
    Select-Object -ExpandProperty method -Unique | Sort-Object)
$browserLog = Join-Path $evidence 'browser.txt'
$refundBrowser = Select-String -Path $browserLog -Pattern '\[REFUND WebKit\] PASS' -Quiet
$notifyBrowser = !$Integrated -or (Select-String -Path $browserLog -Pattern '\[NOTIFY WebKit\] PASS' -Quiet)
$browser = if ($refundBrowser -and $notifyBrowser) { 'PASS' } else { 'NOT RUN' }
$package = if (Select-String -Path (Join-Path $evidence 'package.txt') -Pattern 'BUILD SUCCESS' -Quiet) { 'PASS' } else { 'FAIL' }
$result = [ordered]@{
    scope = if ($Integrated) { 'Integrated REFUND and NOTIFY, JDK 21. Both WebKit runs are included under MariaDB.' }
        else { 'JDK 21 final runs. WebKit is one test invocation within MariaDB. JDK 25 diagnostic excluded.' }
    baseline = (git rev-parse HEAD)
    package = $package
    browser = $browser
    runs = $runs
    total = $total
    skipOnlyUniqueMethods = $skippedOnly.Count
    skipOnlyMethods = $skippedOnly
    notRun = $notRun
    blockedOwner = $owner
}
$utf8 = [Text.UTF8Encoding]::new($false)
[IO.File]::WriteAllText((Join-Path $evidence 'verification.json'), (($result | ConvertTo-Json -Depth 7) + "`n"), $utf8)

$paths = @(
    git diff --name-only HEAD
    git ls-files --others --exclude-standard
) |
    Sort-Object -Unique | Where-Object { $_ -and $_ -ne $(if ($Integrated) {'docs/qa/NOTIFY/source.json'} else {'docs/qa/REFUND/source.json'}) }
$manifest = [ordered]@{
    baselineCommit = (git rev-parse HEAD)
    baselineTree = (git rev-parse 'HEAD^{tree}')
    branch = (git branch --show-current)
    artifact = (Get-FileHash target/beautyshop-0.0.1-SNAPSHOT.jar -Algorithm SHA256).Hash.ToLowerInvariant()
    files = @(
        foreach ($file in $paths) {
            [ordered]@{
                path = $file
                blob = (git hash-object "--path=$file" -- $file)
                sha256 = (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash.ToLowerInvariant()
            }
        }
    )
}
[IO.File]::WriteAllText((Join-Path $evidence 'source.json'), (($manifest | ConvertTo-Json -Depth 7) + "`n"), $utf8)
