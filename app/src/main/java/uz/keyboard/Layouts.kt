package uz.keyboard

enum class KeyType { CHAR, SHIFT, DEL, SPACE, ENTER, LANG, EMOJI, SYMBOLS, SYM_PAGE, ABC, SPACER }

/**
 * @param label  что рисуем на кнопке (и что вводим для CHAR)
 * @param hint   что вводится по долгому нажатию (рисуется маленьким в углу)
 */
data class Key(
    val label: String,
    val type: KeyType = KeyType.CHAR,
    val weight: Float = 1f,
    val hint: String? = null,
)

enum class LayoutId { UZ, EN, RU, SYM1, SYM2 }

object Layouts {

    /**
     * Апостроф нового алфавита. Закон говорит просто «апостроф сохраняется».
     * Используем U+02BC (modifier letter apostrophe) — это "правильный" tutuq belgisi.
     * Если захочешь ASCII ' или ’ (U+2019) — меняй только здесь.
     */
    const val APOSTROPHE = "ʼ"

    /** Новые буквы узбекского алфавита (строчные; заглавные получаются через uppercase). */
    val UZ_NEW_LETTERS = listOf("ö", "ğ", "ş", "ç")

    private val DIGITS = "1234567890"

    private fun chars(s: String, digitHints: Boolean = false, hints: Map<Char, String> = emptyMap()): List<Key> =
        s.mapIndexed { i, c ->
            Key(c.toString(), hint = if (digitHints && i < DIGITS.length) DIGITS[i].toString() else hints[c])
        }

    // Долгое нажатие на символы страницы 1: типографика для узбекского и русского текста
    private val SYM1_HINTS = mapOf(
        '-' to "–", ';' to "—", '.' to "…", '\'' to "’", '"' to "«",
        '(' to "“", ')' to "”", '*' to "„", ':' to "‘",
        '!' to "¡", '?' to "¿", '$' to "€", '#' to "№", '/' to "\\", '+' to "±",
    )
    private val SYM2_HINTS = mapOf('>' to "»")

    private fun spacer(w: Float) = Key("", KeyType.SPACER, w)

    private fun bottomRow(sym: Boolean, page2: Boolean = false): List<Key> =
        if (sym) {
            listOf(
                Key("ABC", KeyType.ABC, 1.3f),
                if (page2) Key(APOSTROPHE, weight = 1f) else Key(",", weight = 1f),
                Key(" ", KeyType.SPACE, 4.6f),
                if (page2) Key("…", weight = 1f) else Key(".", weight = 1f, hint = "…"),
                Key("⏎", KeyType.ENTER, 1.3f),
            )
        } else {
            listOf(
                // Крайние кнопки уже, пробел шире: системная иконка IME у края навбара их не перекрывает.
                Key("?123", KeyType.SYMBOLS, 1.3f),
                Key("🌐", KeyType.LANG, 1f),
                Key("😊", KeyType.EMOJI, 1f),
                Key(",", weight = 0.8f),
                Key(" ", KeyType.SPACE, 3.6f),
                Key(".", weight = 0.8f),
                Key("⏎", KeyType.ENTER, 1.3f),
            )
        }

    fun rows(id: LayoutId): List<List<Key>> = when (id) {

        // Новая латиница: отдельный ряд с Ö Ğ Ş Ç ʼ — одно касание, без долгих нажатий.
        LayoutId.UZ -> listOf(
            UZ_NEW_LETTERS.map { Key(it, weight = 2f) } + Key(APOSTROPHE, weight = 2f),
            chars("qwertyuiop", digitHints = true),
            listOf(spacer(0.5f)) + chars("asdfghjkl") + spacer(0.5f),
            listOf(Key("⇧", KeyType.SHIFT, 1.5f)) + chars("zxcvbnm") + Key("⌫", KeyType.DEL, 1.5f),
            bottomRow(sym = false),
        )

        LayoutId.EN -> listOf(
            chars("qwertyuiop", digitHints = true),
            listOf(spacer(0.5f)) + chars("asdfghjkl") + spacer(0.5f),
            listOf(Key("⇧", KeyType.SHIFT, 1.5f)) + chars("zxcvbnm") + Key("⌫", KeyType.DEL, 1.5f),
            bottomRow(sym = false),
        )

        LayoutId.RU -> listOf(
            chars("йцукенгшщзхъ", digitHints = true),
            chars("фывапролджэ"),
            listOf(Key("⇧", KeyType.SHIFT, 1.3f)) + chars("ячсмитьбюё") + Key("⌫", KeyType.DEL, 1.3f),
            bottomRow(sym = false),
        )

        LayoutId.SYM1 -> listOf(
            chars("1234567890"),
            chars("@#\$_&-+()/", hints = SYM1_HINTS),
            listOf(Key("=\\<", KeyType.SYM_PAGE, 1.5f)) + chars("*\"':;!?", hints = SYM1_HINTS) + Key("⌫", KeyType.DEL, 1.5f),
            bottomRow(sym = true),
        )

        LayoutId.SYM2 -> listOf(
            chars("~`|•√π÷×¶∆"),
            chars("£€¥₽₸^°=<>", hints = SYM2_HINTS),
            // 9 символов в ряду: боковые кнопки по 1, чтобы клавиши не стали уже, чем раньше
            listOf(Key("?123", KeyType.SYM_PAGE, 1f)) + chars("\\©®™%[]{}") + Key("⌫", KeyType.DEL, 1f),
            bottomRow(sym = true, page2 = true),
        )
    }

    /** Раскладка с необязательным цифровым рядом сверху. Цифры на долгое нажатие тогда убираем (они уже на виду). */
    fun rows(id: LayoutId, numberRow: Boolean): List<List<Key>> {
        val base = rows(id)
        if (!numberRow || id !in ORDER) return base
        val digits = DIGITS.map { it.toString() }
        val stripped = base.map { row ->
            row.map { k -> if (k.type == KeyType.CHAR && k.hint in digits) k.copy(hint = null) else k }
        }
        return listOf(DIGITS.map { Key(it.toString()) }) + stripped
    }

    /** Подпись на пробеле: только код текущего языка. */
    fun shortTitle(id: LayoutId): String = when (id) {
        LayoutId.UZ -> "UZ"
        LayoutId.EN -> "EN"
        LayoutId.RU -> "RU"
        else -> ""
    }

    /** Языки по кругу, в порядке переключения. */
    val ORDER = listOf(LayoutId.UZ, LayoutId.EN, LayoutId.RU)

    /** Языки в переключателе по настройкам: узбекский всегда, английский и русский по желанию. */
    fun order(en: Boolean, ru: Boolean): List<LayoutId> = buildList {
        add(LayoutId.UZ)
        if (en) add(LayoutId.EN)
        if (ru) add(LayoutId.RU)
    }

    fun next(id: LayoutId, order: List<LayoutId>): LayoutId {
        val i = order.indexOf(id)
        return if (i < 0) order.first() else order[(i + 1) % order.size]
    }

    fun prev(id: LayoutId, order: List<LayoutId>): LayoutId {
        val i = order.indexOf(id)
        return if (i < 0) order.first() else order[(i + order.size - 1) % order.size]
    }

    fun next(id: LayoutId): LayoutId = ORDER[(ORDER.indexOf(id) + 1) % ORDER.size]

    fun prev(id: LayoutId): LayoutId = ORDER[(ORDER.indexOf(id) + ORDER.size - 1) % ORDER.size]
}
