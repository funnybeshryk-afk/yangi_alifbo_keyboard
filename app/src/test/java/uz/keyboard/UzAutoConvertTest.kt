package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UzAutoConvertTest {

    /** Имитация набора: как сервис, символ за символом. Возвращает текст и последнюю замену с откатом. */
    private class Typed(val text: String, val lastUndo: Pair<String, String>?)

    private fun type(s: String, exceptions: Set<String> = emptySet()): Typed {
        val buf = StringBuilder()
        var undo: Pair<String, String>? = null
        for (ch in s) {
            val r = UzAutoConvert.onChar(buf, ch, exceptions)
            if (r == null) {
                buf.append(ch)
                undo = null
            } else {
                buf.setLength(buf.length - r.deleteBefore)
                buf.append(r.insert)
                undo = r.original?.let { r.insert to it }
            }
        }
        return Typed(buf.toString(), undo)
    }

    @Test
    fun wordTable() {
        assertTrue("мало слов в таблице", OldNewWords.PAIRS.size >= 50)
        for ((old, new) in OldNewWords.PAIRS) assertEquals("набор '$old'", new, type(old).text)
    }

    @Test
    fun allApostropheVariantsGiveSameLetters() {
        for (a in OldNewWords.APOSTROPHES) {
            assertEquals("o$a", "özbek", type("o${a}zbek").text)
            assertEquals("g$a", "ğoya", type("g${a}oya").text)
            assertEquals("O$a", "Özbek", type("O${a}zbek").text)
            assertEquals("G$a", "Ğoya", type("G${a}oya").text)
            assertEquals("to${a}g${a}ri", "töğri", type("to${a}g${a}ri").text)
        }
    }

    @Test
    fun caseOfDigraphFollowsFirstLetter() {
        assertEquals("Ş", type("Sh").text)
        assertEquals("Ş", type("SH").text)
        assertEquals("ş", type("sh").text)
        assertEquals("ş", type("sH").text)
        assertEquals("Ç", type("Ch").text)
        assertEquals("Ö", type("O'").text)
        assertEquals("Ğ", type("G'").text)
    }

    @Test
    fun tutuqAndNgAreNotTouched() {
        assertEquals("ma'no", type("ma'no").text)
        assertEquals("tong", type("tong").text)
        assertEquals("'salom'", type("'salom'").text)
        assertEquals("don't", type("don't").text)
    }

    @Test
    fun doesNothingOnEmptyTextOrNonLetters() {
        assertNull(UzAutoConvert.onChar("", 'h'))
        assertNull(UzAutoConvert.onChar("", '\''))
        assertNull(UzAutoConvert.onChar("1", 'h'))
        assertNull(UzAutoConvert.onChar("a ", 'h'))
        assertNull(UzAutoConvert.onChar("s ", 'h'))
    }

    @Test
    fun sentence() {
        assertEquals(
            "Özbekiston Respublikasi, Toşkent şahri.",
            type("O'zbekiston Respublikasi, Toshkent shahri.").text,
        )
    }

    @Test
    fun backspaceUndoRestoresTypedChars() {
        for ((typedWord, expectedUndo) in listOf("sh" to "sh", "ch" to "ch", "o'" to "o'", "g‘" to "g‘", "SH" to "SH", "Oʻ" to "Oʻ")) {
            val t = type(typedWord)
            assertNotNull(typedWord, t.lastUndo)
            val (inserted, original) = t.lastUndo!!
            // как в сервисе: удалить inserted, вставить original
            assertTrue(t.text.endsWith(inserted))
            assertEquals(expectedUndo, t.text.removeSuffix(inserted) + original)
        }
    }

    @Test
    fun undoOnlyForTheLastConversion() {
        // после следующей обычной буквы отката уже нет
        assertNull(type("sha").lastUndo)
        assertNotNull(type("kash").lastUndo)
    }

    @Test
    fun exceptionStemKeepsSeparateLetters() {
        val ex = setOf("mashhur")
        assertEquals("mashhur", type("mashhur", ex).text)
        assertEquals("mashhurlar", type("mashhurlar", ex).text)
        assertEquals("Mashhur", type("Mashhur", ex).text)
        // обычные слова с тем же началом не страдают
        assertEquals("maşina", type("mashina", ex).text)
        assertEquals("maşq", type("mashq", ex).text)
        assertEquals("şahar", type("shahar", ex).text)
    }

    @Test
    fun withoutExceptionsMashhurFollowsDigraphRule() {
        // «mashhur» = sh + h: в новой латинице ş + h. Пока в таблице исключений ничего нет.
        assertEquals("maşhur", type("mashhur").text)
    }
}
