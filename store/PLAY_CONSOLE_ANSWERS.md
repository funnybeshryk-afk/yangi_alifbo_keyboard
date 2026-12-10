# Google Play Console: все ответы для Yangi Alifbo Keyboard (версия 0.2.0)

Один файл со всем, что спрашивает консоль. Английские блоки копируются как есть. Формулировки вопросов в консоли иногда меняются: ориентируйся на суть. Если какого-то вопроса нет, пропусти.

Исходники и проверки: `store/declarations.md`, `store/data-safety.md`, `store/listing/*.md`, `store/reviewer-instructions.md`. Если что-то расходится, правильно то, что в этом файле.

## 0. Что нужно знать заранее

| Что | Значение |
|---|---|
| Идентификатор пакета (applicationId) | `uz.yangialifbo.keyboardapp` (после первой загрузки изменить нельзя) |
| Версия | 0.2.0, versionCode 1 |
| Файл для загрузки | `app/build/outputs/bundle/release/app-release.aab` (подписан ключом загрузки, проверен) |
| minSdk / targetSdk | 24 / 36 |
| Разрешения | нет ни одного (в том числе нет INTERNET) |
| Сторонние SDK, реклама, аккаунты | нет |

Ещё не готово и зависит от тебя (подробности в конце файла): публичный URL политики, скриншоты, проверка узбекских текстов носителем, решение по DSA, имя разработчика.

---

## 1. Create app (создание приложения)

| Поле | Значение |
|---|---|
| App name | `Yangi Alifbo Keyboard` |
| Default language | English (United States) – en-US |
| App or game | **App** |
| Free or paid | **Free** (с бесплатного на платное поменять нельзя; при Pro на этапе 5 останется «Free» с покупками внутри) |
| Declarations | отметить: Developer Program Policies, US export laws (если они есть в форме) |

---

## 2. Main store listing (Grow → Store presence → Main store listing)

### 2.1 App details (en-US)

**App name** (до 30 символов)
```
Yangi Alifbo Keyboard
```

**Short description** (до 80 символов, сейчас 79)
```
Uzbek keyboard for the new Latin alphabet: Ö Ğ Ş Ç in one tap. Offline, no ads.
```

**Full description** (до 4000 символов, сейчас около 1700)
```
Yangi Alifbo Keyboard is a free keyboard for typing Uzbek in the new Latin alphabet.

The law signed on 21 October 2026 introduces a new Uzbek Latin alphabet that takes effect on 22 April 2027: Oʻ → Ö, Gʻ → Ğ, Sh → Ş, Ch → Ç. The combination "ng" stops being a separate letter, and the apostrophe stays. This keyboard puts the new letters on their own row, so you type them with a single tap. No long presses needed.

WHAT YOU GET
• A dedicated row with Ö Ğ Ş Ç and the apostrophe ʼ
• Three layouts: Uzbek (new alphabet), English and Russian
• Fast language switching: swipe on the space bar or tap 🌐. Long-press 🌐 to pick another keyboard
• Two pages of symbols, including the underscore, typographic quotes « » “ ” and dashes
• Emoji panel with your recently used emoji
• Long-press a top-row letter to type a digit
• Shift and Caps Lock, automatic capital letter at the start of a sentence
• Light and dark theme that follows your system
• Backspace that repeats while you hold it
• Auto-convert: type sh, ch, o' or g' and they become Ş, Ç, Ö, Ğ (Backspace undoes it)
• Word suggestions in the Uzbek layout (can be turned off)
• Text converter in the selection menu: old Latin or Cyrillic to the new Latin alphabet
• Optional clipboard history (off by default)
• Settings: theme, keyboard height, number row, vibration, sound, languages

PRIVACY
• Works fully offline: the app has no Internet permission
• Collects nothing: no accounts, no ads, no analytics
• What you type never leaves your device

HOW TO START
1. Open the app and tap "Enable keyboard".
2. Turn on Yangi Alifbo Keyboard in the list and confirm the Android notice.
3. Select the keyboard and start typing.
```

### 2.2 Перевод ru-RU (Manage translations → добавить Russian)

