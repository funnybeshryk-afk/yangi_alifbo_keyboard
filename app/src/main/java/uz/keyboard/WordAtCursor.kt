package uz.keyboard

import android.text.InputType

/** Какое слово набирается сейчас и можно ли в этом поле показывать подсказки. Чистая логика, тестируется на JVM. */
object WordAtCursor {

    private const val TUTUQ = 'ʼ'

    fun isWordChar(c: Char): Boolean = c.isLetter() || c == TUTUQ

    /** Слово, которое заканчивается у курсора ([before] = текст слева). Пусто, если слева пробел, знак или цифра. */
    fun current(before: CharSequence): String {
        var i = before.length
        while (i > 0 && isWordChar(before[i - 1])) i--
        while (i < before.length && before[i] == TUTUQ) i++ // апостроф в начале слова не часть слова
        return before.substring(i)
    }

    /** Подсказки не показываем в паролях, email, адресах и полях, где приложение просило не предлагать варианты. */
    fun suggestionsAllowed(inputType: Int): Boolean {
        if (inputType and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT) return false
        if (inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0) return false
        return when (inputType and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI,
            -> false
            else -> true
        }
    }
}
