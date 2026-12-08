# Делает скриншоты клавиатуры на запущенном эмуляторе/устройстве в store/screenshots/.
# Требуется: adb в PATH или в SDK, подключённое устройство, собранный debug-APK.
# Запуск из корня проекта: powershell -ExecutionPolicy Bypass -File tools/screenshots.ps1
# Экран временно ставится в 1080x2100 (Play: соотношение сторон не больше 2:1), в конце возвращается.
param(
    [string]$Apk = 'app/build/outputs/apk/debug/app-debug.apk',
    [string]$Package = 'uz.yangialifbo.keyboard'
)
Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = 'Stop'

$adb = Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if (-not (Test-Path $adb)) { $adb = 'adb' }
$outDir = Join-Path (Get-Location) 'store/screenshots'
New-Item -ItemType Directory -Force $outDir | Out-Null
$tmp = Join-Path $env:TEMP 'uzkb-shots'
New-Item -ItemType Directory -Force $tmp | Out-Null

function U([int]$cp) { [char]::ConvertFromUtf32($cp) }
$O = U 0xF6; $G = U 0x11F; $S = U 0x15F; $C = U 0xE7           # ö ğ ş ç
$EMOJI = U 0x1F60A; $GLOBE = U 0x1F310

function Adb { & $adb @args | Out-Null }

function Get-Nodes {
    & $adb shell uiautomator dump /sdcard/ui.xml | Out-Null
    & $adb pull /sdcard/ui.xml (Join-Path $tmp 'ui.xml') | Out-Null
    $xml = New-Object System.Xml.XmlDocument
    $xml.Load((Join-Path $tmp 'ui.xml'))
    return $xml.SelectNodes('//node')
}

function Center($node) {
    if ($node.bounds -match '\[(\d+),(\d+)\]\[(\d+),(\d+)\]') {
        return @{ X = [int](([int]$Matches[1] + [int]$Matches[3]) / 2); Y = [int](([int]$Matches[2] + [int]$Matches[4]) / 2) }
    }
    throw "нет bounds у узла"
}

function Find-Key($nodes, [string]$text, [int]$minY = 0) {
    foreach ($n in $nodes) {
        if ($n.text -ceq $text) {
            $c = Center $n
            if ($c.Y -ge $minY) { return $c }
        }
    }
    throw "клавиша не найдена: '$text'"
}

function Tap($p) { Adb shell input tap $p.X $p.Y; Start-Sleep -Milliseconds 140 }

function Shot([string]$name) {
    Start-Sleep -Milliseconds 700
    & $adb shell screencap -p /sdcard/shot.png | Out-Null
    $raw = Join-Path $tmp 'shot.png'
    & $adb pull /sdcard/shot.png $raw | Out-Null
    # Play требует PNG/JPEG без альфа-канала
    $src = [System.Drawing.Image]::FromFile($raw)
    $dst = New-Object System.Drawing.Bitmap $src.Width, $src.Height, ([System.Drawing.Imaging.PixelFormat]::Format24bppRgb)
    $g = [System.Drawing.Graphics]::FromImage($dst); $g.DrawImage($src, 0, 0, $src.Width, $src.Height); $g.Dispose()
    $src.Dispose()
    $dst.Save((Join-Path $outDir "$name.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $dst.Dispose()
    Write-Host "saved $name.png"
}

function Type-Text($nodes, [string]$text, [int]$minY) {
    foreach ($ch in $text.ToCharArray()) {
        $label = if ($ch -eq ' ') { 'UZ' } else { [string]$ch }   # на пробеле подпись текущего языка
        Tap (Find-Key $nodes $label $minY)
    }
}

# ---------------------------------------------------------------- подготовка
Write-Host 'prepare device'
Adb shell wm size 1080x2100
Adb install -r $Apk
Adb shell ime enable "$Package/uz.keyboard.UzKeyboardService"
Adb shell ime set "$Package/uz.keyboard.UzKeyboardService"
Adb shell settings put secure show_ime_with_hard_keyboard 1
Adb shell cmd uimode night no
Adb shell am force-stop $Package
Adb shell am start -n "$Package/uz.keyboard.MainActivity"
Start-Sleep -Seconds 3

# 1) онбординг, всё настроено
Shot '06-onboarding'

# поле ввода
$nodes = Get-Nodes
$field = $null
foreach ($n in $nodes) { if ($n.class -eq 'android.widget.EditText') { $field = Center $n } }
if (-not $field) { throw 'EditText не найден' }
Tap $field
Start-Sleep -Seconds 2
$nodes = Get-Nodes
$minY = 1200   # клавиатура в нижней половине экрана

# 2) UZ со вводом (светлая тема)
$sample = "${O}zbek tili, ${G}oya, ${S}ahar, ${C}iroyli"
Type-Text $nodes $sample $minY
Shot '01-uz-light'

# 3) UZ тёмная тема
Adb shell cmd uimode night yes
Start-Sleep -Seconds 3
$nodes = Get-Nodes
if (-not ($nodes | Where-Object { $_.class -eq 'android.widget.EditText' })) { throw 'после смены темы нет поля' }
Shot '02-uz-dark'
Adb shell cmd uimode night no
Start-Sleep -Seconds 3

# 4) смайлики
$nodes = Get-Nodes
Tap (Find-Key $nodes $EMOJI $minY)
Start-Sleep -Milliseconds 600
$nodes = Get-Nodes
$first = $null
foreach ($n in $nodes) { if ($n.text -and $n.text.Length -ge 1 -and $n.text -ne $EMOJI) { $c = Center $n; if ($c.Y -ge $minY + 100 -and [char]::IsSurrogate($n.text[0])) { $first = $c; break } } }
if ($first) { Tap $first }
Shot '03-emoji'
Tap (Find-Key (Get-Nodes) 'ABC' $minY)

# 5) символы
Tap (Find-Key (Get-Nodes) '?123' $minY)
Shot '04-symbols'
Tap (Find-Key (Get-Nodes) 'ABC' $minY)

# 6) русская раскладка (UZ -> EN -> RU)
Tap (Find-Key (Get-Nodes) $GLOBE $minY)
Tap (Find-Key (Get-Nodes) $GLOBE $minY)
Shot '05-ru'

# ---------------------------------------------------------------- возврат
Adb shell wm size reset
Adb shell cmd uimode night auto
Write-Host 'done'
Get-ChildItem $outDir -Filter *.png | ForEach-Object { '{0}  {1} KB' -f $_.Name, [math]::Round($_.Length / 1KB, 1) }
