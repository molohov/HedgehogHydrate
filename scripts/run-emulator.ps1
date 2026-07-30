<#
.SYNOPSIS
  Build (optional), install, and launch the debug APK on an Android emulator.

.PARAMETER Avd
  AVD name. Defaults to the first available AVD, or Pixel_9_API_35 if present.

.PARAMETER SkipBuild
  Skip assembleDebug and install the existing app-debug.apk.

.PARAMETER ColdBoot
  Start the emulator with -no-snapshot-load.

.PARAMETER JdkHome
  JDK to build with. Defaults to JAVA_HOME, then Android Studio's bundled JBR.
#>
param(
    [string]$Avd = "",
    [switch]$SkipBuild,
    [switch]$ColdBoot,
    [string]$JdkHome = ""
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
$SdkRoot = if ($env:ANDROID_HOME) {
    $env:ANDROID_HOME
} elseif ($env:ANDROID_SDK_ROOT) {
    $env:ANDROID_SDK_ROOT
} else {
    Join-Path $env:LOCALAPPDATA "Android\Sdk"
}

$Adb = Join-Path $SdkRoot "platform-tools\adb.exe"
$Emulator = Join-Path $SdkRoot "emulator\emulator.exe"
$Apk = Join-Path $ProjectRoot "app\build\outputs\apk\debug\app-debug.apk"
$Package = "com.hedgehog.hydrate"
$Activity = "com.hedgehog.hydrate.MainActivity"

if (-not (Test-Path $Adb)) {
    throw "adb not found at $Adb. Set ANDROID_HOME or install platform-tools."
}
if (-not (Test-Path $Emulator)) {
    throw "emulator not found at $Emulator."
}

function Resolve-Jdk {
    param([string]$Preferred)

    $candidates = @()
    if ($Preferred) { $candidates += $Preferred }
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    $candidates += @(
        "$env:ProgramFiles\Android\Android Studio\jbr"
        "$env:LOCALAPPDATA\Programs\Android Studio\jbr"
        "${env:ProgramFiles(x86)}\Android\Android Studio\jbr"
    )

    foreach ($c in $candidates) {
        if ($c -and (Test-Path (Join-Path $c "bin\java.exe"))) { return $c }
    }

    if ($Preferred) {
        throw "No JDK at '$Preferred' (missing bin\java.exe)."
    }
    throw "No JDK found. Install Android Studio, or pass -JdkHome 'C:\path\to\jdk'."
}

function Get-OnlineDevices {
    # @() keeps a single device from collapsing to a string, which would make
    # $devices[0] return its first character instead of the serial.
    ,@(& $Adb devices |
        Select-Object -Skip 1 |
        Where-Object { $_ -match "\tdevice$" } |
        ForEach-Object { ($_ -split "\t")[0] })
}

function Wait-ForBoot {
    param([int]$TimeoutSec = 300)

    Write-Host "Waiting for emulator to finish booting..."
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    do {
        $devices = Get-OnlineDevices
        if ($devices.Count -gt 0) {
            $serial = $devices[0]
            $boot = & $Adb -s $serial shell getprop sys.boot_completed 2>$null
            if (($boot | Out-String).Trim() -eq "1") {
                Write-Host "Emulator ready: $serial"
                return $serial
            }
        }
        Start-Sleep -Seconds 3
    } while ((Get-Date) -lt $deadline)

    throw "Timed out waiting for emulator boot (${TimeoutSec}s)."
}

# --- Build ---
if (-not $SkipBuild) {
    $env:JAVA_HOME = Resolve-Jdk -Preferred $JdkHome
    Write-Host "Building debug APK (JDK: $env:JAVA_HOME)..."
    Push-Location $ProjectRoot
    try {
        & .\gradlew.bat assembleDebug --quiet
        if ($LASTEXITCODE -ne 0) { throw "assembleDebug failed (exit $LASTEXITCODE)." }
    } finally {
        Pop-Location
    }
}

if (-not (Test-Path $Apk)) {
    throw "APK not found: $Apk. Run without -SkipBuild, or build first."
}

# --- Ensure emulator ---
$devices = @(Get-OnlineDevices)
if ($devices.Count -eq 0) {
    $avds = @(& $Emulator -list-avds | Where-Object { $_.Trim() -ne "" })
    if ($avds.Count -eq 0) {
        throw "No AVDs found. Create one in Android Studio (Device Manager)."
    }

    if (-not $Avd) {
        if ($avds -contains "Pixel_9_API_35") {
            $Avd = "Pixel_9_API_35"
        } else {
            $Avd = $avds[0]
        }
    } elseif ($avds -notcontains $Avd) {
        throw "AVD '$Avd' not found. Available: $($avds -join ', ')"
    }

    Write-Host "Starting emulator: $Avd"
    $emuArgs = @("-avd", $Avd)
    if ($ColdBoot) { $emuArgs += "-no-snapshot-load" }
    Start-Process -FilePath $Emulator -ArgumentList $emuArgs -WindowStyle Normal | Out-Null
    $Serial = Wait-ForBoot
} else {
    $Serial = $devices[0]
    Write-Host "Using device: $Serial"
}

# --- Install & launch ---
Write-Host "Installing $Apk ..."
& $Adb -s $Serial install -r $Apk
if ($LASTEXITCODE -ne 0) { throw "adb install failed (exit $LASTEXITCODE)." }

Write-Host "Launching $Package/$Activity ..."
& $Adb -s $Serial shell am start -n "$Package/$Activity"
if ($LASTEXITCODE -ne 0) { throw "Failed to start activity (exit $LASTEXITCODE)." }

Write-Host "Done."
