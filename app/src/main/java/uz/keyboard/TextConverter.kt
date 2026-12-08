package uz.keyboard

/**
 * Конвертер текста между узбекскими алфавитами. Чистый Kotlin, без Android, тестируется на JVM.
 *  - [oldToNew]: старая латиница → новая (Ö Ğ Ş Ç ʼ);
 *  - [cyrillicToNew]: кириллица → новая латиница;
 *  - [newToOld]: новая латиница → старая (oʻ gʻ sh ch).
 */
object TextConverter {

    private const val TUTUQ = 'ʼ'   // ʼ  апостроф нового алфавита и tutuq старого
    private const val OKINA = 'ʻ'   // ʻ  в старой латинице: oʻ, gʻ

    // ------------------------------------------------------------ старая латиница → новая

    fun oldToNew(text: String, exceptions: Set<String> = UzAutoConvert.EXCEPTIONS): String {
        val sb = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            val lc = c.lowercaseChar()
            val next = text.getOrNull(i + 1)
            if (next != null && !inException(text, i, exceptions)) {
                val letter: Char? = when {
                    lc == 's' && next.lowercaseChar() == 'h' -> 'ş'
                    lc == 'c' && next.lowercaseChar() == 'h' -> 'ç'
                    lc == 'o' && UzAutoConvert.isApostrophe(next) -> 'ö'
                    lc == 'g' && UzAutoConvert.isApostrophe(next) -> 'ğ'
                    else -> null
                }
                if (letter != null) {
                    sb.append(if (c.isUpperCase()) letter.uppercaseChar() else letter)
                    i += 2
                    continue
                }
            }
            // апостроф между буквами (tutuq: ma'no, ta'sir) приводим к ʼ
            val tutuq = UzAutoConvert.isApostrophe(c) && i > 0 && text[i - 1].isLetter() && next != null && next.isLetter()
            sb.append(if (tutuq) TUTUQ else c)
            i++
        }
        return sb.toString()
    }

    private fun inException(text: String, index: Int, exceptions: Set<String>): Boolean {
        if (exceptions.isEmpty()) return false
        var start = index
        while (start > 0 && isWordChar(text[start - 1])) start--
        var end = index
        while (end < text.length && isWordChar(text[end])) end++
        return UzAutoConvert.inExceptionStem(text.substring(start, end), index - start, exceptions)
    }

    private fun isWordChar(c: Char) = c.isLetter() || UzAutoConvert.isApostrophe(c)

    // ------------------------------------------------------------ кириллица → новая латиница

    private val CYR_VOWELS = "аеёиоуэюяўы"

    /**
     * Правила: е → ye в начале слова, после гласной и после ъ/ь, иначе e; ц → ts между двумя гласными (konstitutsiya),
     * иначе s: в начале и конце слова, после согласной (sirk, stansiya, aksiya). Источник правила:
     * kun.uz, «senariymi yoki ssenariy: ts tovushli so'zlar imlosi» (не официальный свод, см. docs/TEXT_CONVERTER.md); ъ → ʼ; ь опускается; щ → şç; ё, ю, я → yo, yu, ya; ў → ö; ғ → ğ; қ → q; ҳ → h; ч → ç; ш → ş;
     * ы → i; э → e. Остальные символы не меняются.
     */
    fun cyrillicToNew(text: String): String {
        val sb = StringBuilder(text.length + 8)
        for (i in text.indices) {
            val c = text[i]
            val lower = c.lowercaseChar()
            val prev = if (i > 0) text[i - 1].lowercaseChar() else null
            val nextLower = text.getOrNull(i + 1)?.lowercaseChar()
            val atStartOrAfterVowel = prev == null || !prev.isLetter() || prev in CYR_VOWELS
            val out: String = when (lower) {
                'а' -> "a"
                'б' -> "b"
                'в' -> "v"
                'г' -> "g"
                'д' -> "d"
                'е' -> if (atStartOrAfterVowel || prev == 'ъ' || prev == 'ь') "ye" else "e"
                'ё' -> "yo"
                'ж' -> "j"
                'з' -> "z"
                'и' -> "i"
                'й' -> "y"
                'к' -> "k"
                'л' -> "l"
                'м' -> "m"
                'н' -> "n"
                'о' -> "o"
                'п' -> "p"
                'р' -> "r"
                'с' -> "s"
                'т' -> "t"
                'у' -> "u"
                'ф' -> "f"
                'х' -> "x"
                'ц' -> if (prev != null && prev in CYR_VOWELS && nextLower != null && nextLower in CYR_VOWELS) "ts" else "s"
                'ч' -> "ç"
                'ш' -> "ş"
                'щ' -> "şç"
                'ъ' -> TUTUQ.toString()
                'ь' -> ""
                'ы' -> "i"
                'э' -> "e"
                'ю' -> "yu"
                'я' -> "ya"
                'ў' -> "ö"
                'қ' -> "q"
                'ғ' -> "ğ"
                'ҳ' -> "h"
                else -> {
                    sb.append(c)
                    continue
                }
            }
            sb.append(applyCase(out, c.isUpperCase(), upperContext(text, i)))
        }
        return sb.toString()
    }

    /** Заглавная кириллическая буква вокруг: тогда многобуквенные замены пишем целиком заглавными (ЕР → YER). */
    private fun upperContext(text: String, i: Int): Boolean {
        val next = text.getOrNull(i + 1)
        if (next != null && next.isLetter()) return next.isUpperCase()
        val prev = if (i > 0) text[i - 1] else null
        return prev != null && prev.isLetter() && prev.isUpperCase()
    }

    private fun applyCase(out: String, upper: Boolean, allUpper: Boolean): String = when {
        !upper || out.isEmpty() -> out
        out.length == 1 -> out.uppercase()
        allUpper -> out.uppercase()
        else -> out.substring(0, 1).uppercase() + out.substring(1)
    }

    // ------------------------------------------------------------ новая латиница → старая

    fun newToOld(text: String): String {
        val sb = StringBuilder(text.length + 8)
        for (i in text.indices) {
            val c = text[i]
            val upper = c.isUpperCase()
            when (c.lowercaseChar()) {
                'ö' -> sb.append(if (upper) 'O' else 'o').append(OKINA)
                'ğ' -> sb.append(if (upper) 'G' else 'g').append(OKINA)
                'ş' -> sb.append(digraph('s', upper, neighborUpper(text, i)))
                'ç' -> sb.append(digraph('c', upper, neighborUpper(text, i)))
                else -> sb.append(c)
            }
        }
        return sb.toString()
    }

    private fun digraph(first: Char, upper: Boolean, allUpper: Boolean): String = when {
        !upper -> "${first}h"
        allUpper -> "${first.uppercaseChar()}H"
        else -> "${first.uppercaseChar()}h"
    }

    private fun neighborUpper(text: String, i: Int): Boolean {
        val next = text.getOrNull(i + 1)
        val prev = if (i > 0) text[i - 1] else null
        return (next != null && next.isLetter() && next.isUpperCase()) || (prev != null && prev.isLetter() && prev.isUpperCase())
    }
}
