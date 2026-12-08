#!/usr/bin/env python3
"""Генерирует assets/settings_catalog.json и блок <queries> в манифесте из одного списка.
Запуск из корня проекта: python3 tools/gen_catalog.py
Формат пункта: (id, ru, en, action, minSdk). Категории без action."""
import json, re, pathlib

S = "android.settings."
CATALOG = [
 ("network", "Сеть и интернет", "Network & internet", [
  ("wifi", "Wi-Fi", "Wi-Fi", S+"WIFI_SETTINGS", 1),
  ("bluetooth", "Bluetooth", "Bluetooth", S+"BLUETOOTH_SETTINGS", 1),
  ("airplane", "Режим полёта", "Airplane mode", S+"AIRPLANE_MODE_SETTINGS", 1),
  ("mobile", "Мобильная сеть", "Mobile network", S+"NETWORK_OPERATOR_SETTINGS", 1),
  ("roaming", "Роуминг данных", "Data roaming", S+"DATA_ROAMING_SETTINGS", 1),
  ("apn", "Точки доступа (APN)", "Access point names (APN)", S+"APN_SETTINGS", 1),
  ("datausage", "Передача данных", "Data usage", S+"DATA_USAGE_SETTINGS", 1),
  ("vpn", "VPN", "VPN", S+"VPN_SETTINGS", 24),
  ("nfc", "NFC", "NFC", S+"NFC_SETTINGS", 1),
  ("nfcpay", "Бесконтактная оплата", "Contactless payments", S+"NFC_PAYMENT_SETTINGS", 23),
  ("cast", "Трансляция экрана", "Cast", S+"CAST_SETTINGS", 1),
  ("panel_internet", "Панель «Интернет»", "Internet panel", S+"panel.action.INTERNET_CONNECTIVITY", 29),
 ]),
 ("display", "Экран", "Display", [
  ("display", "Экран", "Display", S+"DISPLAY_SETTINGS", 1),
  ("night", "Защита зрения / ночной режим", "Night light", S+"NIGHT_DISPLAY_SETTINGS", 26),
  ("dream", "Заставка", "Screen saver", S+"DREAM_SETTINGS", 22),
  ("autorotate", "Автоповорот экрана", "Auto-rotate", S+"AUTO_ROTATE_SETTINGS", 31),
 ]),
 ("sound", "Звук", "Sound", [
  ("sound", "Звук", "Sound", S+"SOUND_SETTINGS", 1),
  ("dnd", "Доступ к «Не беспокоить»", "Do Not Disturb access", S+"NOTIFICATION_POLICY_ACCESS_SETTINGS", 23),
 ]),
 ("battery", "Батарея", "Battery", [
  ("saver", "Режим энергосбережения", "Battery saver", S+"BATTERY_SAVER_SETTINGS", 22),
  ("power_usage", "Расход заряда", "Battery usage", "android.intent.action.POWER_USAGE_SUMMARY", 1),
  ("battery_opt", "Оптимизация батареи", "Battery optimization", S+"IGNORE_BATTERY_OPTIMIZATION_SETTINGS", 23),
 ]),
 ("storage", "Память", "Storage", [
  ("storage_int", "Внутренняя память", "Internal storage", S+"INTERNAL_STORAGE_SETTINGS", 1),
  ("storage_card", "Карта памяти", "Memory card", S+"MEMORY_CARD_SETTINGS", 1),
  ("manage_storage", "Освободить место", "Free up space", "android.os.storage.action.MANAGE_STORAGE", 26),
 ]),
 ("apps", "Приложения", "Apps", [
  ("apps", "Приложения", "Apps", S+"APPLICATION_SETTINGS", 1),
  ("apps_manage", "Управление приложениями", "Manage apps", S+"MANAGE_APPLICATIONS_SETTINGS", 1),
  ("apps_all", "Все приложения", "All apps", S+"MANAGE_ALL_APPLICATIONS_SETTINGS", 9),
  ("apps_default", "Приложения по умолчанию", "Default apps", S+"MANAGE_DEFAULT_APPS_SETTINGS", 24),
  ("home", "Приложение рабочего стола", "Home app", S+"HOME_SETTINGS", 21),
  ("voice", "Голосовой ввод", "Voice input", S+"VOICE_INPUT_SETTINGS", 21),
  ("webview", "WebView", "WebView", S+"WEBVIEW_SETTINGS", 24),
  ("pip", "Картинка в картинке", "Picture-in-picture", S+"PICTURE_IN_PICTURE_SETTINGS", 26),
  ("print", "Печать", "Printing", S+"ACTION_PRINT_SETTINGS", 19),
  ("domain_urls", "Открытие ссылок по умолчанию", "Open by default links", S+"MANAGE_DOMAIN_URLS", 26),
 ]),
 ("special", "Особый доступ", "Special access", [
  ("overlay", "Показ поверх других окон", "Display over other apps", S+"action.MANAGE_OVERLAY_PERMISSION", 23),
  ("write_settings", "Изменение системных настроек", "Modify system settings", S+"action.MANAGE_WRITE_SETTINGS", 23),
  ("all_files", "Доступ ко всем файлам", "All files access", S+"MANAGE_ALL_FILES_ACCESS_PERMISSION", 30),
  ("exact_alarm", "Будильники и напоминания", "Alarms & reminders", S+"REQUEST_SCHEDULE_EXACT_ALARM", 31),
  ("usage_access", "Доступ к данным об использовании", "Usage access", S+"USAGE_ACCESS_SETTINGS", 1),
  ("unknown_src", "Установка неизвестных приложений", "Install unknown apps", S+"MANAGE_UNKNOWN_APP_SOURCES", 26),
  ("notif_listener", "Доступ к уведомлениям", "Notification access", S+"ACTION_NOTIFICATION_LISTENER_SETTINGS", 22),
 ]),
 ("security", "Безопасность и конфиденциальность", "Security & privacy", [
  ("security", "Безопасность", "Security", S+"SECURITY_SETTINGS", 1),
  ("location", "Геолокация", "Location", S+"LOCATION_SOURCE_SETTINGS", 1),
  ("biometric", "Биометрия", "Biometrics", S+"BIOMETRIC_ENROLL", 30),
  ("password", "Пароль / блокировка экрана", "Screen lock", "android.app.action.SET_NEW_PASSWORD", 1),
  ("credentials", "Пароли и автозаполнение", "Passwords & autofill", S+"CREDENTIAL_PROVIDER", 34),
 ]),
 ("accounts", "Аккаунты", "Accounts", [
  ("sync", "Аккаунты и синхронизация", "Accounts & sync", S+"SYNC_SETTINGS", 1),
  ("add_account", "Добавить аккаунт", "Add account", S+"ADD_ACCOUNT_SETTINGS", 1),
 ]),
 ("language", "Язык, ввод и дата", "Language, input & date", [
  ("locale", "Язык", "Language", S+"LOCALE_SETTINGS", 1),
  ("ime", "Клавиатуры", "Keyboards", S+"INPUT_METHOD_SETTINGS", 1),
  ("ime_subtype", "Раскладки клавиатуры", "Keyboard layouts", S+"INPUT_METHOD_SUBTYPE_SETTINGS", 1),
  ("dictionary", "Личный словарь", "Personal dictionary", S+"USER_DICTIONARY_SETTINGS", 1),
  ("hardkb", "Физическая клавиатура", "Physical keyboard", S+"HARD_KEYBOARD_SETTINGS", 1),
  ("date", "Дата и время", "Date & time", S+"DATE_SETTINGS", 1),
 ]),
 ("access", "Специальные возможности", "Accessibility", [
  ("a11y", "Специальные возможности", "Accessibility", S+"ACCESSIBILITY_SETTINGS", 1),
  ("captions", "Субтитры", "Captions", S+"CAPTIONING_SETTINGS", 19),
 ]),
 ("system", "О телефоне и разработчикам", "About & developer", [
  ("about", "О телефоне", "About phone", S+"DEVICE_INFO_SETTINGS", 1),
  ("regulatory", "Нормативная информация", "Regulatory info", S+"SHOW_REGULATORY_INFO", 1),
  ("developer", "Для разработчиков", "Developer options", S+"APPLICATION_DEVELOPMENT_SETTINGS", 1),
  ("settings_main", "Главный экран настроек", "Settings home", S+"SETTINGS", 1),
 ]),
]