**App name**
```
Yangi Alifbo Keyboard
```
**Short description** (72/80)
```
Узбекская клавиатура для новой латиницы: Ö Ğ Ş Ç в одно касание. Офлайн.
```
**Full description**
```
Yangi Alifbo Keyboard: бесплатная клавиатура для набора узбекского текста новой латиницей.

Закон, подписанный 21 октября 2026 года, вводит новый узбекский латинский алфавит, который вступает в силу 22 апреля 2027 года: Oʻ → Ö, Gʻ → Ğ, Sh → Ş, Ch → Ç. Сочетание «ng» перестаёт быть отдельной буквой, апостроф сохраняется. В этой клавиатуре новые буквы вынесены в отдельный ряд, поэтому их можно вводить одним касанием, без долгих нажатий.

ЧТО ВНУТРИ
• Отдельный ряд с Ö Ğ Ş Ç и апострофом ʼ
• Три раскладки: узбекская (новый алфавит), английская и русская
• Быстрая смена языка: свайп по пробелу или кнопка 🌐. Долгое нажатие на 🌐 открывает выбор другой клавиатуры
• Две страницы символов, в том числе «_», типографские кавычки « » “ ” и тире
• Панель смайликов с недавно использованными
• Долгое нажатие на букву верхнего ряда вводит цифру
• Shift и Caps Lock, автоматическая заглавная буква в начале предложения
• Светлая и тёмная тема по настройке системы
• Backspace с повтором при удержании
• Автозамена: sh, ch, o', g' превращаются в Ş, Ç, Ö, Ğ (Backspace отменяет)
• Подсказки слов в узбекской раскладке (можно отключить)
• Конвертер текста в меню выделения: из старой латиницы и кириллицы в новую латиницу
• Необязательная история буфера обмена (по умолчанию выключена)
• Настройки: тема, высота клавиатуры, цифровой ряд, вибрация, звук, языки

КОНФИДЕНЦИАЛЬНОСТЬ
• Полностью офлайн: у приложения нет разрешения на доступ в интернет
• Ничего не собирает: нет аккаунтов, рекламы и аналитики
• То, что вы печатаете, не покидает устройство

КАК НАЧАТЬ
1. Откройте приложение и нажмите «Включить клавиатуру».
2. Включите Yangi Alifbo Keyboard в списке и подтвердите предупреждение Android.
3. Выберите клавиатуру и печатайте.
```

### 2.3 Перевод uz (Manage translations → Uzbek)
Перед публикацией текст должен просмотреть носитель языка (ты).

**App name**
```
Yangi Alifbo Keyboard
```
**Short description** (70/80)
```
Yangi alifbo uçun klaviatura: Ö Ğ Ş Ç bir bosişda. Oflayn, reklamasiz.
```
**Full description**
```
Yangi Alifbo Keyboard özbek tilini yangi lotin alifbosida yozişga möljallangan bepul klaviaturadir.

2026-yil 21-oktyabrda imzolangan qonunga köra, 2027-yil 22-aprelda yangi alifbo kuçga kiradi: Oʻ → Ö, Gʻ → Ğ, Sh → Ş, Ch → Ç. «ng» endi alohida harf emas, tutuq belgisi (ʼ) saqlanadi. Bu klaviaturada yangi harflar alohida qatorda turadi, şuning uçun uzoq bosiş kerak emas: bir bosiş yetarli.

NIMALAR BOR
• Ö Ğ Ş Ç harflari va tutuq belgisi ʼ alohida qatorda
• Uç til: özbek (yangi alifbo), ingliz va rus
• Tilni tez almaştiriş: probelni çapga yoki öngga suriş yoki 🌐 tugmasi. 🌐 ni uzoq bosiş boşqa klaviaturani tanlaşga imkon beradi
• Ikki sahifali belgilar: pastki çiziq (_), tirnoqlar « » “ ” va tire
• Emoji paneli, oxirgi işlatilganlar bilan
• Yuqori qatordagi harfni uzoq bosiş raqam kiritadi
• Shift va Caps Lock, gap boşida avtomatik katta harf
• Tizim mavzusiga mos yoruğ va qoronği mavzu
• Öçiriş tugmasini uşlab turiş ketma-ket öçiradi
• Avtomatik almaştiriş: eski yozuvda yozilgan sh, ch, oʻ, gʻ yangi harflarga (Ş, Ç, Ö, Ğ) almaşadi; Backspace bekor qiladi
• Söz takliflari özbek klaviaturasida (öçirib qöyiş mumkin)
• Belgilangan matnni yangi lotin alifbosiga özgartiriş: eski lotin va kirill yozuvidan, matn menyusida
• Ixtiyoriy bufer almaşinuvi tarixi (dastlab öçirilgan)
• Sozlamalar: mavzu, klaviatura balandligi, raqamlar qatori, titraş, tovuş, tillar

MAXFIYLIK
• Butunlay oflayn: ilovada Internet ruxsati yöq
• Heç narsa yiğmaydi: akkaunt, reklama va analitika yöq
• Yozgan matningiz qurilmangizdan çiqmaydi

QANDAY BOŞLAŞ
1. Ilovani oçing va «Klaviaturani yoqiş» tugmasini bosing.
2. Röyxatda Yangi Alifbo Keyboard ni yoqing va Android ogohlantirişini tasdiqlang.
3. Klaviaturani tanlang va yozişni boşlang.
```

