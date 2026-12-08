# Инструкция для ревьюера Google Play (вставить в App access → Instructions)

Текст ниже на английском, его можно вставлять как есть (лимит поля, если есть, ~500 символов; короткая версия внизу).

## Полная версия

Yangi Alifbo Keyboard is a keyboard (input method). No login or account is needed. To test it, the keyboard must first be enabled in system settings:

1. Install and open the app. The first screen shows two steps.
2. Tap "Enable keyboard" (the button opens Android keyboard settings). Switch on "Yangi Alifbo Keyboard (Ö Ğ Ş Ç)". Android shows a standard warning for every third-party keyboard; tap OK. Press Back to return to the app.
   (Manual path: Settings → System → Languages & input → On-screen keyboard → Manage on-screen keyboards.)
3. The app then opens the system keyboard picker by itself. If it does not, tap "Select keyboard" and choose "Yangi Alifbo Keyboard".
4. Tap the test field at the bottom of the app and type.

What to check:
- The top row of the Uzbek layout has Ö Ğ Ş Ç ʼ (new Uzbek Latin alphabet).
- The globe key (🌐) switches Uzbek / English / Russian; long-press on it opens the system keyboard picker. Swiping on the space bar also switches language.
- "?123" opens symbols; "😊" opens the emoji panel.

The app is fully offline: it declares no permissions (no INTERNET), has no ads, no accounts and no third-party SDKs. Typed text is only passed to the app being typed in and is never stored or transmitted.

## Короткая версия (≤ 500 символов)

No login needed. Enable the keyboard first: open the app, tap "Enable keyboard", switch on "Yangi Alifbo Keyboard", tap OK on Android's standard warning, go back, then tap "Select keyboard" and choose it. Type in the test field. Uzbek layout has a row Ö Ğ Ş Ç ʼ; the globe key switches Uzbek/English/Russian. No permissions, no network, no ads.
