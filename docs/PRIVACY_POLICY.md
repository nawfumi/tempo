# Tempo Privacy Policy

Last updated: December 25, 2026

Tempo is an offline-first day tracker for Android developed as the
`com.nawfumi.tempo` application. This policy explains what data the app
handles and how it is kept private.

## Summary

- Tempo does not require an account.
- Tempo does not collect, transmit or sell personal data.
- Tempo has no ads, analytics, crash reporting or tracking SDKs.
- Your tasks, habits, logs, reminders and settings stay on your device.

## Data stored on your device

Tempo stores the information you create locally on your device:

- Tasks, recurring task definitions and reminders.
- Habits, habit completion logs and habit reminders.
- User preferences such as theme, schedule hours, notification toggle and
  optional prayer-time settings.
- If you enable prayer times: an approximate latitude/longitude and the
  calculated prayer times for the current day, cached locally.

This data is kept in the app's private storage (a local SQLite database and
DataStore preferences). It is not sent to Tempo's developer or to any third
party. The current version of Tempo does not request the `INTERNET`
permission.

## Permissions

Tempo requests permissions only for its features. The app manifest declares:

- **Notifications (`POST_NOTIFICATIONS`)**: used to show task and habit
  reminders. You can leave notifications off and Tempo remains fully usable.
- **Approximate location (`ACCESS_COARSE_LOCATION`)**: requested only when
  you enable prayer times and tap the location action. The approximate
  location is used on-device to calculate prayer times for your area and is
  cached locally. It is not transmitted anywhere. You can decline or revoke
  this permission and keep every other feature working.
- **Startup completed (`RECEIVE_BOOT_COMPLETED`)**: used to restore scheduled
  reminders and background maintenance after the device restarts or the clock
  or time zone changes.

Libraries bundled with Tempo also merge standard permissions used for local
background maintenance (`WAKE_LOCK`, `ACCESS_NETWORK_STATE` and
`FOREGROUND_SERVICE`). Tempo does not declare the `INTERNET` permission, so
those libraries cannot send data off the device.

## Device backup

Android may include Tempo's app data in the device's system backup according
to your device backup settings. That backup is performed by Android and your
chosen backup provider, not by Tempo. You can control it in your device
settings.

## Data deletion

You can delete tasks and habits inside the app. Clearing Tempo's storage in
Android settings or uninstalling the app removes its local data from the
device. Because Tempo does not upload data to a developer-operated server,
there is no server-side copy to delete.

## Children's privacy

Tempo is a general productivity tool and does not knowingly collect personal
information from anyone, including children.

## Changes to this policy

If a future version adds a feature that changes how data is handled (for
example optional Google Drive synchronization or crash reporting), this
policy will be updated before that feature ships, and the in-app About
section and Play Store listing will reflect the change.

## Contact

Questions about privacy can be raised through the project repository:
https://github.com/nawfumi/tempo
