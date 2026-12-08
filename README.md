# RYZEX MOUSE PRO (starter project)

A safe Android input-diagnostics starter for USB mouse/keyboard setups.

## What works in this starter
- Detects Android input devices reported by the OS.
- Shows basic mouse/keyboard input events while RYZEX is in the foreground.
- Saves a simple list of game package-name profiles locally.
- GitHub Actions workflow builds a debug APK.

## Not implemented
- Sending mouse/keyboard input into other games.
- PC-emulator-style camera mapping / touch injection.
- Global overlays, accessibility-based input injection, or root input injection.
- Changing a mouse's hardware polling rate.
- Guaranteed aim stabilization or universal compatibility.

Those features depend on Android version, device vendor restrictions, game support, mouse firmware, and app permissions. This starter intentionally does not bypass anti-cheat or game protections.

## Build on GitHub
1. Create a new GitHub repository.
2. Upload the contents of this ZIP to the repository root (not the ZIP file itself).
3. Push to the `main` branch, or open **Actions → Build RYZEX APK → Run workflow**.
4. Open the completed workflow run.
5. Download the artifact named `RYZEX-MOUSE-PRO-debug`.
6. Extract the artifact and install `app-debug.apk` on your phone. Android may ask you to allow installation from that source.

## Local build
Requires JDK 17 and Android SDK Platform 35:
```bash
gradle assembleDebug
```

Package: `com.ryzex.mousepro`
Version: `0.1.0` (prototype)
