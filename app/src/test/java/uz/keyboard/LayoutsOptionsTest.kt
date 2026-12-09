package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutsOptionsTest {

    @Test
    fun numberRowIsAddedAboveLetterLayouts() {
        for (id in Layouts.ORDER) {
            val plain = Layouts.rows(id)
            val withDigits = Layouts.rows(id, numberRow = true)
            assertEquals(plain.size + 1, withDigits.size)
            assertEquals("1234567890".map { it.toString() }, withDigits.first().map { it.label })
            assertTrue(withDigits.first().all { it.type == KeyType.CHAR && it.hint == null })
        }
    }

    @Test
    fun numberRowRemovesDigitHintsButKeepsOtherKeys() {
        val withDigits = Layouts.rows(LayoutId.UZ, numberRow = true)
        val letters = withDigits.drop(1).flatten().filter { it.type == KeyType.CHAR }
        assertTrue(letters.none { it.hint != null && it.hint!!.first().isDigit() })
        assertEquals(
            Layouts.rows(LayoutId.UZ).flatten().map { it.label },
            withDigits.drop(1).flatten().map { it.label },
        )
    }

    @Test
    fun numberRowOffOrSymbolLayoutsAreUnchanged() {
        for (id in LayoutId.values()) assertEquals(Layouts.rows(id), Layouts.rows(id, numberRow = false))
        for (id in listOf(LayoutId.SYM1, LayoutId.SYM2)) assertEquals(Layouts.rows(id), Layouts.rows(id, numberRow = true))
    }

    @Test
    fun digitsInNumberRowAreNotDuplicatedInsideLetterRows() {
        val withDigits = Layouts.rows(LayoutId.EN, numberRow = true)
        val labels = withDigits.flatten().filter { it.type == KeyType.CHAR }.map { it.label }
        assertEquals(labels.size, labels.toSet().size)
    }

    @Test
    fun languageOrderFollowsSettings() {
        assertEquals(listOf(LayoutId.UZ, LayoutId.EN, LayoutId.RU), Layouts.order(en = true, ru = true))
        assertEquals(listOf(LayoutId.UZ, LayoutId.RU), Layouts.order(en = false, ru = true))
        assertEquals(listOf(LayoutId.UZ, LayoutId.EN), Layouts.order(en = true, ru = false))
        assertEquals(listOf(LayoutId.UZ), Layouts.order(en = false, ru = false))
    }

    @Test
    fun nextAndPrevCycleInsideEnabledLanguages() {
        val order = Layouts.order(en = false, ru = true)
        assertEquals(LayoutId.RU, Layouts.next(LayoutId.UZ, order))
        assertEquals(LayoutId.UZ, Layouts.next(LayoutId.RU, order))
        assertEquals(LayoutId.RU, Layouts.prev(LayoutId.UZ, order))
        val only = Layouts.order(en = false, ru = false)
        assertEquals(LayoutId.UZ, Layouts.next(LayoutId.UZ, only))
        assertEquals(LayoutId.UZ, Layouts.prev(LayoutId.UZ, only))
    }

    @Test
    fun disabledCurrentLanguageFallsBackToFirst() {
        val order = Layouts.order(en = false, ru = false)
        assertEquals(LayoutId.UZ, Layouts.next(LayoutId.EN, order))
        assertEquals(LayoutId.UZ, Layouts.prev(LayoutId.RU, order))
    }

    @Test
    fun nullHintStaysNull() {
        assertNull(Layouts.rows(LayoutId.EN, numberRow = true).first().first().hint)
    }
}
