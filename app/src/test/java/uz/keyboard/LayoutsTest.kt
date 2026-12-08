package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LayoutsTest {

    private fun charLabels(id: LayoutId) =
        Layouts.rows(id).flatten().filter { it.type == KeyType.CHAR }.map { it.label }

    @Test
    fun apostropheIsModifierLetterApostrophe() {
        assertEquals("ʼ", Layouts.APOSTROPHE)
    }

    @Test
    fun uzNewLettersAreFixed() {
        assertEquals(listOf("ö", "ğ", "ş", "ç"), Layouts.UZ_NEW_LETTERS)
    }

    @Test
    fun uzHasNewLettersAndApostropheInFirstRow() {
        val firstRow = Layouts.rows(LayoutId.UZ).first().map { it.label }
        assertEquals(listOf("ö", "ğ", "ş", "ç", Layouts.APOSTROPHE), firstRow)
    }

    @Test
    fun uzHasAllLatinLettersAndNoOldDigraphKeys() {
        val labels = charLabels(LayoutId.UZ)
        for (c in 'a'..'z') assertTrue("UZ без '$c'", c.toString() in labels)
        // «ng», «oʻ», «gʻ», «sh», «ch» отдельными клавишами быть не должны
        assertTrue(labels.none { it.length > 1 })
        assertFalse("ʻ" in labels)
    }

    @Test
    fun enHasExactlyLatinAlphabet() {
        val labels = charLabels(LayoutId.EN)
        for (c in 'a'..'z') assertTrue("EN без '$c'", c.toString() in labels)
        assertTrue(labels.none { it.first() !in 'a'..'z' && it != "," && it != "." })
    }

    @Test
    fun ruHasAll33Letters() {
        val expected = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя".map { it.toString() }.toSet()
        assertEquals(expected, charLabels(LayoutId.RU).filter { it != "," && it != "." }.toSet())
    }

    @Test
    fun symbolsLayoutHasUnderscore() {
        assertTrue("_" in charLabels(LayoutId.SYM1))
    }

    @Test
    fun noEmptyLabelsExceptSpacers() {
        for (id in LayoutId.values()) {
            for (key in Layouts.rows(id).flatten()) {
                if (key.type == KeyType.SPACER) continue
                assertTrue("пустая клавиша в $id", key.label.isNotBlank() || key.type == KeyType.SPACE)
                key.hint?.let { assertTrue("пустая подсказка в $id", it.isNotEmpty()) }
            }
        }
    }

    @Test
    fun noDuplicateCharKeysInsideLayout() {
        for (id in LayoutId.values()) {
            val labels = charLabels(id)
            val dups = labels.groupBy { it }.filter { it.value.size > 1 }.keys
            assertTrue("дубли в $id: $dups", dups.isEmpty())
        }
    }

    @Test
    fun keyWeightsArePositive() {
        for (id in LayoutId.values()) {
            for (key in Layouts.rows(id).flatten()) assertTrue("вес <= 0 в $id", key.weight > 0f)
        }
    }

    @Test
    fun letterLayoutsHaveShiftDelSpaceEnterLangEmoji() {
        for (id in Layouts.ORDER) {
            val types = Layouts.rows(id).flatten().map { it.type }.toSet()
            for (t in listOf(KeyType.SHIFT, KeyType.DEL, KeyType.SPACE, KeyType.ENTER, KeyType.LANG, KeyType.EMOJI, KeyType.SYMBOLS)) {
                assertTrue("$id без $t", t in types)
            }
        }
    }

    @Test
    fun symbolLayoutsHaveAbcDelSpaceEnter() {
        for (id in listOf(LayoutId.SYM1, LayoutId.SYM2)) {
            val types = Layouts.rows(id).flatten().map { it.type }.toSet()
            for (t in listOf(KeyType.ABC, KeyType.DEL, KeyType.SPACE, KeyType.ENTER, KeyType.SYM_PAGE)) {
                assertTrue("$id без $t", t in types)
            }
        }
    }

    @Test
    fun shortTitleOnlyLanguageCode() {
        assertEquals("UZ", Layouts.shortTitle(LayoutId.UZ))
        assertEquals("EN", Layouts.shortTitle(LayoutId.EN))
        assertEquals("RU", Layouts.shortTitle(LayoutId.RU))
        assertEquals("", Layouts.shortTitle(LayoutId.SYM1))
    }

    @Test
    fun languageCycleWrapsBothWays() {
        assertEquals(LayoutId.EN, Layouts.next(LayoutId.UZ))
        assertEquals(LayoutId.UZ, Layouts.next(LayoutId.RU))
        assertEquals(LayoutId.RU, Layouts.prev(LayoutId.UZ))
        for (id in Layouts.ORDER) assertEquals(id, Layouts.prev(Layouts.next(id)))
    }

    @Test
    fun everyLayoutResolves() {
        for (id in LayoutId.values()) assertNotNull(Layouts.rows(id))
    }
}
