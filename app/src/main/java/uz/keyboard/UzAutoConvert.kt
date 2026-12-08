package uz.keyboard

/**
 * Автоконвертация старой привычки в новую латиницу при наборе: sh→ş, ch→ç, o'→ö, g'→ğ
 * (апострофы: ' ‘ ’ ʻ ʼ ` ´). Чистый Kotlin, без Android, тестируется на JVM.
 *
 * Использование: перед вставкой символа вызвать [onChar] с текстом слева от курсора.
 * Если вернулся [Replacement], нужно удалить [Replacement.deleteBefore] символов перед курсором
 * и вставить [Replacement.insert] вместо самого символа. Если [Replacement.original] не null,
 * то Backspace сразу после замены возвращает [Replacement.original].
 */
object UzAutoConvert {

    class Replacement(val deleteBefore: Int, val insert: String, val original: String?)

    private const val APOSTROPHES = "'‘’ʻʼ`´"
    private const val TUTUQ = 'ʼ'
    private const val NEW_LETTERS = "öğşç"
    private const val MAX_WORD = 40

    /**
     * Таблица исключений: основы слов, где «sh», «ch», «o'», «g'» НЕ диграфы (буквы s+h, c+h раздельно).
     * Формат: старая латиница, нижний регистр, апостроф ASCII ('). Слово с суффиксами совпадает по основе.
     * Пока пусто: список должен подтвердить носитель языка/филолог (см. docs/AUTOCONVERT.md).
     */
    val EXCEPTIONS: Set<String> = emptySet()

    fun isApostrophe(c: Char): Boolean = APOSTROPHES.indexOf(c) >= 0

    fun onChar(before: CharSequence, typed: Char, exceptions: Set<String> = EXCEPTIONS): Replacement? {
        val prev = before.lastOrNull() ?: return null
        val t = typed.lowercaseChar()
        val p = prev.lowercaseChar()
        val letter: Char? = when {
            t == 'h' && p == 's' -> 'ş'
            t == 'h' && p == 'c' -> 'ç'
            isApostrophe(typed) && p == 'o' -> 'ö'
            isApostrophe(typed) && p == 'g' -> 'ğ'
            else -> null
        }
        if (letter != null) {
            val out = if (prev.isUpperCase()) letter.uppercaseChar() else letter
            return Replacement(1, out.toString(), prev.toString() + typed)
        }
        return if (typed.isLetter()) revertIfException(before, typed, exceptions) else null
    }

    /**
     * Мы конвертируем сразу, не зная продолжения слова. Если набранное продолжение совпало с началом
     * слова-исключения, возвращаем в слове старые буквы (ş→sh и т. д.) и дописываем символ.
     */
    private fun revertIfException(before: CharSequence, typed: Char, exceptions: Set<String>): Replacement? {
        if (exceptions.isEmpty()) return null
        var start = before.length
        while (start > 0 && before.length - start < MAX_WORD && before[start - 1].isLetter()) start--
        val word = before.subSequence(start, before.length).toString()
        if (word.none { it.lowercaseChar() in NEW_LETTERS }) return null
        val old = toOld(word)
        val candidate = normalize(old + typed)
        if (exceptions.none { it.startsWith(candidate) }) return null
        return Replacement(word.length, old + typed, null)
    }

    /** Слово в новой латинице обратно в набранную форму (для сравнения с исключениями). */
    private fun toOld(word: String): String {
        val sb = StringBuilder()
        for (ch in word) {
            val upper = ch.isUpperCase()
            when (ch.lowercaseChar()) {
                'ö' -> sb.append(if (upper) 'O' else 'o').append(TUTUQ)
                'ğ' -> sb.append(if (upper) 'G' else 'g').append(TUTUQ)
                'ş' -> sb.append(if (upper) "Sh" else "sh")
                'ç' -> sb.append(if (upper) "Ch" else "ch")
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    internal fun normalize(s: String): String {
        val sb = StringBuilder(s.length)
        for (ch in s.lowercase()) sb.append(if (isApostrophe(ch)) '\'' else ch)
        return sb.toString()
    }

    /** true, если позиция [index] слова [wordLower] (старая латиница, нижний регистр) лежит внутри основы-исключения. */
    internal fun inExceptionStem(wordLower: String, index: Int, exceptions: Set<String>): Boolean {
        val w = normalize(wordLower)
        return exceptions.any { w.startsWith(it) && index < it.length }
    }
}
