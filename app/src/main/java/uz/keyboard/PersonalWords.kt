package uz.keyboard

/**
 * Личный словарь: слова, которые пользователь набирает, а во встроенном словаре их нет (имена, жаргон).
 * Чистый Kotlin, тестируется на JVM. Хранится только локально (SharedPreferences), включается пользователем.
 *
 * Слово попадает в подсказки лишь после [MIN_SEEN] вводов: так случайные опечатки не закрепляются.
 * Всего хранится не больше [max] слов; при переполнении уходит самое редкое (из равных самое старое).
 */
class PersonalWords(private val max: Int = MAX_WORDS) {

    // LinkedHashMap держит порядок добавления: из равных по частоте уходит самое старое
    private val counts = LinkedHashMap<String, Int>()

    val size: Int get() = counts.size

    /** Учитывает набранное слово. @return true, если слово принято к учёту. */
    fun learn(word: String): Boolean {
        val w = word.lowercase()
        if (w.length < MIN_LENGTH || w.length > MAX_LENGTH) return false
        if (!w.all { WordAtCursor.isWordChar(it) }) return false
        if (w.all { it == 'ʼ' }) return false
        counts[w] = (counts[w] ?: 0) + 1
        evict()
        return true
    }

    private fun evict() {
        while (counts.size > max) {
            val victim = counts.entries.minByOrNull { it.value }?.key ?: return
            counts.remove(victim)
        }
    }

    /** Слова, которые уже можно предлагать (встречались минимум [MIN_SEEN] раза), с частотами для [Suggester.suggest]. */
    fun suggestable(): Map<String, Int> = counts.filterValues { it >= MIN_SEEN }

    fun clear() = counts.clear()

    /** Сериализация без сторонних библиотек: строки «слово<TAB>число». */
    fun encode(): String = counts.entries.joinToString("\n") { "${it.key}\t${it.value}" }

    companion object {
        const val MAX_WORDS = 500
        const val MIN_LENGTH = 3
        const val MAX_LENGTH = 30
        const val MIN_SEEN = 2

        fun decode(s: String?, max: Int = MAX_WORDS): PersonalWords {
            val p = PersonalWords(max)
            if (s.isNullOrEmpty()) return p
            for (line in s.split('\n')) {
                val tab = line.indexOf('\t')
                if (tab <= 0) continue
                val n = line.substring(tab + 1).toIntOrNull() ?: continue
                val w = line.substring(0, tab)
                if (n <= 0 || w.length < MIN_LENGTH || w.length > MAX_LENGTH) continue
                if (!w.all { WordAtCursor.isWordChar(it) }) continue
                p.counts[w] = n
            }
            p.evict()
            return p
        }
    }
}
