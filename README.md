# KirinClicker

A modern Android app combining an **Auto Clicker** and a **Clicker Game**.

## Project structure

- app/ — Android entry points and platform integrations, including MainActivity, Accessibility Service, floating overlay and Android permissions.
- core/ — shared app foundation: navigation, theme and reusable UI components.
- feature/ — independent app features such as Auto Clicker and Clicker Game.

Source layout:

    app/src/main/java/com/kirin/clicker/
    ├── app/
    │   ├── MainActivity.kt
    │   └── accessibility/ClickAccessibilityService.kt
    ├── core/
    │   ├── navigation/KirinBottomNavigation.kt
    │   └── ui/
    │       ├── KirinComponents.kt
    │       └── KirinTheme.kt
    └── feature/
        ├── autoclicker/AutoClickerScreen.kt
        └── clickergame/ClickerGameScreen.kt

## Features

- Auto Clicker with configurable interval (100–3000 ms).
- Floating Accessibility control with explicit Start / Stop actions.
- Clicker Game with coins, tap power, levels and locally saved progress.
- Material 3 interface with Auto and Game navigation.

## Build and release automation

Three independent GitHub Actions workflows are used:

- Auto Changelog — updates CHANGELOG.md from recent commits.
- Stable APK Release — builds the stable APK and publishes a non-prerelease GitHub Release.
- Pre-release APK — builds the separate pre-release APK and publishes a prerelease.

The workflows are triggered manually from Actions, or by updating the matching trigger file on main:

- .kirin-release-trigger — Stable APK release.
- .kirin-prerelease-trigger — Pre-release APK.

## Versioning

The only version source is buildSrc/src/main/kotlin/Version.kt. Update major, minor and patch there for the next stable release. app/build.gradle.kts reads the version and version code from that file.

## Release notes

- Stable notes: release-notes/stable/vX.Y.Z.md
- Pre-release notes: release-notes/pre-release/vX.Y.Z-pre.N.md

Stable release notes are required and validated before publishing. Pre-release notes can be prepared in advance or generated automatically from Git history.

## Build locally

- Android Studio with JDK 17.
- Android SDK 35.
- Minimum Android version: 8.0 (API 26).

    chmod +x gradlew
    ./gradlew :app:assembleDebug

Stable APK:

    ./gradlew :app:assembleRelease

Pre-release APK:

    ./gradlew :app:assemblePrerelease

The initial release build is signed using the standard Android debug signing key so the APK can be installed. Configure a private signing key before distributing production updates.

## Enable Auto Clicker

1. Open Kirin Clicker.
2. Open Android Accessibility settings and enable **Kirin Clicker Auto Tap**.
3. Allow display over other apps.
4. The floating panel appears after the Accessibility service connects.
5. Press **Start** to tap the center of the screen at the configured interval. Press **Stop** to stop immediately.

The service does not start tapping automatically. You must explicitly press Start.
