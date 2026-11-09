# KirinClicker

**KirinClicker** is an Android application that brings together two simple experiences in one Material 3 interface: an **Auto Clicker** for automated screen tapping and a **Clicker Game** for casual tapping and progression.

> Configure your tapping interval, control the accessibility-based floating panel, or switch to the built-in clicker game.

## App information

| Item | Details |
|---|---|
| App name | KirinClicker |
| Current version | 1.0.0 |
| Platform | Android |
| Minimum Android | Android 8.0 (API 26) |
| Target SDK | Android SDK 35 |
| UI | Jetpack Compose + Material 3 |
| Language | Kotlin |
| License | See repository license, if provided |

## Main features

- **Auto Clicker** — configure the tap interval from 100 ms to 3000 ms.
- **Floating controls** — use the accessibility-powered panel to start, stop, or hide the controls.
- **Clicker Game** — tap to earn coins, improve tap power, and progress through levels.
- **Local progress** — game progress is saved on the device.
- **Material 3 UI** — switch between Auto Clicker and Game from the app navigation.

<details>
<summary><strong>Auto Clicker — how it works</strong></summary>

1. Open KirinClicker.
2. Enable **Kirin Clicker Auto Tap** in Android Accessibility settings.
3. Allow the app to display over other apps when Android requests this permission.
4. Once the accessibility service connects, use the floating control panel.
5. Set the tapping interval (100–3000 ms).
6. Press **Start** when you are ready. Press **Stop** to stop tapping.

**Important:** tapping does not begin automatically when the service connects. You must explicitly press **Start**. The current implementation performs taps at the centre of the screen.

</details>

<details>
<summary><strong>Clicker Game — gameplay</strong></summary>

- Tap to collect coins.
- Upgrade tap power to earn more from each tap.
- Progress through levels.
- Your game progress is stored locally on your device.

</details>

<details>
<summary><strong>Project structure</strong></summary>

The source code is separated by responsibility:

```text
app/src/main/java/com/kirin/clicker/
├── app/
│   ├── MainActivity.kt
│   └── accessibility/
│       └── ClickAccessibilityService.kt
├── core/
│   ├── navigation/
│   │   └── KirinBottomNavigation.kt
│   └── ui/
│       ├── KirinComponents.kt
│       └── KirinTheme.kt
└── feature/
    ├── autoclicker/
    │   └── AutoClickerScreen.kt
    └── clickergame/
        └── ClickerGameScreen.kt
```

- **app/** — Android entry points and platform-specific integrations, including the Activity and Accessibility Service.
- **core/** — shared app foundation such as navigation, theme, and reusable UI components.
- **feature/** — individual app features. New feature modules or add-ons belong here.

</details>

<details>
<summary><strong>Versioning and release notes</strong></summary>

The app version is maintained in one place:

`buildSrc/src/main/kotlin/Version.kt`

Update the major, minor, or patch value in `currentVersion` for the next stable version. Gradle reads the app version and version code from this file.

Release notes are grouped by release channel:

- Stable: `release-notes/stable/vX.Y.Z.md`
- Pre-release: `release-notes/pre-release/vX.Y.Z-pre.N.md`

Stable publishing validates that a matching release-notes file exists. Pre-release notes may be prepared ahead of time or generated from Git history by the workflow.

</details>

<details>
<summary><strong>GitHub Actions and APK builds</strong></summary>

The repository uses three separate workflows:

| Workflow | Purpose |
|---|---|
| Auto Changelog | Updates `CHANGELOG.md` from recent commits. |
| Stable APK Release | Builds the stable APK and can publish a standard GitHub Release. |
| Pre-release APK | Builds the pre-release APK and can publish a GitHub prerelease. |

You can start workflows manually from the **Actions** tab. Push-triggered publishing uses these trigger files:

- `.kirin-release-trigger` — stable release.
- `.kirin-prerelease-trigger` — pre-release.

The CI workflow also checks the Debug, Stable, and Pre-release build variants.

</details>

<details>
<summary><strong>Build locally</strong></summary>

**Requirements**

- Android Studio
- JDK 17
- Android SDK 35

**Build commands**

Debug APK:

```bash
./gradlew :app:assembleDebug
```

Stable APK:

```bash
./gradlew :app:assembleRelease
```

Pre-release APK:

```bash
./gradlew :app:assemblePrerelease
```

On systems where the Gradle wrapper is not executable yet:

```bash
chmod +x gradlew
```

**Signing note:** the initial release build uses the standard Android debug signing key so the APK can be installed for testing. Configure a private release keystore and GitHub Actions secrets before distributing production updates. A debug-signed APK is not suitable as a long-term production signing identity.

</details>

## Repository

- [Source code](https://github.com/Lanzkila/KirinClicker)
- [Releases](https://github.com/Lanzkila/KirinClicker/releases)
- [GitHub Actions](https://github.com/Lanzkila/KirinClicker/actions)
- [Release notes](https://github.com/Lanzkila/KirinClicker/tree/main/release-notes)
