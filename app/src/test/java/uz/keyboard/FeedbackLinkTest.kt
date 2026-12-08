package uz.keyboard

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackLinkTest {

    @Test
    fun acceptsHttpsLinks() {
        assertTrue(FeedbackLink.isValid("https://forms.gle/abc123"))
        assertTrue(FeedbackLink.isValid("https://t.me/some_bot?start=feedback"))
        assertTrue(FeedbackLink.isValid("https://docs.google.com/forms/d/e/1FAIpQLSd/viewform?usp=pp_url&entry.1=x"))
    }

    @Test
    fun rejectsEmptyAndNull() {
        assertFalse(FeedbackLink.isValid(null))
        assertFalse(FeedbackLink.isValid(""))
        assertFalse(FeedbackLink.isValid("   "))
    }

    @Test
    fun rejectsOtherSchemes() {
        assertFalse(FeedbackLink.isValid("http://example.com"))
        assertFalse(FeedbackLink.isValid("intent://scan/#Intent;scheme=zxing;end"))
        assertFalse(FeedbackLink.isValid("javascript:alert(1)"))
        assertFalse(FeedbackLink.isValid("tg://resolve?domain=bot"))
        assertFalse(FeedbackLink.isValid("file:///sdcard/x"))
    }

    @Test
    fun rejectsBareSchemeWhitespaceAndControlChars() {
        assertFalse(FeedbackLink.isValid("https://"))
        assertFalse(FeedbackLink.isValid("https://exa mple.com"))
        assertFalse(FeedbackLink.isValid("https://example.com/\n"))
        assertFalse(FeedbackLink.isValid("https://example.com/\u0000"))
    }

    @Test
    fun rejectsTooLong() {
        assertFalse(FeedbackLink.isValid("https://example.com/" + "a".repeat(2000)))
    }
}
