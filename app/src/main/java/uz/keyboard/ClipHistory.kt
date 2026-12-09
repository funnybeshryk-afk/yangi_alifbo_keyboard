package uz.keyboard

import android.text.InputType

/**
 * История буфера обмена: последние [max] текстов, самые новые первыми. Чистый Kotlin, тестируется на JVM.
 * Хранится только локально (SharedPreferences), включается пользователем в настройках.
 */
class ClipHistory(private val max: Int = MAX_ITEMS, private val maxLen: Int = MAX_LENGTH) {

    private val list = ArrayList<String>()

    val items: List<String> get() = list

    /** @return true, если элемент добавлен. Пустые и слишком длинные (документы, дампы) тексты не храним. */
    fun add(text: CharSequence?): Boolean {
        val t = text?.toString() ?: return false
        if (t.isBlank() || t.length > maxLen) return false
        list.remove(t)
        list.add(0, t)
        while (list.size > max) list.removeAt(list.lastIndex)
        return true
    }

    fun remove(text: String) {
        list.remove(text)
    }

    fun clear() {
        list.clear()
    }

    /** Сериализация без сторонних библиотек: элементы через SEP, внутри экранирование. */
    fun encode(): String = list.joinToString(SEP.toString()) { escape(it) }

    companion object {
        const val MAX_ITEMS = 10
        const val MAX_LENGTH = 2000
        private const val SEP = '\u001E'
        private const val ESC = '\\'

        /** Ключ-пометка «конфиденциально», которую ставят менеджеры паролей и банковские приложения. */
        const val EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE"

        fun decode(s: String?, max: Int = MAX_ITEMS, maxLen: Int = MAX_LENGTH): ClipHistory {
            val h = ClipHistory(max, maxLen)
            if (s.isNullOrEmpty()) return h
            // в encode первый элемент самый новый: добавляем с конца, чтобы порядок сохранился
            for (raw in s.split(SEP).asReversed()) h.add(unescape(raw))
            return h
        }

        /** Решение, сохранять ли скопированный текст: пароли и помеченные конфиденциальными не сохраняем. */
        fun shouldStore(sensitiveFlag: Boolean, passwordField: Boolean, text: CharSequence?): Boolean =
            !sensitiveFlag && !passwordField && !text.isNullOrBlank()

        /** Поле ввода пароля (текстовый, веб, видимый, числовой PIN). */
        fun isPasswordInputType(inputType: Int): Boolean {
            val cls = inputType and InputType.TYPE_MASK_CLASS
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            return when (cls) {
                InputType.TYPE_CLASS_TEXT ->
                    variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                        variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                        variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
                InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                else -> false
            }
        }

        private fun escape(s: String): String {
            val sb = StringBuilder(s.length + 4)
            for (c in s) {
                when (c) {
                    ESC -> sb.append(ESC).append(ESC)
                    SEP -> sb.append(ESC).append('s')
                    else -> sb.append(c)
                }
            }
            return sb.toString()
        }

        private fun unescape(s: String): String {
            val sb = StringBuilder(s.length)
            var i = 0
            while (i < s.length) {
                val c = s[i]
                if (c == ESC && i + 1 < s.length) {
                    sb.append(if (s[i + 1] == 's') SEP else s[i + 1])
                    i += 2
                } else {
                    sb.append(c)
                    i++
                }
            }
            return sb.toString()
        }
    }
}
