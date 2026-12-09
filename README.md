# Pinset

Pin any Android system setting to your home screen. Pinset shows the settings Android allows apps to open
as a simple tree (network, display, sound, battery, apps, security and more) and creates a home-screen shortcut
with one tap.

- Works on Android 5.0+ (minSdk 21), no ads, no analytics, **no INTERNET permission**
- Collects and shares nothing; no third-party SDKs
- Search, categories with colour icons, "on screen" status for pinned shortcuts (Android 7.1+)
- English and Russian

Русская версия: [README.ru.md](README.ru.md)

## Limits you should know about
Android does not expose the full settings tree to apps. Pinset only lists public, openable screens and hides the
ones that do not resolve on the device, so the list differs between phones. Android also does not let apps remove
icons from the home screen: remove a shortcut by touching and holding it.

## Build
1. Open the folder in a recent Android Studio and let Gradle sync (install SDK 36 if asked).
2. If `gradle/wrapper/gradle-wrapper.jar` is missing, run `gradle wrapper --gradle-version 8.11.1` once and commit the result.
3. Run on a device or emulator, or `./gradlew assembleDebug`.

## Project layout
- `app/` the Android app (Kotlin, Jetpack Compose)
- `tools/gen_catalog.py` the list of settings: generates `assets/settings_catalog.json` and the `<queries>` block in the manifest
- `tools/gen_icons.py` generates the category icons
- `docs/` privacy policy and project page (GitHub Pages)
- `fastlane/metadata/` store listing texts (RuStore, F-Droid)

## Contributing
See [CONTRIBUTING.md](CONTRIBUTING.md). The most useful contribution: verified settings actions for specific
phone brands (Samsung, Xiaomi, HONOR and others).

## Security and privacy
[SECURITY.md](SECURITY.md) · [Privacy policy](docs/privacy.md)

## Support the author
Voluntary donation (YooMoney): https://yoomoney.ru/to/410015938738734

## License
Code: [Apache License 2.0](LICENSE). The name "Pinset" and the icon are not licensed for reuse: [TRADEMARK.md](TRADEMARK.md).
