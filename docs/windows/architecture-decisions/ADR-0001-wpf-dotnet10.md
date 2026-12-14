# ADR-0001 — Windows desktop framework and input API

- Status: Accepted for the first Windows preview
- Date: 2026-12-07
- Scope: KirinClicker Windows desktop edition only

## Decision

Use C# with Windows Presentation Foundation (WPF) on .NET 10 LTS for the first Windows desktop application.

Use the Win32 `SendInput` API for synthetic mouse button events, `SetCursorPos` for an explicitly selected screen point, and `GetCursorPos` to capture the current pointer location.

Keep the automation loop behind `IClickInput` and `ClickEngine` so the scheduling/state logic can be unit-tested without sending real mouse events.

## Reasons

- WPF is a mature Windows desktop UI stack and has native windowing, data binding and desktop accessibility integration.
- .NET 10 is the current LTS line selected for a longer support window than an STS release.
- The first preview can be built without a third-party UI toolkit or runtime dependency package.
- `SendInput` provides a documented Win32 entry point for mouse input; its UIPI restrictions are retained rather than bypassed.
- Windows implementation remains isolated from the existing Android Gradle modules.

## Security and platform boundaries

- The app runs with the normal user token (`asInvoker`); it does not request administrator privileges.
- Input injection can be blocked when the target has a higher integrity level or applies its own restrictions.
- The app must not bypass UAC, secure desktop, UIPI, anti-cheat, protected processes or application-specific input security.
- No keylogging, screen recording, stealth monitoring, remote control or cloud telemetry is included.
- Fixed-point mode moves the visible cursor to the selected screen coordinates before sending a click.
- Current preview targets Windows 11 x64 first. Windows 10 editions and older systems need separate compatibility verification before being declared supported.

## Alternatives considered

- WinUI 3: modern Windows UI, but would add additional Windows App SDK packaging/runtime decisions for the first prototype.
- Windows Forms: simpler setup, but less suitable for the intended card-based desktop UI.
- Avalonia: cross-platform potential, but cross-platform runtime support is not a requirement for this Windows-first target.

## Consequences and follow-up

- UI uses XAML and WPF binding.
- Native input code remains isolated in `Automation/Win32MouseInput.cs`.
- Windows build and tests run on `windows-latest` using a separate workflow.
- Installer, code signing, global hotkeys, target-window selection, profiles and multi-monitor test coverage remain future work.