### 2.4 Графика
| Поле | Файл / требование |
|---|---|
| App icon (512×512 PNG, до 1 МБ) | `store/graphics/icon-512.png` |
| Feature graphic (1024×500, без прозрачности) | `store/graphics/feature-graphic-1024x500.png` |
| Phone screenshots (минимум 2, лучше 4–8; PNG/JPEG, ширина 320–3840 px, соотношение сторон не больше 2:1) | **ещё нет**, делаются на телефоне (см. раздел 8) |
| Tablet / Chromebook / Wear / TV | не нужны |

### 2.5 Категория и контакты (Store settings)
| Поле | Значение |
|---|---|
| App category | **Tools** (запасной вариант: Productivity) |
| Tags | Keyboard, Language (выбрать из предложенного списка) |
| Email address (публично) | `funnybeshryk@gmail.com` (тот же адрес указан в политике; если захочешь отдельный ящик, замени и там) |
| Phone | необязательно (для личного аккаунта Google может запросить для проверки, публично не показывается) |
| Website | необязательно; можно указать страницу политики после её публикации |

---

## 3. App content (Policy → App content)

### 3.1 Privacy policy
URL (после включения GitHub Pages):
```
https://funnybeshryk-afk.github.io/yangi_alifbo_keyboard/
```
Страница открыта на трёх языках (якоря `#en`, `#ru`, `#uz`). Перед вставкой открой ссылку в режиме инкогнито и проверь, что она работает. **Сейчас это предположение по схеме GitHub, страница ещё не проверена.**

### 3.2 App access
Выбрать: **All functionality is available without special access.**
В поле инструкций вставить (до 500 символов):
```
No login needed. Enable the keyboard first: open the app, tap "Enable keyboard", switch on "Yangi Alifbo Keyboard", tap OK on Android's standard warning, go back, then tap "Select keyboard" and choose it. Type in the test field. Uzbek layout has a row Ö Ğ Ş Ç ʼ; the globe key switches Uzbek/English/Russian. No permissions, no network, no ads.
```
(Полная версия: `store/reviewer-instructions.md`.)

### 3.3 Ads
**No, my app does not contain ads.**

### 3.4 Content rating (IARC-анкета)
Email для анкеты: тот же. Категория: **Utility, Productivity, Communication or Other** (если есть).

| Вопрос | Ответ |
|---|---|
| Насилие, кровь, страшный контент | No |
| Сексуальный контент, нагота | No |
| Ненормативная лексика | No |
| Наркотики, алкоголь, табак | No |
| Азартные игры | No |
| Пользователи общаются или обмениваются контентом внутри приложения | **No** (приложение само ничего не передаёт: это ввод текста в других приложениях) |
| Делится местоположением | No |
| Цифровые покупки | No (на этапе 5 с Pro поменять) |
| Неограниченный доступ в интернет / веб-контент | No |

Ожидаемый результат: самый низкий возрастной рейтинг (Everyone / 3+).

### 3.5 Target audience and content
- Возрастные группы: **13–15, 16–17, 18 and over**. Не отмечать «5 and under», «6–8», «9–12».
- Привлекательно ли приложение для детей: **No**.
- Если спросят про иконку и графику: нет (нет мультяшных персонажей).

### 3.6 Data safety
Ответы:

| Вопрос | Ответ |
|---|---|
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | не показывается при ответе «No» выше |
| Do you provide a way for users to request that their data is deleted? | не показывается при ответе «No» выше |
| Типы данных (Location, Personal info, Financial info, Health, Messages, Photos/videos, Audio, Files, Calendar, Contacts, App activity, Web browsing, App info and performance, Device or other IDs) | **ничего не отмечать** |
| Данные для рекламы, аналитики, персонализации | нет |
| Independent security review | не делали, не отмечать |

Почему «No»: набранный текст, подсказки слов, конвертер текста и необязательная история буфера обмена обрабатываются только на устройстве и не отправляются (в манифесте нет `INTERNET`, в коде нет сетевых вызовов и SDK). По правилам Google данные, обработанные только на устройстве, не считаются «собранными». Политика конфиденциальности это описывает.

### 3.7 Остальные декларации
| Раздел | Ответ |
|---|---|
| Government apps | No |
| Financial features | My app doesn't provide any financial features |
| Health apps | No / none |
| News apps | No |
| COVID-19 contact tracing and status | No |
| Advertising ID | **No** (в приложении нет `AD_ID`) |
| Permissions declarations (SMS, call log, accessibility, all-files access и т. д.) | не применимо: у приложения нет разрешений |
| Foreground services, exact alarms, full-screen intents, VPN | не применимо |
| Photo and video permissions | не применимо |
| Account deletion (удаление аккаунта) | не применимо: аккаунтов нет |
| Digital Services Act (статус trader, для EEA) | см. раздел 6 |

