package uz.keyboard

import android.text.InputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipHistoryTest {

    @Test
    fun newestFirstAndLimitedToTen() {
        val h = ClipHistory()
        for (i in 1..15) h.add("item $i")
        assertEquals(10, h.items.size)
        assertEquals("item 15", h.items.first())
        assertEquals("item 6", h.items.last())
    }

    @Test
    fun duplicateMovesToTopWithoutGrowing() {
        val h = ClipHistory()
        h.add("a"); h.add("b"); h.add("c")
        h.add("a")
        assertEquals(listOf("a", "c", "b"), h.items)
    }

    @Test
    fun blankNullAndTooLongAreNotStored() {
        val h = ClipHistory(max = 10, maxLen = 5)
        assertFalse(h.add(null))
        assertFalse(h.add(""))
        assertFalse(h.add("   \n"))
        assertFalse(h.add("123456"))
        assertTrue(h.add("12345"))
        assertEquals(listOf("12345"), h.items)
    }

    @Test
    fun clearAndRemove() {
        val h = ClipHistory()
        h.add("a"); h.add("b")
        h.remove("a")
        assertEquals(listOf("b"), h.items)
        h.clear()
        assertTrue(h.items.isEmpty())
    }

    @Test
    fun encodeDecodeRoundTripKeepsOrderAndSpecialChars() {
        val h = ClipHistory()
        val tricky = listOf("plain", "with\nnewline", "back\\slash", "sep\u001Einside", "Özbek ğoya şahar çiroyli ʼ", "😊 emoji", "\\s literal")
        for (t in tricky.asReversed()) h.add(t)
        val restored = ClipHistory.decode(h.encode())
        assertEquals(h.items, restored.items)
        assertEquals(tricky, restored.items)
    }

    @Test
    fun decodeHandlesEmptyAndNull() {
        assertTrue(ClipHistory.decode(null).items.isEmpty())
        assertTrue(ClipHistory.decode("").items.isEmpty())
        assertTrue(ClipHistory().encode().isEmpty())
    }

    @Test
    fun decodeRespectsLimits() {
        val h = ClipHistory(max = 20)
        for (i in 1..20) h.add("x$i")
        val restored = ClipHistory.decode(h.encode(), max = 10)
        assertEquals(10, restored.items.size)
        assertEquals("x20", restored.items.first())
    }

    @Test
    fun sensitiveAndPasswordClipsAreNotStored() {
        assertTrue(ClipHistory.shouldStore(sensitiveFlag = false, passwordField = false, text = "hello"))
        assertFalse(ClipHistory.shouldStore(sensitiveFlag = true, passwordField = false, text = "hello"))
        assertFalse(ClipHistory.shouldStore(sensitiveFlag = false, passwordField = true, text = "hello"))
        assertFalse(ClipHistory.shouldStore(sensitiveFlag = false, passwordField = false, text = " "))
        assertFalse(ClipHistory.shouldStore(sensitiveFlag = false, passwordField = false, text = null))
    }

    @Test
    fun detectsPasswordFields() {
        val text = InputType.TYPE_CLASS_TEXT
        assertTrue(ClipHistory.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_PASSWORD))
        assertTrue(ClipHistory.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
        assertTrue(ClipHistory.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
        assertTrue(ClipHistory.isPasswordInputType(InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD))
        assertFalse(ClipHistory.isPasswordInputType(text))
        assertFalse(ClipHistory.isPasswordInputType(text or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
        assertFalse(ClipHistory.isPasswordInputType(InputType.TYPE_CLASS_NUMBER))
        assertFalse(ClipHistory.isPasswordInputType(InputType.TYPE_CLASS_PHONE))
        assertFalse(ClipHistory.isPasswordInputType(0))
    }
}
