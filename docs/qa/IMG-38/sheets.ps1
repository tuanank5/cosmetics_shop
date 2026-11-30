Add-Type -AssemblyName System.Drawing
$dirs = @(Get-ChildItem assets-raw/products -Directory)
foreach ($view in 'front','side','detail') {
    $sheet = New-Object Drawing.Bitmap 960,576
    $graphics = [Drawing.Graphics]::FromImage($sheet)
    for ($i=0; $i -lt $dirs.Count; $i++) {
        $file = Join-Path $dirs[$i].FullName "$view.png"
        $image = [Drawing.Image]::FromFile($file)
        if ($image.Width -ne $image.Height -or $image.RawFormat.Guid -ne [Drawing.Imaging.ImageFormat]::Png.Guid) { throw $file }
        $x = 120*($i%8)
        $y = 144*[Math]::Floor($i/8)
        $graphics.DrawImage($image,[int]$x,[int]$y,120,120)
        $graphics.DrawString($dirs[$i].Name,[Drawing.SystemFonts]::DefaultFont,[Drawing.Brushes]::White,$x,($y+120))
        $image.Dispose()
    }
    $sheet.Save((Join-Path $PSScriptRoot "$view.png"),[Drawing.Imaging.ImageFormat]::Png)
    $graphics.Dispose()
    $sheet.Dispose()
}
