package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmojiTest {

    @Test
    fun categoriesNotEmpty() {
        assertTrue(Emoji.CATEGORIES.isNotEmpty())
        for (c in Emoji.CATEGORIES) {
            assertTrue("пустая иконка категории", c.icon.isNotBlank())
            assertTrue("пустая категория ${c.icon}", c.items.isNotEmpty())
        }
    }

    @Test
    fun noBlankItems() {
        for (c in Emoji.CATEGORIES) {
            assertTrue("пустой эмодзи в ${c.icon}", c.items.none { it.isBlank() })
        }
    }

    @Test
    fun noDuplicatesInsideCategory() {
        for (c in Emoji.CATEGORIES) {
            val dups = c.items.groupBy { it }.filter { it.value.size > 1 }.keys
            assertTrue("дубли в ${c.icon}: $dups", dups.isEmpty())
        }
    }

    @Test
    fun noDuplicatesAcrossCategories() {
        val dups = Emoji.CATEGORIES.flatMap { it.items }.groupBy { it }.filter { it.value.size > 1 }.keys
        assertTrue("дубли между категориями: $dups", dups.isEmpty())
    }

    @Test
    fun categoryIconsAreUnique() {
        val icons = Emoji.CATEGORIES.map { it.icon } + Emoji.RECENT_ICON
        assertEquals(icons.size, icons.toSet().size)
    }

    @Test
    fun recentLimitIsSane() {
        assertTrue(Emoji.RECENT_MAX in 8..64)
    }
}