ids = [i[0] for c in CATALOG for i in c[3]]  # id пунктов уникальны (ярлык s_<id>)
dups = sorted({x for x in ids if ids.count(x) > 1})
assert not dups, f"Повторяющиеся id: {dups}"

root = pathlib.Path(__file__).resolve().parent.parent
out, actions = [], []
for cid, cru, cen, items in CATALOG:
    kids = []
    for iid, ru, en, action, mn in items:
        kid = {"id": iid, "ru": ru, "en": en, "action": action}
        if mn > 1: kid["min"] = mn
        kids.append(kid); actions.append(action)
    out.append({"id": cid, "ru": cru, "en": cen, "children": kids})

(root/"app/src/main/assets/settings_catalog.json").write_text(
    json.dumps(out, ensure_ascii=False, indent=1), encoding="utf-8")

q = "    <queries>\n" + "".join(
    f'        <intent><action android:name="{a}" /></intent>\n' for a in sorted(set(actions))
) + "    </queries>\n"
mf = root/"app/src/main/AndroidManifest.xml"
txt = mf.read_text(encoding="utf-8")
txt = re.sub(r"(<!-- QUERIES:BEGIN.*?-->\n).*?(    <!-- QUERIES:END -->)",
             lambda m: m.group(1) + q + m.group(2), txt, flags=re.S)
mf.write_text(txt, encoding="utf-8")
print(f"{sum(len(c[3]) for c in CATALOG)} пунктов, {len(set(actions))} действий")
