package uz.keyboard

/** Проверка ссылки обратной связи (Google-форма, Telegram-бот и т. п.). Чистый Kotlin, тестируется на JVM. */
object FeedbackLink {

    private const val MAX_LENGTH = 2000

    /** Принимаем только https без пробелов и управляющих символов, чтобы кнопка не открывала произвольные схемы. */
    fun isValid(url: String?): Boolean {
        if (url.isNullOrBlank() || url.length > MAX_LENGTH) return false
        if (!url.startsWith("https://")) return false
        if (url.length == "https://".length) return false
        return url.none { it.isWhitespace() || it.isISOControl() }
    }
}
