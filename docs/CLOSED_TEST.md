# Внутренний и закрытый тест: что делает владелец

Условие Google для **личных** аккаунтов (создан после 13.11.2023): закрытый тест минимум с **12 тестерами**, которые **непрерывно** участвуют **14 дней**, затем заявка на production. Источник: [Play Console Help](https://support.google.com/googleplay/android-developer/answer/14151465). Для организационных аккаунтов правило, по данным вторичных источников, не действует, но я это не проверял.

## 0. Перед загрузкой
Версия для теста: **0.2.0 (versionCode 1)**. В неё входят подсказки слов с **временным словарём** (10 тыс. слов, не проверен носителем). Для закрытого теста это допустимо, для production нет: сначала словарь проверить (`docs/DATA_SOURCES.md`). Просьба к тестерам записывать странные подсказки (пункт есть в чеклисте).

1. Keystore и `keystore.properties` созданы (README, раздел «Подпись релиза»). `.jks` и пароли должны лежать минимум в двух местах: потеря ключа загрузки означает обращение в поддержку Google.
2. (По желанию) задай `FEEDBACK_URL` в `gradle.properties`: ссылка на Google-форму или Telegram-бота, только `https://`. Пусто = кнопки «Обратная связь» в приложении нет.
3. Собери и проверь AAB:
   ```
   powershell -ExecutionPolicy Bypass -File tools/verify_release.ps1
   ```
   Скрипт соберёт AAB с тестами и lint, и проверит: подпись, package `uz.yangialifbo.keyboardapp`, versionCode, targetSdk ≥ 36, отсутствие разрешений, размер. В конце должно быть `OK: AAB is ready to upload to Play.`
4. Файл: `app/build/outputs/bundle/release/app-release.aab`.

Перед загрузкой AAB дважды проверь: политика конфиденциальности опубликована по публичному адресу и этот URL вписан в Play Console (App content → Privacy policy).

Политика публикуется через GitHub Pages из `docs/index.html` (ветка `main`, папка `/docs`). Это копия шаблона `store/privacy-policy/index.html` с подставленными именем и контактом. Правь шаблон в `store/`, затем пересоздай копию: замени `{{DEVELOPER_NAME}}` и `{{CONTACT_EMAIL}}` и сохрани в `docs/index.html`. Адрес: `https://funnybeshryk-afk.github.io/yangi_alifbo_keyboard/` (заработает после включения Pages: Settings → Pages → Deploy from a branch → `main` → `/docs`).

## 1. Внутреннее тестирование (быстро, до 100 человек, без ревью)
1. Play Console → приложение → Testing → **Internal testing** → Create new release.
2. При первой загрузке включи **Play App Signing** (рекомендуется): Google сохранит ключ приложения, твой keystore станет upload-ключом.
3. Загрузи `app-release.aab`, название релиза `0.1.0 (1)`, Save → Review → Start rollout.
4. Testers → создай список (свои 2–3 аккаунта), скопируй ссылку, установи на свой телефон, пройди `docs/QA.md` на release-сборке.

## 2. Закрытое тестирование
1. Testing → **Closed testing** → создай трек (Create track), например `closed-14d`.
2. Testers → создай список и добавь **15–20** Google-аккаунтов (почты gmail). С запасом: если кто-то выйдет, счётчик может сброситься.
3. Create new release → загрузи тот же AAB (или Promote из внутреннего теста) → заполни «What's new» → Rollout.
4. Отправь тестерам приглашение: `store/testing/invite-ru.md` / `invite-uz.md` с подставленными `{{TEST_JOIN_URL}}` (Testers → Copy link) и `{{CONTACT}}`. Чеклист: `store/testing/tester-checklist-ru.md` / `-uz.md`.
5. Приложение должно пройти ревью Google (до нескольких дней) до того, как тестеры смогут установить.

## 3. Пока идут 14 дней
- Каждый день проверяй в Play Console: Dashboard → «Closed testing» показывает число тестеров и дни.
- Напоминай тестерам: не выходить из теста, не удалять приложение, пользоваться ежедневно.
- Читай обратную связь и ошибки, фикси в версиях 0.2, 0.3 (этап 3). Новую версию выкладывай в тот же закрытый трек; тестеры при этом **не сбрасываются**.
- Не меняй список тестеров без необходимости.

## 4. После 14 дней
1. Dashboard → **Apply for production** (кнопка появится, когда условия выполнены).
2. Ответь на вопросы: как проходило тестирование, что изменил по отзывам, готовность к production.
3. Ревью заявки по данным вторичных источников занимает около недели; при отказе закрытый тест перезапускается с теми же тестерами. Проверь актуальное в Help Center.
4. После одобрения: Production → Create new release → staged rollout (этап 4).

## Что проверить в Play Console перед первым выкатом
- [ ] App content: все формы заполнены (`store/declarations.md`, `store/data-safety.md`)
- [ ] Политика конфиденциальности доступна по публичному URL
- [ ] Карточка приложения: иконка, feature graphic, скриншоты, тексты
- [ ] Страны: выбраны (Uzbekistan и другие нужные)
- [ ] Версия: versionCode 1, следующая загрузка = 2 и выше (поднимай `APP_VERSION_CODE` в `gradle.properties`)
