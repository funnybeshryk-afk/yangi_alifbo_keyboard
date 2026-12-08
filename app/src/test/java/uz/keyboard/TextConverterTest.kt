package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextConverterTest {

    // ---------------------------------------------------------------- старая латиница → новая

    @Test
    fun oldToNewWordTable() {
        assertTrue(OldNewWords.PAIRS.size >= 50)
        for ((old, new) in OldNewWords.PAIRS) assertEquals(old, new, TextConverter.oldToNew(old))
    }

    @Test
    fun oldToNewTutuqBecomesModifierApostrophe() {
        for ((old, new) in OldNewWords.TUTUQ_PAIRS) assertEquals(old, new, TextConverter.oldToNew(old))
    }

    @Test
    fun oldToNewAllApostropheVariants() {
        for (a in OldNewWords.APOSTROPHES) {
            assertEquals("O${a}zbekiston g${a}oya to${a}g${a}ri", "Özbekiston ğoya töğri", TextConverter.oldToNew("O${a}zbekiston g${a}oya to${a}g${a}ri"))
        }
    }

    @Test
    fun oldToNewSentenceAndPunctuation() {
        assertEquals(
            "Özbekiston Respublikasi, Toşkent şahri.\nÇorşanba: 12:30!",
            TextConverter.oldToNew("O'zbekiston Respublikasi, Toshkent shahri.\nChorshanba: 12:30!"),
        )
        assertEquals("'salom' dedi", TextConverter.oldToNew("'salom' dedi"))
        assertEquals("", TextConverter.oldToNew(""))
    }

    @Test
    fun oldToNewIsIdempotent() {
        for ((_, new) in OldNewWords.PAIRS) assertEquals(new, TextConverter.oldToNew(new))
        for ((_, new) in OldNewWords.TUTUQ_PAIRS) assertEquals(new, TextConverter.oldToNew(new))
    }

    @Test
    fun oldToNewExceptionsTable() {
        val ex = setOf("mashhur")
        assertEquals("mashhur maşina mashhurlar", TextConverter.oldToNew("mashhur mashina mashhurlar", ex))
        assertEquals("Mashhur", TextConverter.oldToNew("Mashhur", ex))
    }

    // ---------------------------------------------------------------- кириллица → новая латиница

    private val cyrillic = listOf(
        "Ўзбекистон" to "Özbekiston",
        "ўқитувчи" to "öqituvçi",
        "ғоя" to "ğoya",
        "шаҳар" to "şahar",
        "чиройли" to "çiroyli",
        "Тошкент" to "Toşkent",
        "йил" to "yil",
        "ёмғир" to "yomğir",
        "юрак" to "yurak",
        "яхши" to "yaxşi",
        "эшик" to "eşik",
        "ер" to "yer",
        "ёки" to "yoki",
        "поезд" to "poyezd",
        "цирк" to "sirk",
        "Цирк" to "Sirk",
        "ЦИРК" to "SIRK",
        "конституция" to "konstitutsiya",
        "революция" to "revolyutsiya",
        "станция" to "stansiya",
        "функция" to "funksiya",
        "акция" to "aksiya",
        "съезд" to "sʼyezd",
        "объект" to "obʼyekt",
        "соль" to "sol",
        "дьявол" to "dyavol",
        "борщ" to "borşç",
        "тонг" to "tong",
        "ҳақиқат" to "haqiqat",
        "ҳуқуқ" to "huquq",
        "жим" to "jim",
        "хат" to "xat",
        "ЎЗБЕК" to "ÖZBEK",
        "ЕР" to "YER",
        "Я" to "Ya",
        "Ёнғин" to "Yonğin",
        "Республикаси" to "Respublikasi",
        "Ўзбекистон Республикаси" to "Özbekiston Respublikasi",
        "мактаб" to "maktab",
        "китоб" to "kitob",
        "ишчи" to "işçi",
        "чорсу" to "çorsu",
        "ўзбек тили" to "özbek tili",
        "Hello, мир! 123" to "Hello, mir! 123",
    )

    @Test
    fun cyrillicTable() {
        assertTrue(cyrillic.size >= 40)
        for ((src, expected) in cyrillic) assertEquals(src, expected, TextConverter.cyrillicToNew(src))
    }

    @Test
    fun cyrillicLeavesLatinAndDigitsAlone() {
        assertEquals("Salom, dunyo! 2027-04-22", TextConverter.cyrillicToNew("Salom, dunyo! 2027-04-22"))
        assertEquals("", TextConverter.cyrillicToNew(""))
    }

    // ---------------------------------------------------------------- новая → старая латиница

    private val newToOld = listOf(
        "özbek" to "oʻzbek",
        "ğoya" to "gʻoya",
        "şahar" to "shahar",
        "çiroyli" to "chiroyli",
        "Şahar" to "Shahar",
        "Çiroyli" to "Chiroyli",
        "ÖZBEK" to "OʻZBEK",
        "ŞAHAR" to "SHAHAR",
        "ÇIROYLI" to "CHIROYLI",
        "Özbekiston" to "Oʻzbekiston",
        "maʼlumot" to "maʼlumot",
        "tong" to "tong",
        "Toşkent" to "Toshkent",
    )

    @Test
    fun newToOldTable() {
        for ((new, expected) in newToOld) assertEquals(new, expected, TextConverter.newToOld(new))
    }

    @Test
    fun roundTripNewOldNew() {
        for ((_, new) in OldNewWords.PAIRS) {
            assertEquals(new, TextConverter.oldToNew(TextConverter.newToOld(new)))
        }
    }
}
