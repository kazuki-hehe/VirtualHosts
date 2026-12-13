Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = 'Stop'
# 由脚本所在目录反推仓库根目录，避免写死绝对路径
$root = Split-Path $PSScriptRoot -Parent
$res = "$root\app\src\main\res"

function New-RoundedPath([float]$x, [float]$y, [float]$w, [float]$h, [float]$r) {
    $p = New-Object System.Drawing.Drawing2D.GraphicsPath
    $d = 2 * $r
    $p.AddArc($x, $y, $d, $d, 180, 90)
    $p.AddArc($x + $w - $d, $y, $d, $d, 270, 90)
    $p.AddArc($x + $w - $d, $y + $h - $d, $d, $d, 0, 90)
    $p.AddArc($x, $y + $h - $d, $d, $d, 90, 90)
    $p.CloseFigure()
    return $p
}

function New-IconBitmap([int]$S, [bool]$withBackground) {
    $bmp = New-Object System.Drawing.Bitmap($S, $S)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit

    if ($withBackground) {
        $path = New-RoundedPath 0 0 $S $S ($S * 0.225)
        $g.SetClip($path)
        $rect = New-Object System.Drawing.Rectangle 0, 0, $S, $S
        $bgBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
            $rect,
            [System.Drawing.Color]::FromArgb(255, 26, 44, 66),
            [System.Drawing.Color]::FromArgb(255, 8, 12, 18),
            55.0)
        $g.FillRectangle($bgBrush, $rect)

        $glowPath = New-Object System.Drawing.Drawing2D.GraphicsPath
        $glowPath.AddEllipse(($S * -0.35), ($S * -0.4), ($S * 1.1), ($S * 1.1))
        $glow = New-Object System.Drawing.Drawing2D.PathGradientBrush($glowPath)
        $glow.CenterColor = [System.Drawing.Color]::FromArgb(46, 45, 212, 191)
        $glow.SurroundColors = @([System.Drawing.Color]::FromArgb(0, 45, 212, 191))
        $g.FillPath($glow, $glowPath)
    }
    else {
        $g.Clear([System.Drawing.Color]::Transparent)
        $g.TranslateTransform([float]($S * 0.2), [float]($S * 0.2))
        $g.ScaleTransform(0.6, 0.6)
    }

    # 外圈细环
    $ringPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(40, 45, 212, 191), [float]($S * 0.012))
    $g.DrawEllipse($ringPen, ($S * 0.135), ($S * 0.135), ($S * 0.73), ($S * 0.73))

    # 右上角高亮弧
    $arcPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(220, 45, 212, 191), [float]($S * 0.022))
    $arcPen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
    $arcPen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
    $g.DrawArc($arcPen, ($S * 0.115), ($S * 0.115), ($S * 0.77), ($S * 0.77), -78, 96)

    # VH 单体字标
    $font = New-Object System.Drawing.Font('Segoe UI', [float]($S * 0.30), [System.Drawing.FontStyle]::Bold, [System.Drawing.GraphicsUnit]::Pixel)
    $format = New-Object System.Drawing.StringFormat
    $format.Alignment = [System.Drawing.StringAlignment]::Center
    $format.LineAlignment = [System.Drawing.StringAlignment]::Center
    $textRect = New-Object System.Drawing.RectangleF(0, [float](-$S * 0.055), $S, $S)
    $textBrush = New-Object System.Drawing.Drawing2D.LinearGradientBrush(
        (New-Object System.Drawing.Rectangle 0, 0, $S, $S),
        [System.Drawing.Color]::FromArgb(255, 244, 255, 253),
        [System.Drawing.Color]::FromArgb(255, 118, 232, 216),
        90.0)
    $g.DrawString('VH', $font, $textBrush, $textRect, $format)

    # 字标下的薄荷短线
    $barW = $S * 0.26
    $barH = $S * 0.045
    $barX = ($S - $barW) / 2
    $barY = $S * 0.705
    $barPath = New-RoundedPath $barX $barY $barW $barH ($barH / 2)
    $barBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(235, 45, 212, 191))
    $g.FillPath($barBrush, $barPath)

    $g.Dispose()
    return $bmp
}

function Save-Resized($source, [int]$size, [string]$path) {
    $target = New-Object System.Drawing.Bitmap($size, $size)
    $g = [System.Drawing.Graphics]::FromImage($target)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.DrawImage($source, 0, 0, $size, $size)
    $g.Dispose()
    $dir = Split-Path $path -Parent
    if (-not (Test-Path $dir)) { New-Item -ItemType Directory -Force $dir | Out-Null }
    $target.Save($path, [System.Drawing.Imaging.ImageFormat]::Png)
    $target.Dispose()
}

$legacyMaster = New-IconBitmap 1024 $true
$foreMaster = New-IconBitmap 1024 $false

$legacy = [ordered]@{ 'mdpi' = 48; 'hdpi' = 72; 'xhdpi' = 96; 'xxhdpi' = 144; 'xxxhdpi' = 192 }
$fore = [ordered]@{ 'mdpi' = 108; 'hdpi' = 162; 'xhdpi' = 216; 'xxhdpi' = 324; 'xxxhdpi' = 432 }

foreach ($k in $legacy.Keys) {
    Save-Resized $legacyMaster $legacy[$k] "$res\mipmap-$k\ic_launcher.png"
    Save-Resized $foreMaster $fore[$k] "$res\mipmap-$k\ic_launcher_foreground.png"
}
Save-Resized $legacyMaster 512 "$root\docs\icon-512.png"

$legacyMaster.Dispose()
$foreMaster.Dispose()
Get-ChildItem -Recurse -Filter "ic_launcher*.png" $res | Select-Object FullName, Length | Format-Table -AutoSize | Out-String -Width 160
