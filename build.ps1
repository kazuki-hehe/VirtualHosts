<#
.SYNOPSIS
    构建 Virtual Hosts 3.0，不依赖 Gradle / Android Studio。

.DESCRIPTION
    依次执行：aapt2 compile -> aapt2 link -> javac -> d8 -> 打包 -> zipalign -> apksigner。

.PARAMETER Sdk
    Android SDK 根目录。缺省读取 ANDROID_HOME / ANDROID_SDK_ROOT。

.PARAMETER Jdk
    JDK 根目录（需 17）。缺省读取 JAVA_HOME。

.PARAMETER VersionName
    覆盖 versionName，默认 3.0.0。

.PARAMETER VersionCode
    覆盖 versionCode，默认 44。

.EXAMPLE
    pwsh -File .\build.ps1 -Sdk "D:\Android\sdk" -Jdk "C:\Program Files\Java\jdk-17"
#>
param(
    [string]$Sdk,
    [string]$Jdk,
    [string]$VersionName = '3.0.0',
    [string]$VersionCode = '44',
    [string]$KeystorePass = 'vhosts123'
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot

# ---------------------------------------------------------------- 环境探测
if (-not $Sdk) { $Sdk = $env:ANDROID_HOME; if (-not $Sdk) { $Sdk = $env:ANDROID_SDK_ROOT } }
if (-not $Sdk) { throw '未找到 Android SDK：请用 -Sdk 指定，或设置 ANDROID_HOME。' }
if (-not (Test-Path $Sdk)) { throw "Android SDK 不存在：$Sdk" }

$bt = Get-ChildItem "$Sdk\build-tools" -Directory -ErrorAction SilentlyContinue |
    Sort-Object { [int]($_.Name -replace '[^0-9]', '') } -Descending | Select-Object -First 1
if (-not $bt) { throw "未找到 build-tools：$Sdk\build-tools" }
$btPath = $bt.FullName

$platformDirs = @("$Sdk\platforms", "$Sdk\platform") | Where-Object { Test-Path $_ }
$platform = $platformDirs | ForEach-Object {
    Get-ChildItem $_ -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -match 'android-(\d+)' }
} | Sort-Object { [int]($_.Name -replace '[^0-9]', '') } -Descending | Select-Object -First 1
if (-not $platform) { throw "未找到 platform（android.jar）：$Sdk\platforms" }
$androidJar = Join-Path $platform.FullName 'android.jar'

if (-not $Jdk) { $Jdk = $env:JAVA_HOME }
if (-not $Jdk) {
    $Jdk = Get-ChildItem 'C:\Program Files\Java' -Directory -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -like 'jdk-*' } |
        Sort-Object Name -Descending | Select-Object -First 1 | ForEach-Object { $_.FullName }
}
if (-not $Jdk) { throw '未找到 JDK：请用 -Jdk 指定，或设置 JAVA_HOME。' }
$javac = Join-Path $Jdk 'bin\javac.exe'
$jar = Join-Path $Jdk 'bin\jar.exe'
$keytool = Join-Path $Jdk 'bin\keytool.exe'

Write-Host "SDK     : $Sdk"
Write-Host "build-tools: $($bt.Name)"
Write-Host "platform: $($platform.Name)"
Write-Host "JDK     : $Jdk"

# ---------------------------------------------------------------- 目录
$build = Join-Path $root 'build'
$gen = Join-Path $build 'gen'
$classes = Join-Path $build 'classes'
$dex = Join-Path $build 'dex'
$dist = Join-Path $root 'dist'
$outApk = Join-Path $dist "VirtualHosts-$VersionName.apk"
$ks = Join-Path $root 'keys\release.p12'

if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force $gen, $classes, $dex, $dist, (Join-Path $root 'keys') | Out-Null

