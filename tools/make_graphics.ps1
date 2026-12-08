# Генерирует графику для Google Play в store/graphics/:
#   icon-512.png              512x512, 32-bit PNG с альфой (требование Play: <= 1 МБ)
#   feature-graphic-1024x500.png   1024x500, 24-bit PNG без альфы
# Запуск из корня проекта: powershell -File tools/make_graphics.ps1
Add-Type -AssemblyName System.Drawing

$out = Join-Path (Get-Location) 'store/graphics'
New-Item -ItemType Directory -Force $out | Out-Null

$blue = [System.Drawing.ColorTranslator]::FromHtml('#1A73E8')
$blueDark = [System.Drawing.ColorTranslator]::FromHtml('#1557B0')
$shadow = [System.Drawing.ColorTranslator]::FromHtml('#1A4A9C')
$white = [System.Drawing.Color]::White

function New-RoundRect([float]$x, [float]$y, [float]$w, [float]$h, [float]$r) {
    $p = New-Object System.Drawing.Drawing2D.GraphicsPath
    $d = 2 * $r
    $p.AddArc($x, $y, $d, $d, 180, 90)
    $p.AddArc($x + $w - $d, $y, $d, $d, 270, 90)
    $p.AddArc($x + $w - $d, $y + $h - $d, $d, $d, 0, 90)
    $p.AddArc($x, $y + $h - $d, $d, $d, 90, 90)
    $p.CloseFigure()
    return $p
}

function New-Gfx($bmp) {
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = 'AntiAlias'
    $g.TextRenderingHint = 'AntiAliasGridFit'
    $g.InterpolationMode = 'HighQualityBicubic'
    return $g
}

# ---------------------------------------------------------------- иконка 512x512
$icon = New-Object System.Drawing.Bitmap 512, 512, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
$g = New-Gfx $icon
$g.Clear($blue)
$s = 512 / 108.0
$g.FillRectangle((New-Object System.Drawing.SolidBrush $blueDark), 0, [float](70 * $s), 512, [float](512 - 70 * $s))

# те же координаты, что в ic_launcher_foreground.xml (viewport 108), увеличенные в 1.45 раза вокруг центра клавиши
$k = $s * 1.45
$g.TranslateTransform(256, 256)
$g.ScaleTransform($k, $k)
$g.TranslateTransform(-54, -52)
$shadowPath = New-RoundRect 30 38 48 40 6
$keyPath = New-RoundRect 30 32 48 40 6
$g.FillPath((New-Object System.Drawing.SolidBrush $shadow), $shadowPath)
$g.FillPath((New-Object System.Drawing.SolidBrush $white), $keyPath)
$bb = New-Object System.Drawing.SolidBrush $blue
$g.FillEllipse($bb, 45 - 2.4, 39 - 2.4, 4.8, 4.8)
$g.FillEllipse($bb, 63 - 2.4, 39 - 2.4, 4.8, 4.8)
$ring = New-Object System.Drawing.Drawing2D.GraphicsPath
$ring.AddEllipse(44, 46, 20, 20)
$ring.AddEllipse(48.5, 50.5, 11, 11)
$g.FillPath($bb, $ring)   # режим Alternate даёт кольцо
$g.Dispose()
$icon.Save((Join-Path $out 'icon-512.png'), [System.Drawing.Imaging.ImageFormat]::Png)
$icon.Dispose()

# ---------------------------------------------------------------- feature graphic 1024x500 (без альфы)
$fg = New-Object System.Drawing.Bitmap 1024, 500, ([System.Drawing.Imaging.PixelFormat]::Format24bppRgb)
$g = New-Gfx $fg
$rect = New-Object System.Drawing.Rectangle 0, 0, 1024, 500
$grad = New-Object System.Drawing.Drawing2D.LinearGradientBrush $rect, $blue, $blueDark, 35
$g.FillRectangle($grad, $rect)

$fontBold = New-Object System.Drawing.Font 'Segoe UI', 70, ([System.Drawing.FontStyle]::Bold), ([System.Drawing.GraphicsUnit]::Pixel)
$fontSub = New-Object System.Drawing.Font 'Segoe UI', 36, ([System.Drawing.FontStyle]::Regular), ([System.Drawing.GraphicsUnit]::Pixel)
$wb = New-Object System.Drawing.SolidBrush $white
$g.DrawString('Yangi Alifbo', $fontBold, $wb, 56, 110)
$g.DrawString('Keyboard', $fontBold, $wb, 56, 190)
$g.DrawString([string]::Concat('O', [char]0x02BC, 'zbek ', [char]0x2192, ' ', [char]0x00D6, 'zbek'), $fontSub, (New-Object System.Drawing.SolidBrush ([System.Drawing.ColorTranslator]::FromHtml('#CFE0FB'))), 60, 300)

# плитки Ö Ğ Ş Ç, 2x2
$letters = @([string][char]0x00D6, [string][char]0x011E, [string][char]0x015E, [string][char]0x00C7)
$tileFont = New-Object System.Drawing.Font 'Segoe UI', 92, ([System.Drawing.FontStyle]::Bold), ([System.Drawing.GraphicsUnit]::Pixel)
$sf = New-Object System.Drawing.StringFormat
$sf.Alignment = 'Center'
$sf.LineAlignment = 'Center'
$tile = 150; $gap = 20; $x0 = 640; $y0 = 90
for ($i = 0; $i -lt 4; $i++) {
    $cx = $x0 + ($i % 2) * ($tile + $gap)
    $cy = $y0 + [math]::Floor($i / 2) * ($tile + $gap)
    $g.FillPath((New-Object System.Drawing.SolidBrush $shadow), (New-RoundRect $cx ($cy + 8) $tile $tile 22))
    $g.FillPath($wb, (New-RoundRect $cx $cy $tile $tile 22))
    $g.DrawString($letters[$i], $tileFont, $bb, (New-Object System.Drawing.RectangleF $cx, ($cy - 4), $tile, $tile), $sf)
}
$g.Dispose()
$fg.Save((Join-Path $out 'feature-graphic-1024x500.png'), [System.Drawing.Imaging.ImageFormat]::Png)
$fg.Dispose()

Get-ChildItem $out -Filter *.png | ForEach-Object { '{0}  {1} KB' -f $_.Name, [math]::Round($_.Length / 1KB, 1) }
