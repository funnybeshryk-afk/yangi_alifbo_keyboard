package uz.keyboard

import android.text.InputType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordAtCursorTest {

    @Test fun lastWordOfSentence() = assertEquals("kito", WordAtCursor.current("Men kito"))

    @Test fun emptyAfterSpace() = assertEquals("", WordAtCursor.current("Men "))

    @Test fun emptyAfterPunctuationAndDigits() {
        assertEquals("", WordAtCursor.current("Salom,"))
        assertEquals("", WordAtCursor.current("12"))
    }

    @Test fun newLettersAreWordChars() = assertEquals("ğalab", WordAtCursor.current("bu ğalab"))

    @Test fun apostropheInsideWordIsKept() = assertEquals("maʼn", WordAtCursor.current("so maʼn"))

    @Test fun leadingApostropheIsDropped() = assertEquals("no", WordAtCursor.current("ʼno"))

    @Test fun emptyText() = assertEquals("", WordAtCursor.current(""))

    @Test fun plainTextAllowed() = assertTrue(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT))

    @Test fun passwordBlocked() {
        assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD))
        assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD))
        assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD))
    }

    @Test fun emailAndUrlBlocked() {
        assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS))
        assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI))
    }

    @Test fun noSuggestionsFlagBlocked() =
        assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS))

    @Test fun numbersBlocked() = assertFalse(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_NUMBER))

    @Test fun multilineAndShortMessageAllowed() {
        assertTrue(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE))
        assertTrue(WordAtCursor.suggestionsAllowed(InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE))
    }
}
