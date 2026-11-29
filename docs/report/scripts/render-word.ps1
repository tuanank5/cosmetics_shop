$ErrorActionPreference = 'Stop'
$reportPath = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$docx = Join-Path $reportPath 'BAO_CAO_TONG_HOP.docx'
$pdf = Join-Path $reportPath 'BAO_CAO_TONG_HOP.pdf'
$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0
$document = $null
try {
    $document = $word.Documents.Open($docx, $false, $false)
    $document.Repaginate()
    foreach ($toc in $document.TablesOfContents) { $toc.Update() }
    foreach ($field in $document.Fields) {
        if ($field.Code.Text -match '^\s*TOC\b') { $null = $field.Update() }
    }
    $document.Repaginate()
    foreach ($toc in $document.TablesOfContents) { $toc.UpdatePageNumbers() }
    $document.Save()
    $document.ExportAsFixedFormat($pdf, 17)
    "Word $($word.Version); PDF pages $($document.ComputeStatistics(2))"
} finally {
    if ($document) { $document.Close(0) }
    $word.Quit()
}
