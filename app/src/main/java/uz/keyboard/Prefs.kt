package uz.keyboard

import android.content.Context
import android.content.SharedPreferences

/** Настройки клавиатуры. Всё хранится локально в SharedPreferences, наружу ничего не уходит. */
object Prefs {
    const val FILE = "uz_keyboard"

    const val KEY_HAPTIC = "haptic"
    const val KEY_AUTO_CONVERT = "auto_convert"

    fun of(ctx: Context): SharedPreferences = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Вибрация при нажатии клавиш. По умолчанию включена. */
    fun haptic(ctx: Context): Boolean = of(ctx).getBoolean(KEY_HAPTIC, true)

    /** Автозамена sh, ch, o', g' на Ş, Ç, Ö, Ğ в узбекской раскладке. По умолчанию включена. */
    fun autoConvert(ctx: Context): Boolean = of(ctx).getBoolean(KEY_AUTO_CONVERT, true)

    fun set(ctx: Context, key: String, value: Boolean) {
        of(ctx).edit().putBoolean(key, value).apply()
    }
}
