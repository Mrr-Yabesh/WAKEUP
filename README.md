# WAKEUP — Android alarm app

A starter native Android alarm app built with Kotlin and Android AlarmManager.

## Build using GitHub Actions
1. Create a GitHub repository named `WAKEUP`.
2. Upload the contents of this folder (not the containing folder itself) to the repository root.
3. Open **Actions** and enable workflows if GitHub asks.
4. Open **Build WAKEUP APK** and select **Run workflow**, or push a commit to `main`.
5. Wait for the green checkmark.
6. Open the completed workflow run, scroll to **Artifacts**, and download `WAKEUP-debug-apk`.
7. Extract the ZIP and install `app-debug.apk` on your Android phone.

## Phone setup
- Allow installation from the browser/file manager when Android prompts.
- Open WAKEUP and allow notifications.
- Allow **Alarms & reminders** / exact alarm access if requested.
- On OnePlus, if alarms are delayed, set WAKEUP battery usage to **Allow background activity / Don't optimize** in Settings. Menu names vary by OxygenOS version.
- Test with an alarm 2–3 minutes in the future while the screen is locked.

## Current first-build scope
- Add and delete one-time alarms.
- Enable/disable saved alarms.
- Full-screen ringing activity and default alarm ringtone.
- Vibration and boot-time restoration.

## Important limitations
This is an initial MVP, not yet a production-validated alarm clock. Android/OxygenOS may restrict full-screen launches, exact alarms, or background activity depending on user settings and OS version. Notification permission and exact-alarm access are required for best reliability. Repeating schedules, snooze, custom tones, volume controls, and polished icon/assets are planned next.