if (-not (Test-Path $ks)) {
    Write-Host '[0/6] 生成签名密钥（请妥善保存，勿提交到仓库）'
    & $keytool -genkeypair -v -keystore $ks -storetype PKCS12 `
        -storepass $KeystorePass -keypass $KeystorePass -alias vhosts `
        -keyalg RSA -keysize 2048 -validity 10950 `
        -dname 'CN=Virtual Hosts, OU=Community, O=Open Source, C=CN'
    if ($LASTEXITCODE -ne 0) { throw 'keytool failed' }
}

Write-Host '[1/6] aapt2 compile'
& "$btPath\aapt2.exe" compile --dir (Join-Path $root 'app\src\main\res') -o (Join-Path $build 'res.zip')
if ($LASTEXITCODE -ne 0) { throw 'aapt2 compile failed' }

Write-Host '[2/6] aapt2 link'
& "$btPath\aapt2.exe" link -o (Join-Path $build 'base.apk') -I $androidJar `
    --manifest (Join-Path $root 'app\src\main\AndroidManifest.xml') `
    --java $gen --min-sdk-version 21 --target-sdk-version 34 `
    --version-code $VersionCode --version-name $VersionName (Join-Path $build 'res.zip')
if ($LASTEXITCODE -ne 0) { throw 'aapt2 link failed' }

Write-Host '[3/6] javac'
$srcs = @()
$srcs += Get-ChildItem -Recurse -Filter *.java (Join-Path $root 'app\src\main\java') | ForEach-Object { $_.FullName }
$srcs += Get-ChildItem -Recurse -Filter *.java $gen | ForEach-Object { $_.FullName }
& $javac -encoding UTF-8 -source 8 -target 8 -nowarn -bootclasspath $androidJar -d $classes $srcs 2>&1 |
    Where-Object { $_ -notmatch 'bootstrap class path|source value 8|target value 8|warning' } |
    ForEach-Object { Write-Host $_ }
if ($LASTEXITCODE -ne 0) { throw 'javac failed' }

Write-Host '[4/6] d8'
& $jar cf (Join-Path $build 'classes.jar') -C $classes .
if ($LASTEXITCODE -ne 0) { throw 'jar failed' }
& "$btPath\d8.bat" --min-api 21 --lib $androidJar --output $dex (Join-Path $build 'classes.jar')
if ($LASTEXITCODE -ne 0) { throw 'd8 failed' }

Write-Host '[5/6] 打包 + 对齐'
Copy-Item (Join-Path $build 'base.apk') (Join-Path $build 'packed.apk') -Force
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open((Join-Path $build 'packed.apk'), 'Update')
$entry = $zip.CreateEntry('classes.dex', [System.IO.Compression.CompressionLevel]::Optimal)
$dexBytes = [System.IO.File]::ReadAllBytes((Join-Path $dex 'classes.dex'))
$s = $entry.Open()
$s.Write($dexBytes, 0, $dexBytes.Length)
$s.Close()
$zip.Dispose()

& "$btPath\zipalign.exe" -p -f 4 (Join-Path $build 'packed.apk') (Join-Path $build 'aligned.apk')
if ($LASTEXITCODE -ne 0) { throw 'zipalign failed' }

Write-Host '[6/6] 签名'
& "$btPath\apksigner.bat" sign --ks $ks --ks-pass "pass:$KeystorePass" --ks-key-alias vhosts `
    --key-pass "pass:$KeystorePass" --v1-signing-enabled true --v2-signing-enabled true `
    --v3-signing-enabled true --out $outApk (Join-Path $build 'aligned.apk')
if ($LASTEXITCODE -ne 0) { throw 'apksigner failed' }

& "$btPath\apksigner.bat" verify --min-sdk-version 21 $outApk
if ($LASTEXITCODE -ne 0) { throw 'signature verify failed' }

Write-Host ('OK -> ' + $outApk + '  ' + [math]::Round((Get-Item $outApk).Length / 1KB, 1) + ' KB')