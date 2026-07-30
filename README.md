# Hedgehog Hydrate

Android water intake tracker with a cute hedgehog theme, Google Sign-In, and Google Drive sync.

## Features

- Log water with presets (3, 8, 10, 12 oz) and custom presets
- User-set daily goal with progress ring and percentage
- Encouraging hedgehog messages after each log
- Rolling 7-day chart
- Cloud sync via a `data.json` text file in a `HedgehogHydrate` folder on Google Drive

## Google Cloud setup (required for sign-in + Drive)

1. Create a project in [Google Cloud Console](https://console.cloud.google.com/).
2. Enable **Google Drive API**.
3. Configure the **OAuth consent screen** (External or Internal).
4. Create an **Android OAuth client**:
   - Package name: `com.hedgehog.hydrate`
   - SHA-1: from your debug keystore (`keytool -list -v -keystore %USERPROFILE%\.android\debug.keystore -alias androiddebugkey -storepass android -keypass android`)
5. No extra config file is required for basic Google Sign-In with Play Services, but the Android client must match your app signing certificate.

The app requests `https://www.googleapis.com/auth/drive.file` so it only accesses files it creates.

## Build

```powershell
cd dev/HedgehogHydrate
.\gradlew.bat assembleDebug
```

## Run on emulator

From Cursor/VS Code: **Terminal → Run Task… → Run on Emulator** (builds, starts `Pixel_9_API_35` if needed, installs, and launches).

Or from PowerShell:

```powershell
.\scripts\run-emulator.ps1
.\scripts\run-emulator.ps1 -SkipBuild          # reuse existing APK
.\scripts\run-emulator.ps1 -Avd Pixel_9_API_35 # pick a specific AVD
```

Open the project in Android Studio to run on a device or emulator.

## Data format

Drive path: `HedgehogHydrate/data.json`

```json
{
  "version": 1,
  "dailyGoalOz": 64,
  "presets": [...],
  "entries": [...]
}
```

Sync is last-write-wins on the full file. Local DataStore cache keeps the app usable offline and queues uploads when signed in.
