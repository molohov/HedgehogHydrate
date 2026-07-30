# Hedgehog Hydrate

Android water intake tracker with a cute hedgehog theme. Data stays on-device via DataStore.

## Features

- Log water with presets (3, 8, 10, 12 oz) and custom presets
- User-set daily goal with progress ring and percentage
- Custom hedgehog picture from the gallery (tap the mascot or use Settings)
- Encouraging hedgehog messages after each log
- Rolling 7-day chart
- Local persistence (no account or cloud sync required)

## Build

Gradle needs a JDK 17+ on `JAVA_HOME`. If you don't have one set globally, Android Studio's bundled JDK works:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

```powershell
cd dev/HedgehogHydrate
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease   # signed with the debug keystore for now
```

## Release

Pushing a tag `vX.Y.Z` runs [`.github/workflows/release.yml`](.github/workflows/release.yml): it builds the release APK and publishes a GitHub Release with `hedgehog-hydrate-X.Y.Z.apk` attached.

Automate bumps + tagging with:

```powershell
.\scripts\release.ps1 -Version 0.0.2          # bump, commit, tag, push
.\scripts\release.ps1 -Version 0.1.0 -DryRun  # preview only
.\scripts\release.ps1                         # print current version
```

The script increments `versionCode` automatically when `versionName` changes. Pass `-VersionCode N` to set it explicitly, or `-SkipPush` to tag locally without publishing.

## Run on emulator

From Cursor/VS Code: **Terminal → Run Task… → Run on Emulator** (builds, starts `Pixel_9_API_35` if needed, installs, and launches).

Or from PowerShell:

```powershell
.\scripts\run-emulator.ps1
.\scripts\run-emulator.ps1 -SkipBuild          # reuse existing APK
.\scripts\run-emulator.ps1 -Avd Pixel_9_API_35 # pick a specific AVD
.\scripts\run-emulator.ps1 -JdkHome "C:\path\to\jdk"
```

The script finds a JDK on its own (`JAVA_HOME` first, then Android Studio's bundled JBR), so it works in a shell where `JAVA_HOME` isn't set.

Open the project in Android Studio to run on a device or emulator.

## Data format

Stored locally in DataStore under the `water_json` key:

```json
{
  "version": 1,
  "dailyGoalOz": 64,
  "presets": [...],
  "entries": [...],
  "customMascotPath": null
}
```
