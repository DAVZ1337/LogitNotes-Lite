# LogitNotes Lite

**Fast, simple and lightweight notes for Android.**

LogitNotes Lite is an optimized version of LogitNotes, designed to provide a smooth note-taking experience even on older Android devices.

Capture ideas instantly, organize your notes and customize your workspace without unnecessary complexity.

## Features

- **Quick Capture:** Save ideas in seconds.
- **Notes & Checklists:** Create regular text notes or interactive task lists.
- **Search:** Quickly find your notes.
- **Organization:** Pin important notes, duplicate or delete them.
- **Custom Colors:** Choose between six different note colors.
- **Themes:** System, Light, Dark and OLED Black.
- **Sharing:** Share your notes with other Android applications.
- **Export:** Export all your notes as text.
- **Local Storage:** Your notes are stored locally on your device.

## Compatibility

- Minimum Android version: Android 7.0 (API 24).
- Target SDK: Android 36.
- Optimized for older and low-end Android devices.

## Installation

1. Visit the [Releases](https://github.com/DAVZ1337/LogitNotes-Lite/releases) section.
2. Download the latest APK.
3. Install it on your Android device.

## Building

Requirements:
- JDK
- Android SDK
- Gradle Wrapper

Build a debug APK:

```bash
./gradlew assembleDebug
```

Build a release APK:

```bash
./gradlew assembleRelease
```

For Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
```

Release signing requires the appropriate environment variables:

- `KEYSTORE_PATH`
- `STORE_PASSWORD`
- `KEY_PASSWORD`

Never upload your signing keys or passwords to the repository.

## Technologies

- Kotlin
- Jetpack Compose
- Material 3
- Room Database
- DataStore
- Kotlin Coroutines

## Languages

- English
- Spanish

## Developer

Created by [DAVZ1337](https://github.com/DAVZ1337).

**Repository:** https://github.com/DAVZ1337/LogitNotes-Lite

---

*LogitNotes Lite — Your ideas, without complications.*
