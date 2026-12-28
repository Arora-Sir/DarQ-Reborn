## Requirements & Installation

### Why does DarQ only work on Android 10 and above?

Force dark was only added as a (hidden) option on Android 10 and above. If you want to change the theme of apps prior to Android 10, you may wish to use a Substratum theme.

### Why does DarQ need root or Shizuku/ADB access?

Since the final beta of Android 10, the force dark property (`debug.hwui.force_dark`) is only writable with root or with the `shell` UID (which `adb shell` and therefore Shizuku runs with).

If you are using Shizuku and want the service to automatically run on boot, you can use the modded Shizuku client:

- [Modded Shizuku (GitHub)](https://github.com/thedjchi/Shizuku)
- [Modded Shizuku Releases](https://github.com/thedjchi/Shizuku/releases)

### Who originally created DarQ?

DarQ was originally created by [Kieron Quinn](https://github.com/KieronQuinn) ([DarQ](https://github.com/KieronQuinn/DarQ)). It is now maintained, updated, and extended by [Mohit Arora](https://github.com/Arora-Sir) ([DarQ Reborn](https://github.com/Arora-Sir/DarQ-Reborn)).

### Why does upgrading from the official v2.2.1 release throw an "invalid package" error?

Because this is a community-maintained fork, the APK is signed with a different private developer certificate than the original release. Android blocks upgrades with mismatched signatures for security reasons.

To switch to this fork:

1. Go to **Backup & Restore** in the old app and export your settings.
2. Uninstall the official version.
3. Install the latest version from this fork.
4. Restore your settings from the backup.

All future updates from this fork will install seamlessly as normal upgrades.

### Why does upgrading from an older DarQ Reborn version (pre-v3.0) show an "incompatible package" error?

Starting from v3.0, DarQ Reborn's package name changed from `com.kieronquinn.app.darq` to `com.mohitarora.darqreborn` to cleanly separate this fork from the archived upstream project and enable listing on FOSS repositories (F-Droid, IzzyOnDroid). Android treats these as two separate apps, so a one-time manual switch is needed:

1. Export your settings using **Backup & Restore** inside the old app.
2. Uninstall the old version.
3. Install the new version.
4. Import your backup from Step 1.

All future updates from this point onwards will install as normal upgrades, no reinstall needed.

### How can I keep DarQ up to date? Is DarQ available on the Play Store?

DarQ is not on the Play Store, as it uses hidden APIs, which Google does not like. DarQ is instead available on GitHub, and will automatically check for updates when launched. If you would like to check manually, use the GitHub link on the main page of DarQ, and follow the "Releases" link.

## Background Performance & Monitoring

### How does DarQ monitor running apps?

DarQ uses a hidden API only accessible to privileged code (`IActivityManager.registerProcessObserver`), which allows it to know when an app is opened or closed without an Accessibility Service.

### Why does DarQ stop working in the background unless I launch it manually? (Aggressive OEM Battery Savers)

Some Android skins (especially OxygenOS/ColorOS by OnePlus/OPPO, and HyperOS/MIUI by Xiaomi) aggressively terminate cached background applications to save battery and RAM, even if set to **"Unrestricted"** battery usage.

When the main DarQ app process is killed, the Binder connection to the Shizuku helper service is severed, which automatically unregisters the process observer that monitors when apps are opened.

To fix this:

1. Go to **Advanced Options** inside DarQ.
2. Enable **"Keep service running in background"**. This starts a low-priority foreground service with a persistent notification to protect the process from being terminated.
3. If you want a clean status bar without a permanent notification icon, click **"Manage Notification"** to open system settings and hide/disable the persistent notification channel.

### Why does DarQ show a "Shizuku not running" notification on device boot, even though Shizuku starts up shortly after?

By default, Android launches all startup apps simultaneously when the device finishes booting. Since Shizuku has to initialize its native background daemon, it often takes several seconds to a minute to start. DarQ used to immediately fail if Shizuku wasn't ready.

To resolve this, we added a **"Wait for Shizuku on boot"** setting in Advanced Options (enabled by default). When active, DarQ will wait up to 3 minutes for Shizuku to start up before showing any warnings, ensuring a silent and successful connection in the background.

Additionally, DarQ now automatically detects and reconnects to Shizuku whenever Shizuku starts or restarts in the background, so you no longer need to open the DarQ app manually to trigger it.

### Why does DarQ show "Service Timeout" when Shizuku is running and permission is granted?

On some MediaTek devices, official Shizuku 13.6.0 crashes in `LoadedApk.makeApplicationInner()` before DarQ's service can start. Apps that only run shell commands can still work. DarQ relies on a Shizuku UserService, so it waits 40 seconds and then times out. This is tracked upstream in [RikkaApps/Shizuku#1198](https://github.com/RikkaApps/Shizuku/issues/1198). The change behind the crash was reverted in [RikkaApps/Shizuku-API commit 707ea66](https://github.com/RikkaApps/Shizuku-API/commit/707ea66), but no official Shizuku release includes that revert yet.

You are likely affected if your device uses a MediaTek chip and the diagnostics copied from the Service Timeout screen show Shizuku version `13.6.0`. To confirm, run `adb logcat -d -s ShizukuServiceStarter` right after the timeout and look for `NullPointerException` in `LoadedApk.makeApplicationInner()`.

The fix is to switch to the [thedjchi Shizuku fork](https://github.com/thedjchi/Shizuku/releases). It uses the same package name (`moe.shizuku.privileged.api`) with a different signing key, so uninstall official Shizuku first, install `v13.7.0-thedjchi` or newer, reboot to clear the old server process, and start Shizuku again. The fork can still show 13.6 on its home screen because its server version is unchanged.

## Force Dark Behavior & Troubleshooting

### Why do apps switch instantly under "System & DarQ Dark Mode", but require closing and reopening under "DarQ Force Dark Only"?

The two Auto Dark schedule targets use different underlying Android system mechanisms:

- **System & DarQ Dark Mode**: Calls Android's `UiModeManager.setNightMode()`. The Android OS system framework broadcasts a system-wide `uiMode` configuration change to all running apps, which automatically recreates active app windows in real-time.
- **DarQ Force Dark Only**: Updates the hardware graphics renderer property (`debug.hwui.force_dark`). Android's rendering engine only reads this property when an app process or window context is initialized. Because Android OS does not send any notification when renderer properties change, DarQ deliberately refrains from force-closing your open apps to prevent data loss. The updated rendering mode takes effect when the target app is next launched or reopened.

### What happens when I enable or disable the Auto Dark Schedule?

DarQ immediately re-evaluates all schedule rules and conditions the moment you toggle the Auto Dark Schedule:

- **When turning OFF Auto Dark Schedule**: Force dark immediately resumes normal operation based on your manual **Enable DarQ** master toggle and per-app whitelist. For **System & DarQ Mode**, system night mode is also restored to its pre-schedule state.
- **When turning ON Auto Dark Schedule**: DarQ instantly checks the current time against your schedule (or location-based sunset/sunrise times). If the current time falls inside the light period (even if custom times were set previously), DarQ immediately switches to light mode. If it falls inside the dark period, dark mode is applied.

Your manual **Enable DarQ** toggle and per-app whitelist choices are never permanently modified or lost when using the schedule.

### Turning off the Auto Dark Schedule left me in light mode. Why?

Under **System & DarQ Dark Mode**, DarQ saves your system dark mode before the schedule first changes it, then puts that value back when you turn the schedule off. The saved value comes from Android's night mode *setting*, not from whether the screen happens to be dark at that moment.

If your system dark theme is set to **Sunset to sunrise** or **Bedtime** rather than a plain On, Android reports the setting as `auto` or `custom_schedule` instead of `yes`. DarQ records that as "not dark", so turning the schedule off restores light mode even though your screen was dark at the time.

To avoid this, either set your system dark theme to a plain On, or use the **DarQ Force Dark Only** target, which never changes your system dark mode.

### How is "Follow System Theme" different from the restore behaviour above?

It reads `Configuration.uiMode`, the theme Android is actually rendering right now, instead of the `ui_night_mode` setting used by the System & DarQ restore snapshot. Since Android always resolves the rendered theme to a concrete on/off value regardless of whether a manual toggle, Bedtime, or Sunset-to-sunrise produced it, this mode does not hit the auto/custom_schedule ambiguity described above. Recommended if your system Dark Theme is itself on an Android-managed schedule.

This mode requires Persistent Service to stay running so it can react instantly. It's turned on automatically the first time you select Follow System Theme; if you turn Persistent Service off afterward, DarQ will only re-sync to your system theme when you open the app or reboot your device.

The **Schedule Target** section (DarQ Force Dark Only / System & DarQ Dark Mode) doesn't apply here and is hidden while Follow System Theme is selected: this mode's input already *is* your system dark theme, so having DarQ also write that same value back to it would be a pointless echo. DarQ always just mirrors the system theme into its own per-app force dark.

### Why does DarQ/force dark need the system dark theme to be enabled?

For some reason, in the final beta of Android 10, a requirement was added to force dark to make it only work when the system dark theme is enabled. A workaround has not been found (and may not even exist) for this, so it is required for DarQ to work too.

### Force Dark makes an app look weird! Can you fix it?

Short answer: No.

Long answer: Force dark is able to invert light colours to dark, and dark text and icons to light, but is not perfect. Gradients are often broken (such as in Facebook and Facebook Messenger), and sometimes regular images get caught in the crossfire and are inverted too, making them look incorrect. As force dark is literally just a property for DarQ to change, there's no way to configure or tweak its sensitivity and so apps can't be fixed. In a way, that's why DarQ even exists - so you can enable force dark on the apps that _do_ work, and leave it disabled for those that don't, or that already have a dark theme.

**Please do not pester app developers to fix apps with force dark enabled. Force dark is a not normally meant as a user-facing tool, it is meant for developers. If enough developers complain to Google about users pestering for fixes with force dark enabled, it may be removed from a future release of Android, preventing DarQ from working at all.**

### Force Dark doesn't work at all on an app! Can you fix it?

Sometimes an app launches too quickly for force dark to be applied. You may have luck closing and reopening the app, or opening and closing recent apps.

### Why does every app stay light, even DarQ Probe?

Check these in order, closing and reopening the app after each change.

1. The system dark theme must be on.
2. If the DarQ module is enabled in LSPosed or Vector, each app must be ticked in the DarQ module scope and also selected in DarQ. While the module is enabled DarQ stops setting the system-wide force dark switch, so an app outside the scope stays light. This applies to **Always use Force Dark** too, and the status in the title bar can be green while an app is missing from the scope.
3. To test without the module, disable it in LSPosed or Vector, reboot, select DarQ Probe in DarQ and open the probe again.
4. With the probe still on screen, run `adb shell getprop debug.hwui.force_dark` from a computer. If it returns `true` and the probe is white, the ROM is not acting on Android's force dark switch. Without the module that switch is the only thing DarQ changes.

### Why does Force Dark not work on some apps?

These apps are web wrappers (websites running inside a WebView component) rather than native Android applications. System-level Force Dark only affects native Android UI components. 

Historically, in older Android versions (like Android 10/11), the Android system's WebView engine supported automatic algorithmic force dark natively by default. However, on modern Android versions (Android 13+), Chromium-based WebViews strictly require explicit programmatic configurations inside the host application's own code. System-level flags like `debug.hwui.force_dark` no longer automatically darken WebView components unless the app's developers explicitly enabled it.

### Which apps look good when force dark is enabled?

During testing; LinkedIn, Facebook and Google Opinion Rewards were found to be usable with force dark enabled. Plenty more will work too, it's up to you to experiment and see what works.

### Which Xposed managers does DarQ support?

DarQ works with LSPosed 1.9.2 (the last official release), its maintained forks and Vector. All of them load DarQ through the classic Xposed module format, so you do not need to switch managers. Support for the newer LibXposed format used by LSPosed 2.x is built in and will be switched on in a later release, once it no longer breaks LSPosed 1.9.2.

### Can Force Dark be made to work on all apps without Xposed?

No. Apps are able to disable force dark in code, so Xposed is the only way to prevent that.

### How should I configure the LSPosed / Xposed scope for DarQ?

For the Xposed module to function correctly, you must configure both LSPosed and DarQ:

1. **LSPosed Manager**: Add the target apps to DarQ's module scope. This gives the module permission to hook into those app processes.
2. **DarQ App**: Select the same apps in DarQ's app picker to enable Force Dark on them. Alternatively, enable **"Always use Force Dark"** in **Advanced Options** to automatically apply Force Dark to every app in the LSPosed scope without any manual selection.
3. **System Framework**: Do **not** select "System Framework" or "System UI" in the LSPosed scope. DarQ only needs to hook individual app processes - adding the system framework is unnecessary and can cause instability or system UI issues on some devices.

### Why does DarQ have its own app picker if LSPosed scope already controls which apps are selected?

They serve two different purposes.

- **LSPosed scope** is a security boundary managed by LSPosed itself. It controls which apps the module is *allowed* to inject into. Think of it as a permission list.
- **DarQ's app picker** is a user preference layer on top of that. It controls which of those permitted apps should *actually* have Force Dark applied.

For example, you might add 20 apps to the LSPosed scope but only want Force Dark actively applied to 5 of them. The DarQ picker gives you that extra granularity without having to change the LSPosed scope every time.

If you prefer not to manage two lists, enable **"Always use Force Dark"** in **Advanced Options**. This makes DarQ automatically apply Force Dark to every app in the LSPosed scope, so you only ever need to manage one list - the LSPosed scope.

### Should I add System Framework or System UI to the LSPosed scope for DarQ?

No. Only add the individual apps you want Force Dark to work on (for example, Amazon, LinkedIn, etc.). DarQ's Xposed module works by hooking inside each target app's own process to prevent that app from disabling Force Dark. It does not need access to the system framework at all.

Adding System Framework or System UI to the scope is unnecessary and may cause system UI glitches or instability on some devices.

### Why does the status bar invert (have black icons) when force dark is enabled? Can it be fixed?

Each app decides the color of its status bar icons, not DarQ. A light themed app asks Android for dark icons, and Android keeps that request after DarQ has darkened the app. When the page runs under the status bar, the icons end up dark on a dark background and are hard to read. Apps that already ask for white icons, such as ones with a colored or dark header, are not affected.

In Shizuku mode DarQ only switches the system force dark setting and cannot change another app's status bar request, so there is no fix on that path for now. If an app is affected, remove it from DarQ's app list so it keeps its light theme. On a rooted phone with LSPosed or Vector, the Xposed setting "Fix Status Bar Inversion" (on by default) clears the dark icon request for the apps in the scope, though it may not cover every app.

### On Samsung, a Pop-up View window sometimes has a white title bar. Why?

This only happens if you summon the Pop-up View window within the first few seconds of launching an app you have selected in DarQ. Opening a pop-up at any other time is unaffected.

Samsung's Pop-up View title bar takes its appearance from the same system-wide force dark switch that DarQ uses, and Android reads that switch **once**, at the instant a window is created. That creates a genuine conflict for a few seconds: the app you just launched needs the switch **on** while it builds its windows, and the pop-up being created at the same moment needs it **off**. There is only one switch, so one of the two has to lose.

DarQ does not try to work around this. Attempting to force the switch off early so the title bar looks right makes the app you just opened render in its light theme instead, which is far more noticeable. The app wins.

Two things avoid it entirely:

- Wait a moment after opening an app before summoning the pop-up. Once the app has settled, the pop-up title bar is correct.
- Use Xposed/LSPosed mode. It is immune to this, because it hooks each app process individually instead of using the shared system-wide switch, so two apps can get different answers at the same time.

Repairing the title bar after the fact is not possible either: once a window has read the switch it keeps that value, and resizing or moving the window does not make it read again.

### Can you change the force dark colour in an app (eg. to full black)?

No. There is no customisation with force dark, so you cannot change the colours.

## Appearance, Reports and Support

### How do I change the theme, pure black or the accent color?

Open **Appearance** on the main screen. Pick light, dark or follow system, turn on **Pure black** for true black backgrounds in dark mode, and choose an accent. The **Custom** swatch opens a picker with a palette, saturation and hue sliders and a hex field. On Android 10 and 11 a custom or wallpaper accent is matched to the closest preset, since the full color engine needs Android 12.

### How do I change the language?

Open **Appearance** and tap **Language**. Pick System default, English, Hindi, Ukrainian or Simplified Chinese. The screens switch immediately and stay where they were. On Android 13 and later you can also choose the language in the system settings under Apps, DarQ, Language. Hindi, Ukrainian and Chinese are machine translated, so wording may not be perfect. **Backup & Restore** includes your language.

### What does Report an issue send?

Nothing, until you tap a send option. The preview shows exactly what would be sent. Your installed apps are replaced by short codes, and coordinates and email addresses are removed. A feature request never includes a log. **Continue to GitHub** opens a prefilled form in your default browser. A log too long for the form is copied and saved to Downloads. Paste it into **Relevant log output**, or attach the saved file to the **What happened?** box.

### Why are some new texts only in English?

Hindi, Ukrainian and Simplified Chinese translations are machine translated, so wording may not be perfect. Corrections are welcome as pull requests.

### How can I support DarQ Reborn?

Open the **Support development** chip at the bottom of the main screen. It offers UPI, PayPal and GitHub Sponsors. Supporting is always optional.

### How do I get updates automatically?

DarQ checks GitHub for new releases when it starts. You can also tap **Track with Obtainium** in the main screen to add DarQ to Obtainium, which then notifies you about each new release.

## Troubleshooting & Bug Reporting

### The app is crashing on launch or force-closing. How can I capture logs to report the issue?

If you encounter crashes or issues, sharing a logcat log is extremely helpful for diagnostics. Here is how to capture it on-device:

1. Install an open-source log viewer like **LogFox** (available on [GitHub](https://github.com/F0x1d/LogFox)).
2. Open LogFox and grant it Shizuku access.
3. Start recording logs, launch DarQ Reborn to trigger the crash, and copy the captured logs from the notification pop-up.
4. Share the copied crash log in your bug report or GitHub issue.
