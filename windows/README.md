# KirinClicker for Windows

KirinClicker Windows is the desktop edition for Windows PCs and laptops. It is a separate application target in this repository and does not use or modify the Android Gradle modules.

## Current implementation

**Status: Windows x64 preview — CI PASS; manual PC testing pending.**

- WPF desktop interface built with C# and .NET 10.
- Auto Clicker with left, right and middle mouse buttons.
- Interval validation from 50 ms to 60,000 ms.
- Click at the current cursor or capture and use a fixed screen coordinate.
- Start, Pause, Resume and Stop controls.
- Separate always-on-top floating control panel that can be dragged.
- Clicker Game with coins, tap power, upgrade and reset confirmation.
- Local JSON settings and game progress under `%LOCALAPPDATA%\KirinClicker\windows-settings.json`.
- Unit tests for settings validation, click engine lifecycle, game state and local persistence.

The WPF app restores, passes 16/16 unit tests, publishes as a self-contained Windows x64 preview and uploads successfully in [Windows CI run #39](https://github.com/Lanzkila/KirinClicker/actions/runs/47759005143). This validates compilation, automated tests and publishing on the Windows runner. It does not replace interactive testing on a Windows PC: native mouse input, DPI, multi-monitor behavior, accessibility and long-running stability remain unverified.

## Preview artifact

The CI artifact is named `KirinClicker-Windows-39-win-x64` (about 60.6 MB) and is available from the [Actions run #39](https://github.com/Lanzkila/KirinClicker/actions/runs/47759005143). It is a self-contained x64 preview, not an installer or signed Stable release.

## Requirements and toolchain

- Windows 11 x64 is the first preview target.
- .NET 10 SDK.
- Visual Studio 2022 with the .NET desktop development workload, or the .NET SDK plus a suitable editor.

The Windows 10 support matrix is not yet declared. Do not assume Windows 10 Home compatibility from the .NET 10 target; see the Windows roadmap.

## Build and test

Run commands from the repository root:

```powershell
dotnet --info
dotnet restore windows/KirinClicker.Windows.sln
dotnet build windows/KirinClicker.Windows.sln --configuration Debug
dotnet test windows/tests/KirinClicker.Windows.Tests/KirinClicker.Windows.Tests.csproj --configuration Release
dotnet run --project windows/src/KirinClicker.WindowsApp/KirinClicker.WindowsApp.csproj
```

Publish a self-contained x64 preview:

```powershell
dotnet publish windows/src/KirinClicker.WindowsApp/KirinClicker.WindowsApp.csproj --configuration Release --runtime win-x64 --self-contained true -p:PublishSingleFile=true -o artifacts/windows
```

## Folder layout

```text
windows/
├── KirinClicker.Windows.sln
├── README.md
├── .gitignore
├── src/
│   └── KirinClicker.WindowsApp/
│       ├── Automation/
│       ├── Commands/
│       ├── Game/
│       ├── Storage/
│       ├── ViewModels/
│       ├── App.xaml
│       └── MainWindow.xaml
└── tests/
    └── KirinClicker.Windows.Tests/
```

## Documentation

- [Windows roadmap](../docs/windows-roadmap.md)
- [Windows development guide](../docs/windows-development-guide.md)
- [Framework and input decision](../docs/windows/architecture-decisions/ADR-0001-wpf-dotnet10.md)

All Windows architecture decisions, instructions, tests and release planning belong in `docs/`. The source and test projects stay in `windows/`.

## Input safety

Mouse input is sent through the documented Windows `SendInput` API. Windows may reject synthetic input to elevated or protected targets. KirinClicker does not bypass UAC, secure desktop, UIPI, anti-cheat or application security. The app runs as the current user and does not request administrator elevation.
