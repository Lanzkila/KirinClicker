# KirinClicker

**KirinClicker** is a multi-platform project with an Android app and a separate Windows desktop edition. Both provide an **Auto Clicker** and a **Clicker Game**, while each platform keeps its own input engine, UI, storage, build and release workflow.

> Configure your tapping interval, control the accessibility-based floating panel, or switch to the built-in clicker game.

## App information

| Item | Details |
|---|---|
| App name | KirinClicker |
| Current version | 1.0.1 |
| Platform | Android |
| Minimum Android | Android 8.0 (API 26) |
| Target SDK | Android SDK 35 |
| UI | Jetpack Compose + Material 3 |
| Language | Kotlin |
| License | See repository license, if provided |

## Windows desktop edition

A Windows edition for PC and laptop is planned in the same repository. Its source workspace is `windows/`; Windows-specific instructions and roadmap are maintained separately in:

- [Windows development guide](docs/windows-development-guide.md)
- [Windows roadmap](docs/windows-roadmap.md)

**Status:** a first Windows desktop source preview is implemented under `windows/`. Windows CI, automated tests and runtime/device verification are still required before calling it stable or release-ready. The Android app remains independent.

## Main features

- **Auto Clicker** — configure the tap interval from 100 ms to 3000 ms and choose one of nine adaptive tap positions.
- **Floating controls** — start/stop tapping, drag the panel, and keep its position saved on the device.
- **Clicker Game** — tap to earn coins, improve tap power, and progress through levels.
- **Local progress** — game progress is saved on the device with safe coin/upgrade boundaries and reset confirmation.
- **Material 3 UI** — switch between Auto Clicker, Game and a full-page Settings screen with persistent light/dark themes.

<details>
<summary><strong>Auto Clicker — how it works</strong></summary>

1. Open KirinClicker.
2. Enable **Kirin Clicker Auto Tap** in Android Accessibility settings.
3. Allow the app to display over other apps when Android requests this permission.
4. Once the accessibility service connects, use the floating control panel.
5. Set the tapping interval (100–3000 ms).
6. Press **Start** when you are ready. Press **Stop** to stop tapping.

**Important:** tapping does not begin automatically when the service connects. You must explicitly press **Start**. Select one of the nine tap targets in the Auto Clicker screen. The selected point is normalized to the current display bounds, so it adapts to screen-size and orientation changes. Drag the floating panel by its title to reposition it; its location is saved on the device.

**TECNO / HiOS troubleshooting:** open Settings → Accessibility → Downloaded apps → Kirin Clicker Auto Tap, switch it on, and accept the Android/HiOS confirmation dialog. Return to KirinClicker and check the **Accessibility connection** status. If the service is enabled but does not connect, turn it off and on again and confirm the prompt. If HiOS repeatedly stops the service, check Phone Master → Auto-start management and the app's Battery / Power saving settings; allow background activity where those options are available. Menu names vary by HiOS version.

KirinClicker cannot grant or bypass Android's protected Accessibility/Privacy approval. The user must approve that permission in system settings. The app now reports Accessibility enablement, live service connection, and overlay access as separate states.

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

The source code is separated by responsibility. Shared tap settings live in `core/automation` and are used by both the Android service and Auto Clicker screen:

```text
app/src/main/java/com/kirin/clicker/
├── app/
│   ├── MainActivity.kt
│   └── accessibility/
│       ├── AccessibilityHeartbeatState.kt
│       ├── ClickAccessibilityService.kt
│       └── ClickerAccessibilityStatus.kt
├── core/
│   ├── automation/
│   │   └── AutoClickerSettings.kt
│   ├── navigation/
│   │   └── KirinBottomNavigation.kt
│   └── ui/
│       ├── KirinComponents.kt
│       └── KirinTheme.kt
└── feature/
    ├── autoclicker/
    │   └── AutoClickerScreen.kt
    ├── clickergame/
    │   ├── ClickerGameScreen.kt
    │   └── ClickerGameState.kt
    └── settings/
        └── SettingsScreen.kt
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

The CI workflow runs Android Lint and JVM unit tests, then checks the Debug, Stable, and Pre-release build variants. Stable publishing verifies that the APK signer certificate matches the configured production keystore before a release can be published.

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

**Release signing:** stable APKs use a dedicated production keystore when the following environment variables are configured:

- `KIRIN_RELEASE_STORE_FILE` — path to the private `.jks` keystore.
- `KIRIN_RELEASE_STORE_PASSWORD` — keystore password.
- `KIRIN_RELEASE_KEY_ALIAS` — signing key alias.
- `KIRIN_RELEASE_KEY_PASSWORD` — signing key password.

For GitHub Actions, store the keystore as a Base64 GitHub Actions secret named `KIRIN_RELEASE_KEYSTORE_BASE64`, then decode it to a runner-temporary file before invoking `assembleRelease`. Add the remaining three values (`KIRIN_RELEASE_STORE_PASSWORD`, `KIRIN_RELEASE_KEY_ALIAS`, and `KIRIN_RELEASE_KEY_PASSWORD`) as Actions secrets and expose them as environment variables to the Gradle build step. Never commit the keystore or passwords to the repository. Until those values are configured, stable builds deliberately fall back to debug signing for development/testing and are **not production-signed**. Pre-release builds continue to use the debug key and a separate application ID.

</details>