---

## 4. Release (Testing → Internal / Closed testing → Create new release)

| Поле | Значение |
|---|---|
| Play App Signing | включить (по умолчанию). Твой ключ станет ключом загрузки, итоговый ключ подписи хранит Google |
| App bundle | `app-release.aab` (0.2.0, код 1) |
| Release name | `0.2.0 (1)` |
| Countries / regions | рекомендую все доступные: приложение офлайн, ограничений нет. Минимум: Uzbekistan. Для закрытого теста страны можно сузить |

**Release notes** (до 500 символов на язык, вставлять с тегами):
```
<en-US>
First test release. Uzbek keyboard for the new Latin alphabet: row of Ö Ğ Ş Ç, auto-convert of sh/ch/o'/g', word suggestions, text converter, English and Russian layouts, themes, optional clipboard history. Please report anything odd, especially missing spaces or a hidden bottom row on your phone.
</en-US>
<ru-RU>
Первая тестовая версия. Узбекская клавиатура для новой латиницы: ряд Ö Ğ Ş Ç, автозамена sh/ch/o'/g', подсказки слов, конвертер текста, английская и русская раскладки, темы, необязательная история буфера. Сообщайте о любых странностях, особенно о пропавших пробелах и нижнем ряде, скрытом под панелью.
</ru-RU>
<uz>
Birinçi sinov versiyasi. Yangi lotin alifbosi uçun özbek klaviaturasi: Ö Ğ Ş Ç qatori, sh/ch/oʻ/gʻ avtomatik almaştiriş, söz takliflari, matn konvertori, ingliz va rus klaviaturalari, mavzular, ixtiyoriy bufer tarixi. Biror narsa xato işlasa, bizga yozing, ayniqsa probel va pastki qator haqida.
</uz>
```

Тестеры и 14 дней: `docs/CLOSED_TEST.md`. Приглашения: `store/testing/invite-ru.md`, `invite-uz.md`.

---

## 5. Чек-лист перед отправкой на ревью
- [ ] Политика открывается по публичному URL без входа; в ней имя и контакт, нет `{{...}}`
- [ ] Data safety сохранена (No data collected)
- [ ] Рейтинг получен (сертификат IARC виден)
- [ ] Целевая аудитория выбрана (13+), приложение не для детей
- [ ] Ads = No, App access заполнен
- [ ] Иконка, feature graphic и минимум 2 скриншота загружены
- [ ] Тексты en-US, ru-RU и uz загружены
- [ ] AAB загружен, версия 0.2.0 (1)
- [ ] Узбекский текст просмотрел носитель

---

## 6. Digital Services Act (trader status)
Если консоль спросит, являешься ли ты «trader» (требование для EEA): трейдером считают того, кто предлагает приложение в коммерческих целях. Сейчас приложение бесплатное, но планируется Pro (этап 5). Решение зависит от твоей ситуации, поэтому выбери сам и перечитай определение в консоли. Если ответишь «trader», **адрес, телефон и email могут показываться публично в карточке приложения** для пользователей в ЕС. Я это не проверял по актуальной формулировке: смотри вопрос в консоли.

---

## 7. Что в этой версии отличается от первой карточки
Описания обновлены для 0.2.0: добавлены автозамена, подсказки слов, конвертер текста, история буфера обмена и настройки. Нигде не заявлено то, чего нет в приложении. **Подсказки слов работают на временном словаре (10 тыс. слов, не проверен носителем):** для закрытого теста это допустимо, к production словарь нужно заменить на проверенный (`docs/DATA_SOURCES.md`).

---

## 8. Только владелец
1. **Включить GitHub Pages:** Settings → Pages → Deploy from a branch → `main` → `/docs`. Проверить, что страница открывается, и вставить ссылку в раздел 3.1.
2. **Скриншоты (4–8 штук)** с телефона: узбекская раскладка светлая и тёмная, смайлики, символы, русская раскладка. Набери в поле `özbek tili, ğoya, şahar, çiroyli`. Если соотношение сторон больше 2:1 (на телефонах 20:9 это так), обрежь строку статуса и панель.
3. **Просмотреть узбекские тексты** (описание, политика, чеклист) как носитель языка.
4. **Решить по trader/DSA** (раздел 6) и по списку стран.
5. **Имя разработчика** в Play Console должно совпадать с тем, что на странице политики («Yangi Alifbo»). Если отличается, скажи, поправлю страницу.
6. **Резервная копия** файла ключа `.jks` и паролей в двух местах.
7. Создать приложение, загрузить AAB во **внутренний тест**, пройти `docs/QA.md`, потом запустить **закрытый тест** (минимум 12 тестеров, 14 дней подряд, источник: [справка Google](https://support.google.com/googleplay/android-developer/answer/14151465)).
