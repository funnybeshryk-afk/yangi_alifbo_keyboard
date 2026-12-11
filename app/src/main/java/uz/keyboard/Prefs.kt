package uz.keyboard

import android.content.Context
import android.content.SharedPreferences

/** Настройки клавиатуры. Всё хранится локально в SharedPreferences, наружу ничего не уходит. */
object Prefs {
    const val FILE = "uz_keyboard"

    const val KEY_HAPTIC = "haptic"
    const val KEY_SOUND = "sound"
    const val KEY_AUTO_CONVERT = "auto_convert"
    const val KEY_NUMBER_ROW = "number_row"
    const val KEY_LANG_EN = "lang_en"
    const val KEY_LANG_RU = "lang_ru"
    const val KEY_THEME = "theme"
    const val KEY_HEIGHT = "height"
    const val KEY_CLIPBOARD = "clipboard_history"
    const val KEY_SUGGESTIONS = "suggestions"
    const val KEY_PERSONAL_WORDS = "personal_words"
    private const val KEY_PERSONAL_DATA = "personal_words_data"
    private const val KEY_CLIP_HISTORY = "clip_history"

    const val THEME_AUTO = "auto"
    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"

    const val HEIGHT_SMALL = "small"
    const val HEIGHT_NORMAL = "normal"
    const val HEIGHT_LARGE = "large"

    fun of(ctx: Context): SharedPreferences = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Вибрация при нажатии клавиш. По умолчанию включена. */
    fun haptic(ctx: Context): Boolean = of(ctx).getBoolean(KEY_HAPTIC, true)

    /** Звук нажатия (системный звук касаний, учитывает настройку телефона). По умолчанию выключен. */
    fun sound(ctx: Context): Boolean = of(ctx).getBoolean(KEY_SOUND, false)

    /** Автозамена sh, ch, o', g' на Ş, Ç, Ö, Ğ в узбекской раскладке. По умолчанию включена. */
    fun autoConvert(ctx: Context): Boolean = of(ctx).getBoolean(KEY_AUTO_CONVERT, true)

    /** Цифровой ряд сверху. По умолчанию выключен (цифры на долгом нажатии). */
    fun numberRow(ctx: Context): Boolean = of(ctx).getBoolean(KEY_NUMBER_ROW, false)

    fun langEn(ctx: Context): Boolean = of(ctx).getBoolean(KEY_LANG_EN, true)

    fun langRu(ctx: Context): Boolean = of(ctx).getBoolean(KEY_LANG_RU, true)

    /** Тема клавиатуры: auto (как в системе), light, dark. */
    fun theme(ctx: Context): String = of(ctx).getString(KEY_THEME, THEME_AUTO) ?: THEME_AUTO

    fun height(ctx: Context): String = of(ctx).getString(KEY_HEIGHT, HEIGHT_NORMAL) ?: HEIGHT_NORMAL

    /** Высота ряда клавиш в dp по настройке «Высота клавиатуры». */
    fun rowHeightDp(ctx: Context): Int = when (height(ctx)) {
        HEIGHT_SMALL -> 52
        HEIGHT_LARGE -> 68
        else -> 60
    }

    /** Полоса подсказок слов в узбекской раскладке. Словарь встроен, всё считается на устройстве. По умолчанию включена. */
    fun suggestions(ctx: Context): Boolean = of(ctx).getBoolean(KEY_SUGGESTIONS, true)

    /** Личный словарь: запоминать новые слова пользователя. По умолчанию ВЫКЛЮЧЕН: включается осознанно. */
    fun personalWords(ctx: Context): Boolean = of(ctx).getBoolean(KEY_PERSONAL_WORDS, false)

    fun loadPersonalWords(ctx: Context): PersonalWords = PersonalWords.decode(of(ctx).getString(KEY_PERSONAL_DATA, null))

    fun savePersonalWords(ctx: Context, words: PersonalWords) {
        of(ctx).edit().putString(KEY_PERSONAL_DATA, words.encode()).apply()
    }

    fun clearPersonalWords(ctx: Context) {
        of(ctx).edit().remove(KEY_PERSONAL_DATA).apply()
    }

    /** История буфера обмена (последние 10). По умолчанию ВЫКЛЮЧЕНА: пользователь включает осознанно. */
    fun clipboardHistory(ctx: Context): Boolean = of(ctx).getBoolean(KEY_CLIPBOARD, false)

    fun loadClipHistory(ctx: Context): ClipHistory = ClipHistory.decode(of(ctx).getString(KEY_CLIP_HISTORY, null))

    fun saveClipHistory(ctx: Context, history: ClipHistory) {
        of(ctx).edit().putString(KEY_CLIP_HISTORY, history.encode()).apply()
    }

    fun clearClipHistory(ctx: Context) {
        of(ctx).edit().remove(KEY_CLIP_HISTORY).apply()
    }

    fun set(ctx: Context, key: String, value: Boolean) {
        of(ctx).edit().putBoolean(key, value).apply()
    }

    fun setString(ctx: Context, key: String, value: String) {
        of(ctx).edit().putString(key, value).apply()
    }
}
