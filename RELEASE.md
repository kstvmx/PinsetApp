# Подпись и выпуск релиза / Signing and release

## Что такое подпись
Каждое приложение Android подписывается цифровым ключом автора. Ключ хранится в файле-хранилище (`.jks`).
Магазин и телефон по подписи узнают, что обновление выпустил тот же автор. Потеряете ключ или пароль: обновить
приложение больше нельзя (только публиковать как новое, а в RuStore замена ключа идёт через поддержку).

## 1. Создайте ключ (один раз)
Храните файл **вне папки проекта**, например `C:\KM\keys\pinset-release.jks`.

    keytool -genkeypair -v -keystore C:\KM\keys\pinset-release.jks -alias pinset -keyalg RSA -keysize 2048 -validity 10000

(`keytool` лежит в папке `jbr\bin` внутри Android Studio.) Либо: Build, Generate Signed App Bundle / APK, Create new.
Запомните пароли. Сделайте 2-3 копии файла и паролей в разных надёжных местах.

## 2. Подключите ключ к проекту
Скопируйте `keystore.properties.example` в `keystore.properties`, впишите путь и пароли.
Файл в `.gitignore`, в Git он не попадёт.

## 3. Соберите подписанный релиз
    gradlew assembleRelease
Результат: `app/build/outputs/apk/release/app-release.apk` (подписан вашим ключом).

## 4. Проверьте и загрузите в RuStore
Установите APK на телефон, проверьте работу, затем загрузите его в RuStore Консоль.
Для всех следующих версий используйте тот же ключ.
