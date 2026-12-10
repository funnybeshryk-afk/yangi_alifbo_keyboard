# Builds the release AAB (unless -SkipBuild) and checks that it is ready for Google Play:
#   signature, package / versionCode / versionName, minSdk / targetSdk, no permissions, not debuggable, size.
# NOTE: keep this file ASCII-only (Windows PowerShell 5.1 reads BOM-less files as ANSI).
# Run from the project root:
#   powershell -ExecutionPolicy Bypass -File tools/verify_release.ps1 [-SkipBuild] [-AllowUnsigned]
# Needs: JDK 17/21 (JAVA_HOME or ~/.jdks/*). Internet only on first run (downloads bundletool).
param(
    [switch]$SkipBuild,
    [switch]$AllowUnsigned,
    [string]$Aab = 'app/build/outputs/bundle/release/app-release.aab',
    [string]$ExpectedPackage = 'uz.yangialifbo.keyboardapp'
)
$ErrorActionPreference = 'Stop'

# ---------- JDK
$javaHome = $env:JAVA_HOME
if (-not $javaHome -or -not (Test-Path "$javaHome\bin\java.exe")) {
    $cand = Get-ChildItem "$env:USERPROFILE\.jdks" -Directory -ErrorAction SilentlyContinue |
        Where-Object { Test-Path "$($_.FullName)\bin\java.exe" } | Select-Object -First 1
    if ($cand) { $javaHome = $cand.FullName }
}
if (-not $javaHome) { throw 'JDK 17/21 required: set JAVA_HOME.' }
$env:JAVA_HOME = $javaHome
$java = "$javaHome\bin\java.exe"
$jarsigner = "$javaHome\bin\jarsigner.exe"

# ---------- build
if (-not $SkipBuild) {
    Write-Host '== gradle: testDebugUnitTest lintRelease bundleRelease'
    & .\gradlew.bat --no-daemon --console=plain -q testDebugUnitTest lintRelease bundleRelease
    if ($LASTEXITCODE -ne 0) { throw 'Build, tests or lint failed' }
}
if (-not (Test-Path $Aab)) { throw "File not found: $Aab" }

# ---------- bundletool (downloaded once into tools/.cache, which is gitignored)
$btVersion = '1.18.3'
$bt = "tools/.cache/bundletool-all-$btVersion.jar"
if (-not (Test-Path $bt)) {
    New-Item -ItemType Directory -Force 'tools/.cache' | Out-Null
    $url = "https://github.com/google/bundletool/releases/download/$btVersion/bundletool-all-$btVersion.jar"
    Write-Host "== downloading bundletool $btVersion ($url)"
    curl.exe -L -sS -o $bt $url
    if ($LASTEXITCODE -ne 0 -or -not (Test-Path $bt)) { throw 'Could not download bundletool' }
    Write-Host ('   SHA-256: ' + (Get-FileHash $bt -Algorithm SHA256).Hash)
}

$problems = New-Object System.Collections.Generic.List[string]
$aabItem = Get-Item $Aab
Write-Host ('== AAB: {0}  {1} KB' -f $aabItem.FullName, [math]::Round($aabItem.Length / 1KB, 1))

# ---------- manifest
$manifest = (& $java -jar $bt dump manifest --bundle=$Aab) -join "`n"
function Attr([string]$re) { if ($manifest -match $re) { return $Matches[1] } else { return $null } }
$pkg = Attr 'package="([^"]+)"'
$vc = Attr 'android:versionCode="(\d+)"'
$vn = Attr 'android:versionName="([^"]+)"'
$minSdk = Attr 'android:minSdkVersion="(\d+)"'
$tgtSdk = Attr 'android:targetSdkVersion="(\d+)"'
$perms = [regex]::Matches($manifest, '<uses-permission[^>]*android:name="([^"]+)"') | ForEach-Object { $_.Groups[1].Value }
$debuggable = $manifest -match 'android:debuggable="true"'

Write-Host "   package=$pkg versionCode=$vc versionName=$vn minSdk=$minSdk targetSdk=$tgtSdk"
if ($pkg -ne $ExpectedPackage) { $problems.Add("package '$pkg' != '$ExpectedPackage'") }
if ([int]$tgtSdk -lt 36) { $problems.Add("targetSdk $tgtSdk < 36 (Play requirement)") }
if ($perms) { $problems.Add('permissions found: ' + ($perms -join ', ')) } else { Write-Host '   no permissions: OK' }
if ($debuggable) { $problems.Add('debuggable=true') }
if ($manifest -match 'INTERNET') { $problems.Add('INTERNET mentioned in manifest') }

# ---------- signature
$sig = (& $jarsigner -verify $Aab 2>&1) -join "`n"
$signed = ($sig -match 'jar verified') -and ($sig -notmatch 'unsigned')
if ($signed) { Write-Host '   signature: present (jarsigner: jar verified)' }
else {
    Write-Host '   signature: MISSING (create keystore.properties, see README)'
    if (-not $AllowUnsigned) { $problems.Add('AAB is not signed: Play will reject it') }
}

# ---------- download size (splits for a typical device)
$apks = Join-Path $env:TEMP 'uzkb-verify.apks'
Remove-Item $apks -ErrorAction SilentlyContinue
$dbgKs = "$env:USERPROFILE\.android\debug.keystore"
$ksArgs = @()
if (Test-Path $dbgKs) { $ksArgs = @("--ks=$dbgKs", '--ks-pass=pass:android', '--ks-key-alias=androiddebugkey', '--key-pass=pass:android') }
& $java -jar $bt build-apks --bundle=$Aab --output=$apks @ksArgs | Out-Null
if (Test-Path $apks) {
    $size = (& $java -jar $bt get-size total --apks=$apks) -join ' '
    Write-Host "   download size (MIN,MAX bytes): $size"
    Remove-Item $apks -ErrorAction SilentlyContinue
} else { Write-Host '   (size: build-apks failed, skipping)' }

# ---------- result
if ($problems.Count -gt 0) {
    Write-Host ''
    Write-Host 'PROBLEMS:' -ForegroundColor Red
    $problems | ForEach-Object { Write-Host "  - $_" -ForegroundColor Red }
    exit 1
}
Write-Host ''
if ($signed) {
    Write-Host 'OK: AAB is signed and ready to upload to Play.' -ForegroundColor Green
} else {
    Write-Host 'CHECKS PASSED, BUT THE AAB IS UNSIGNED (-AllowUnsigned): not uploadable yet.' -ForegroundColor Yellow
}
