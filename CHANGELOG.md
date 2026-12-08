# Changelog

## 1.0 (unreleased)
- First release: tree of system settings, search, category icons, pinning shortcuts to the home screen,
  "on screen" status (Android 7.1+), About screen.

## Unreleased
- Removed the "Volume panel" entry: system panels are meant to be shown inside apps and the volume panel did not
  work on HONOR X9e Pro (Android 16). The "Internet panel" is kept.
- Kotlin compiles in-process (avoids "Could not connect to Kotlin compile daemon" on some Windows setups).
- Added 9 public settings entries: APN, auto-rotate, free up space, all files access, display over other apps,
  modify system settings, picture-in-picture, open by default, passwords & autofill (hidden when the device cannot open them).
- New category "Special access" (overlay, modify system settings, all files, alarms, usage access, unknown apps,
  notification access); added "Open by default links" and "Password manager".
- About: "Pinset app settings" button (opens the system page where shortcut permission can be granted).
- Items are shown only if the action is handled exclusively by system apps (a third-party app cannot hijack a shortcut).
- `gen_catalog.py` fails on duplicate ids.
- Removed "Wireless & networks", "Privacy" (duplicates "Security") and "Fingerprint" entries.
- FAQ: where a new shortcut appears (decided by the launcher).
