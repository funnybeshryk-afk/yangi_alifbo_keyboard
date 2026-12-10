package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuggesterTest {

    private val s = Suggester(
        listOf("kitob", "kitoblar", "kitobxon", "kim", "kino", "bilan", "bir", "ham", "ğalaba"),
        listOf(50, 30, 5, 80, 20, 100, 90, 120, 7),
    )

    @Test fun emptyInputGivesNothing() = assertEquals(emptyList<String>(), s.suggest(""))

    @Test fun prefixSortedByFrequency() = assertEquals(listOf("kim", "kitob", "kitoblar"), s.suggest("ki"))

    @Test fun limitIsRespected() = assertEquals(1, s.suggest("ki", limit = 1).size)

    @Test fun exactWordIsKept() = assertEquals("kitob", s.suggest("kitob").first())

    @Test fun typoSubstitution() = assertTrue("bilan" in s.suggest("bilen"))

    @Test fun typoTransposition() = assertTrue("bilan" in s.suggest("blian"))

    @Test fun typoMissingLetter() = assertTrue("kitob" in s.suggest("ktob"))

    @Test fun noTypoFixForTwoLetters() = assertFalse("ham" in s.suggest("hx"))

    @Test fun capitalizedPrefixKeepsCase() = assertEquals("Kitob", s.suggest("Kito").first { it.equals("kitob", ignoreCase = true) })

    @Test fun upperCaseIsKept() = assertEquals("KITOB", s.suggest("KITO").first { it.equals("kitob", ignoreCase = true) })

    @Test fun newLetterPrefix() = assertEquals(listOf("ğalaba"), s.suggest("ğa"))

    @Test fun userWordRanksFirst() {
        val r = s.suggest("ki", extra = mapOf("kiyim" to 1))
        assertEquals("kiyim", r.first())
    }

    @Test fun userWordNotDuplicated() {
        val r = s.suggest("ki", extra = mapOf("kitob" to 1), limit = 5)
        assertEquals(r.distinct(), r)
    }

    @Test fun fromTsvSkipsBrokenLines() {
        val d = Suggester.fromTsv(sequenceOf("kitob\t50", "bad line", "\t5", "kim\tabc", "kino\t20"))
        assertEquals(2, d.size)
        assertEquals(listOf("kitob", "kino"), d.suggest("ki"))
    }

    @Test fun withinOneRules() {
        assertTrue(Suggester.withinOne("kitob", "kitob"))
        assertTrue(Suggester.withinOne("kitob", "kitab"))
        assertTrue(Suggester.withinOne("kitob", "ktob"))
        assertTrue(Suggester.withinOne("kitob", "kitoob"))
        assertTrue(Suggester.withinOne("kitob", "ktiob"))
        assertFalse(Suggester.withinOne("kitob", "kitabx"))
        assertFalse(Suggester.withinOne("kitob", "katab"))
        assertFalse(Suggester.withinOne("ab", "abcd"))
    }
}
