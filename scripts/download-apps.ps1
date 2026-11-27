# Downloads Sauce Labs' My Demo App for Android into ..\apps and checks its SHA-256.
# Optional: set APK_CACHE_DIR to a folder that keeps the APK between checkouts; it is used when it has the file
# and filled after a download.
$ErrorActionPreference = 'Stop'
$name = 'mda-2.3.0-27.apk'
$url = 'https://github.com/saucelabs/my-demo-app-android/releases/download/2.3.0/mda-2.3.0-27.apk'
$sha256 = 'bd3a3d6f2d50e076b2701ed2cc6a0ca82157b40a7033cf5be9f5d084b6591ec8'

$apps = Join-Path $PSScriptRoot '..\apps'
New-Item -ItemType Directory -Force $apps | Out-Null
$apps = (Resolve-Path $apps).Path
$target = Join-Path $apps $name
$cacheDir = $env:APK_CACHE_DIR
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

function Test-Hash([string]$file) {
    (Get-FileHash $file -Algorithm SHA256).Hash.ToLowerInvariant() -eq $sha256
}

if ((Test-Path $target) -and -not (Test-Hash $target)) {
    Remove-Item $target
}

if (-not (Test-Path $target) -and $cacheDir -and (Test-Path (Join-Path $cacheDir $name))) {
    Copy-Item (Join-Path $cacheDir $name) "$target.part"
    if (Test-Hash "$target.part") {
        Move-Item "$target.part" $target
    } else {
        Remove-Item "$target.part"
        Write-Warning "$name in APK_CACHE_DIR has the wrong SHA-256 and is ignored"
    }
}

if (-not (Test-Path $target)) {
    if ($url -notmatch '^https://') { throw 'The download URL must be https' }
    Invoke-WebRequest -Uri $url -OutFile "$target.part" -UseBasicParsing
    if (-not (Test-Hash "$target.part")) {
        Remove-Item "$target.part"
        throw "SHA-256 of $name does not match the published value"
    }
    Move-Item "$target.part" $target
    if ($cacheDir) {
        New-Item -ItemType Directory -Force $cacheDir | Out-Null
        Copy-Item $target (Join-Path $cacheDir $name) -Force
    }
}

"OK: $target"
