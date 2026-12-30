# Changelog

All notable changes to DarQ Reborn are listed here. Versions follow the GitHub releases at https://github.com/Arora-Sir/DarQ-Reborn/releases.

## 3.3.2

* Darken apps through Shizuku or root when the Xposed module cannot read DarQ's settings, as expected on LSPosed 2.3.0, and say so on the home screen.
* Keep a language picked in Android's app language screen before DarQ is first opened, instead of erasing it.
* Rewrite unclear Hindi lines, and write Force Dark, root and issue in Hindi.

## 3.3.1

### Changed
* On phones with a recent Android version, a Back swipe previews the screen it leads to before you lift your finger, including the home screen.
* Gesture apps that replace the system Back swipe send a plain Back press, so no preview shows with them.

## 3.3.0

### Added
* Choose what to restore from a backup: selected apps, appearance, language and all other settings.
* On wide screens, such as most tablets and open foldables in landscape, the settings list stays on the left and the open screen shows on the right.

### Fixed
* Backup no longer saves an empty file after a screen rotation in the file picker or an app language change.
* Restore no longer ignores the picked file in the same two cases.
* Both faults are also in 3.2.1, so make a new backup if an old file is 0 bytes.
* A restored theme mode, accent color and Pure black show as soon as the restore ends.
* Wrong or garbled lines in the Chinese, Hindi and Ukrainian translations are corrected.
* Sunset to Sunrise auto dark mode no longer turns dark in daytime and light at night.
* Sunset to Sunrise mode finds the location for old time zone names such as Asia/Calcutta.
* Changing the accent color, Pure black or Tinted icons no longer flashes a black screen.
* The title, service status and menu button line up in portrait and landscape.
* In the app picker, a ticked app stays where it is until the picker is opened again.
* Fix Status Bar Inversion in Xposed mode also covers apps that set dark icons through the insets controller.
* In the light theme, the status bar icons stay readable while a bottom sheet is open.
* With the keyboard open, the Report sheet keeps the field and its buttons on screen.
* Switching between Sunset to Sunrise and the Custom schedule removes the alarms of the old schedule.

### Changed
* Settings icons are filled Material Symbols, and the About icon is easier to see in dark mode.
* A very quick tap no longer leaves a row slightly shrunk, and screen readers name the back arrow.
* Bottom sheets use the Material container color and rounder corners, and wide screens show the accent colors in one row.
* Filled the missing Ukrainian and Simplified Chinese strings, machine translated.
* Updated libraries, including libsu 6.0.0 for root mode, LibXposed 102 and commons-suncalc 3.11.
* Build moved to Android Gradle plugin 9.5, Gradle 9.6, compileSdk 37 and Java 11.

## 3.2.1

### Fixed
* The app picker fills in an empty or incomplete app list after an app list permission is granted, including a list saved by 3.2.0.
* Always use Force Dark stays applied while switching apps.
* The updater picks the DarQ APK by name, never the DarQ Probe, and downloads a cut off update again.
* The status line shows Not connected only after the service connection gives up.
* A language change is kept in the settings snapshot, so a restore does not bring the old language back.
* Report an issue no longer cuts off its buttons or field labels at large font sizes. The buttons are now Bug report and Feature idea.

### Changed
* A report log too long for the link is saved to Downloads as well as copied, after a prompt that explains how to add it on GitHub. A short log is filled into the form.
* A long crash trace in the report sheet starts folded with Show full trace.
* The Xposed module log records that the hook loaded and whether it could read the settings.
* The FAQ covers dark status bar icons, the Xposed module scope and Service Timeout on MediaTek phones with Shizuku 13.6.0.
* Updated libraries.

## 3.2.0

### Added
* Appearance screen with light, dark and system themes, pure black, tinted icons and accent colors (wallpaper, seven presets, single wallpaper colors and a custom color picker with palette, saturation and hue controls, a hex field and a contrast check).
* Report an issue for bugs and feature ideas with a structured preview, a redacted diagnostic log and prefilled GitHub forms, plus crash reports offered on the next launch.
* Main screen status line showing the connected mode and the number of selected apps.
* Support development row, Developer sheet, Credits sheet and an Obtainium one-tap link in Settings and the update sheet.
* Language setting in Appearance with System default, English, Hindi, Ukrainian and Simplified Chinese. The switch applies on the same screen with no flash, Backup & Restore includes it, and Android 13 and later list the languages in the system per-app language screen.
* Hindi translation, plus Ukrainian and Simplified Chinese translations of the new screens (all machine translated).

### Changed
* Every dialog and sheet blurs the screen behind it and shares one look.
* The app picker groups apps under letter headers, animates changes and offers Clear search when nothing matches.
* Links always open in the default browser and toasts no longer stack.
* The large app title keeps its position while the screen loads.
* Predictive back is supported on Android 14 and later.
* Build moved to AGP 8.13, Gradle 8.13, Kotlin 2.4 and compileSdk 36.

### Fixed
* The service status in the title bar shows under the title at large font sizes instead of being clipped.
* Suggest a feature no longer shows a greyed log checkbox that looked mandatory. The card now says no log is needed.
* Root mode no longer ends on "Service Timeout" after the app is force-stopped.
* Force dark works again on LSPosed 1.9.2, its forks and Vector. The default build ships only the legacy Xposed entry.
* The installed app list is cached, so the app picker opens quickly.
