# Uzbek Keyboard: новая латиница (Ö Ğ Ş Ç)

Android IME на чистом Kotlin, без runtime-зависимостей, без разрешений, офлайн.

## Алфавит
Закон подписан 21.10.2026, вступает в силу 22.04.2027:
`Oʻ→Ö`, `Gʻ→Ğ`, `Sh→Ş`, `Ch→Ç`, `ng` больше не отдельная буква, апостроф сохраняется
(константа `Layouts.APOSTROPHE`, U+02BC).

## Что внутри
- `Layouts.kt`: раскладки UZ / EN / RU / символы (2 страницы).
- `ShiftState.kt`: логика Shift / Caps Lock / автокапитализации (чистый Kotlin, покрыта тестами).
- `Emoji.kt`: данные панели смайликов.
- `UzKeyboardService.kt`: `InputMethodService`.
- `MainActivity.kt`: онбординг «включи → выбери → проверь».
- `docs/QA.md`: чеклист ручной проверки.

## Сборка
Нужен JDK 17 или 21 (JDK 25 пока не работает с Gradle 8.x / Kotlin 2.0).

```
gradlew testDebugUnitTest          # JVM-тесты
gradlew lintRelease                # lint
gradlew bundleRelease              # app/build/outputs/bundle/release/app-release.aab
```

Версия приложения: `APP_VERSION_CODE` / `APP_VERSION_NAME` в `gradle.properties` (единственное место).

## Подпись релиза
1. Скопируй `keystore.properties.example` в `keystore.properties` (файл в `.gitignore`) и заполни.
2. `gradlew bundleRelease` подпишет AAB. Без файла AAB получится неподписанным (для Play не годится).
