# Contributing / Участие в проекте

## Adding or fixing a setting / Добавить или исправить пункт
1. Edit the list in `tools/gen_catalog.py` (id, RU title, EN title, action string, minimum Android API).
2. Run `python3 tools/gen_catalog.py` and commit the generated `settings_catalog.json` and `AndroidManifest.xml`.
3. Test on a real device: the item must open the right screen, and the app hides it if it does not resolve.

Rules for catalog items / Правила для пунктов каталога:
- only public, exported activities and documented actions; no hidden APIs, no root, no Accessibility Service;
- for brand-specific screens, say which device and OS version you verified them on in the pull request.

## Code rules / Правила для кода
- Do not add the INTERNET permission, ads, analytics, crash reporters or other trackers.
- Do not add dependencies without discussing them first (the app deliberately has very few).
- User-visible text goes into `values/strings.xml` and `values-ru/strings.xml`.
- Keep pull requests small and describe what you tested (device, Android version).

## Reporting bugs / Сообщения об ошибках
Please include the Pinset version, Android version, phone model and, if possible, the output of
"About, Copy system info" inside the app.
