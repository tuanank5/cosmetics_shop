$ErrorActionPreference = 'Stop'
$rows = @(Import-Csv -Encoding UTF8 docs/audit/database_column_inventory.csv)
$keys = @($rows | ForEach-Object { '{0}.{1}' -f $_.bang,$_.cot })
if (($keys | Sort-Object -Unique).Count -ne $keys.Count) { throw 'Duplicate column key' }

# Independent lexical cross-check. Split into SQL statements, identify typed column
# declarations (including several declarations on one line), ignore constraints.
$expected = [Collections.Generic.HashSet[string]]::new()
foreach ($file in (Get-ChildItem src/main/resources/db -Recurse -Filter '*.sql')) {
    $sql = [regex]::Replace([IO.File]::ReadAllText($file.FullName),'(?m)--[^\r\n]*','')
    foreach ($statement in $sql.Split(';')) {
        $table = [regex]::Match($statement,'(?is)^\s*(CREATE|ALTER)\s+TABLE\s+(\w+)\s*(.*)$')
        if (!$table.Success) { continue }
        $name = $table.Groups[2].Value
        $prefix = if ($table.Groups[1].Value -eq 'CREATE') { '(?:^\s*\(|,)\s*' } else { '\bADD\s+(?:COLUMN\s+)?' }
        $pattern = '(?is)' + $prefix + '(\w+)\s+(?:BIGINT|INT|SMALLINT|TINYINT|VARCHAR|CHAR|TEXT|LONGTEXT|DATETIME|TIMESTAMP|DECIMAL|BOOLEAN|ENUM|DATE|BINARY|VECTOR)\b'
        foreach ($field in [regex]::Matches($table.Groups[3].Value,$pattern)) {
            [void]$expected.Add("$name.$($field.Groups[1].Value)")
        }
    }
}
$diff = @(Compare-Object -ReferenceObject @($expected | Sort-Object) -DifferenceObject @($keys | Sort-Object))
if ($diff.Count) { throw "DDL differs from CSV: $($diff -join ', ')" }

$lengths = @{}
foreach ($row in $rows) {
    foreach ($value in @($row.khai_bao,$row.sua_ddl,$row.doc_SQL,$row.ghi_SQL,$row.anh_xa_ORM,$row.tham_chieu_chua_phan_giai,$row.migration_test_script,$row.rang_buoc,$row.bang_chung_nghiep_vu,$row.ghi_tu_dong,$row.giao_dien)) {
        foreach ($m in [regex]::Matches($value,'((?:src|scripts)/[\w./-]+):(\d+)')) {
            $p = $m.Groups[1].Value
            if (!$lengths.ContainsKey($p)) { $lengths[$p] = [IO.File]::ReadAllLines((Resolve-Path -LiteralPath $p)).Length }
            $line = [int]$m.Groups[2].Value
            if ($line -lt 1 -or $line -gt $lengths[$p]) { throw "Invalid evidence: $p line $line" }
        }
    }
    $text=[IO.File]::ReadAllLines((Resolve-Path -LiteralPath ($row.khai_bao -split ':')[0]))
    if ($text[([int]($row.khai_bao -split ':')[1])-1] -notmatch ("\b" + $row.cot + "\b")) { throw "DDL line mismatch: $($row.cot)" }
}
$ast = Import-Csv -Delimiter ([char]9) -Header file,line,kind,name,flags docs/audit/tools/java-inventory.tsv
$main = @($ast | Where-Object file -like 'src/main/*')
$methods = @($main | Where-Object kind -eq METHOD).Count
$types = @($main | Where-Object kind -notin 'METHOD','CTOR').Count
"DDL and CSV agree: $($rows.Count) columns, $(($rows | Group-Object bang).Count) tables. Valid evidence paths: $($lengths.Count). Java main: $types types, $methods methods."
$rows | Group-Object trang_thai | Sort-Object Name | Select-Object Name,Count | Format-Table

