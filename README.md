# KirinClicker

A modern Android app combining an **Auto Clicker** and a **Clicker Game**.

## Features

- Auto Clicker with configurable interval (100–3000 ms).
- Floating Accessibility control with explicit Start / Stop actions.
- Clicker Game with coins, tap power, levels and locally saved progress.
- Material 3 interface with Auto and Game navigation.
- GitHub Actions builds a debug APK and publishes a prerelease for each qualifying push to `main`.
- Release notes are generated automatically from Git commit messages.

## Build

- Android Studio with JDK 17.
- Android SDK 35.
- Minimum Android version: 8.0 (API 26).

Open the project in Android Studio, sync Gradle, then run the `app` configuration. From a terminal:

```sh
chmod +x gradlew
./gradlew :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## Enable Auto Clicker

1. Open Kirin Clicker.
2. Open Android Accessibility settings and enable **Kirin Clicker Auto Tap**.
3. Allow display over other apps when prompted by Android.
4. The floating panel appears after the Accessibility service connects.
5. Press **Start** to tap the center of the screen at the configured interval. Press **Stop** to stop immediately.

The service does not start tapping automatically. You must explicitly press Start. Automation behavior may vary by Android version and device manufacturer. Respect the rules of apps and games you use.

## Version

- Version name: 1.0.0
- Version code: 1
- Application ID: `com.kirin.clicker`
