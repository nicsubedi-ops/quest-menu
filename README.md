# Quest Menu

A 2D settings panel for Quest 2/3/Pro styled after the v44 Settings grid: search bar, 4-column tile grid, close/minimize bar.

Tiles open the matching Android settings page where the headset allows it; otherwise a toast says it's not available.

## Install
1. Download `QuestMenu.apk` from **Releases → latest**.
2. Sideload: SideQuest, or `adb install QuestMenu.apk`.
3. On the headset: Library → Unknown Sources → **Quest Menu**.

## Build
Every push to `main` builds the APK with GitHub Actions and updates the `latest` release.
Local: `gradle :app:assembleDebug` (Android SDK required).

Not affiliated with Meta. Icons: Material Icons (Apache 2.0).
