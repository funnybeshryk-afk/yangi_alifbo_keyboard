# Data safety: шпаргалка для формы Play Console

Policy → App content → Data safety. Всё ниже выведено из кода версии 0.1.0 и проверено:
- в манифесте нет `<uses-permission>` (в том числе INTERNET);
- в коде нет сетевых вызовов, WebView, SDK и зависимостей (`grep` по `app/src/main`);
- единственное, что приложение пишет на диск: список недавних эмодзи в `SharedPreferences` (`recent_emoji`);
- `allowBackup="false"`: данные не попадают в облачный бэкап и device-transfer.

Правило Google: данные, обработанные только на устройстве и не отправленные с него, не считаются «собранными» и в форме не декларируются.

## Ответы

| Вопрос формы | Ответ |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | не показывается (при «No» выше) |
| Do you provide a way for users to request that their data is deleted? | не показывается (при «No» выше) |
| Data types (Location, Personal info, Financial, Health, Messages, Photos/videos, Audio, Files, Calendar, Contacts, App activity, Web browsing, App info and performance, Device or other IDs) | **ничего не отмечать** |
| Data used for ads / analytics / personalization | нет |
| Independent security review | не делали, не отмечать |
| Families policy commitment | не применимо (аудитория не детская) |

## Почему «ввод текста» не декларируется
Клавиатура передаёт набранный текст только в приложение, где идёт ввод, через `InputConnection`. Текст не сохраняется, не логируется и не покидает устройство. Это «on-device processing» без отправки, то есть не сбор.

## Не вводить владельцу в заблуждение
- Системное предупреждение Android при включении любой сторонней клавиатуры («может собирать вводимый текст») показывается всегда, это не противоречит форме.
- Разрешение «Advertising ID» (AD_ID) в манифесте отсутствует. В вопросе про рекламный идентификатор отвечать **No**.

## Когда форму нужно пересмотреть
| Что добавляется | Что менять |
|---|---|
| Этап 3: подсказки, пользовательский словарь, история буфера | всё локально: форма не меняется, но **политику и этот файл обновить** (добавить, что хранится на устройстве) |
| Этап 3.5: буфер обмена | история остаётся на устройстве; пароли не сохранять |
| Этап 5: Google Play Billing | добавить покупки в описание; проверить раздел Financial info (покупки через Google Play обычно не декларируются как сбор приложением, но перепроверить на момент релиза) |
| Любой INTERNET / облачные функции / аналитика | форму и политику переписать до релиза, получить согласие пользователя |
