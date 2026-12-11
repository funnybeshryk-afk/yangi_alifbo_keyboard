package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalWordsTest {

    @Test
    fun wordIsSuggestableOnlyAfterSeenTwice() {
        val p = PersonalWords()
        assertTrue(p.learn("Dilnoza"))
        assertTrue(p.suggestable().isEmpty())
        assertTrue(p.learn("dilnoza"))
        assertEquals(mapOf("dilnoza" to 2), p.suggestable())
    }

    @Test
    fun rejectsShortLongAndNonWords() {
        val p = PersonalWords()
        assertFalse(p.learn("ab"))
        assertFalse(p.learn("a".repeat(31)))
        assertFalse(p.learn("abc123"))
        assertFalse(p.learn("ʼʼʼ"))
        assertFalse(p.learn("a b c"))
        assertEquals(0, p.size)
    }

    @Test
    fun keepsAtMostMaxAndDropsRarest() {
        val p = PersonalWords(max = 3)
        p.learn("aaa"); p.learn("aaa")
        p.learn("bbb"); p.learn("bbb")
        p.learn("ccc")
        p.learn("ddd") // переполнение: уходит самое редкое и старое, то есть ccc
        assertEquals(3, p.size)
        assertEquals(setOf("aaa", "bbb"), p.suggestable().keys)
        p.learn("ddd")
        assertEquals(setOf("aaa", "bbb", "ddd"), p.suggestable().keys)
    }

    @Test
    fun encodeDecodeRoundTrip() {
        val p = PersonalWords()
        repeat(3) { p.learn("şaxzod") }
        repeat(2) { p.learn("moʼjiza") }
        val back = PersonalWords.decode(p.encode())
        assertEquals(p.suggestable(), back.suggestable())
        assertEquals(3, back.suggestable()["şaxzod"])
    }

    @Test
    fun decodeSkipsBrokenLines() {
        val back = PersonalWords.decode("abcd\t3\nbad\nxx\t5\nefgh\tnotnumber\nijkl\t-1\nmnop\t2")
        assertEquals(setOf("abcd", "mnop"), back.suggestable().keys)
        assertEquals(0, PersonalWords.decode(null).size)
        assertEquals(0, PersonalWords.decode("").size)
    }

    @Test
    fun clearEmpties() {
        val p = PersonalWords()
        repeat(2) { p.learn("test") }
        p.clear()
        assertEquals(0, p.size)
        assertEquals("", p.encode())
    }

    @Test
    fun personalWordIsOfferedFirstByBoostedSuggester() {
        val s = Suggester(listOf("dilorom", "dilshod"), listOf(50, 40))
        val p = PersonalWords()
        repeat(2) { p.learn("dilnoza") }
        assertEquals("dilnoza", s.suggest("dil", extra = p.suggestable()).first())
        assertTrue(s.contains("Dilorom"))
        assertFalse(s.contains("dilnoza"))
    }
}
