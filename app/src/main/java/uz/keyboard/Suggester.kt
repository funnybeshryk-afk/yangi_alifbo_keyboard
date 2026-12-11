package uz.keyboard

/**
 * Подсказки слов. Чистый Kotlin, без Android, тестируется на JVM.
 *
 * Словарь: слова в новой латинице (нижний регистр) с частотами. Сначала идут дополнения слова по префиксу
 * (чем чаще слово, тем выше), потом исправления опечаток на расстоянии 1 по Дамерау–Левенштейну
 * (замена, вставка, удаление, перестановка соседних букв). Регистр набранного сохраняется в ответе.
 */
class Suggester(words: List<String>, counts: List<Int>) {

    private val sorted: Array<String>
    private val freq: IntArray

    init {
        require(words.size == counts.size) { "words and counts differ in size" }
        val order = words.indices.sortedBy { words[it] }
        sorted = Array(order.size) { words[order[it]] }
        freq = IntArray(order.size) { counts[order[it]] }
    }

    val size: Int get() = sorted.size

    /** true, если слово (в нижнем регистре) есть во встроенном словаре. */
    fun contains(word: String): Boolean {
        val key = word.lowercase()
        val i = lowerBound(key)
        return i < sorted.size && sorted[i] == key
    }

    /** До [limit] подсказок для набираемого слова [typed]; пустой список для пустого ввода. */
    fun suggest(typed: String, limit: Int = 3, extra: Map<String, Int> = emptyMap()): List<String> {
        if (typed.isEmpty() || limit <= 0) return emptyList()
        val key = typed.lowercase()
        val result = LinkedHashMap<String, Int>()

        // 1. дополнения по префиксу
        val completions = ArrayList<Pair<String, Int>>()
        var i = lowerBound(key)
        while (i < sorted.size && sorted[i].startsWith(key)) {
            completions.add(sorted[i] to freq[i]); i++
        }
        for ((w, n) in extra) if (w.startsWith(key)) completions.add(w to n + USER_BOOST)
        completions.sortByDescending { it.second }
        for ((w, n) in completions) {
            if (result.size >= limit) break
            result.putIfAbsent(w, n)
        }

        // 2. исправления опечаток, только если слово длиннее 2 букв и места ещё есть
        if (result.size < limit && key.length > 2) {
            val fixes = ArrayList<Pair<String, Int>>()
            for (j in sorted.indices) {
                val w = sorted[j]
                if (w == key || kotlin.math.abs(w.length - key.length) > 1) continue
                if (withinOne(key, w)) fixes.add(w to freq[j])
            }
            for ((w, n) in extra) if (w != key && kotlin.math.abs(w.length - key.length) <= 1 && withinOne(key, w)) fixes.add(w to n + USER_BOOST)
            fixes.sortByDescending { it.second }
            for ((w, n) in fixes) {
                if (result.size >= limit) break
                result.putIfAbsent(w, n)
            }
        }
        return result.keys.map { applyCase(typed, it) }
    }

    private fun lowerBound(key: String): Int {
        var lo = 0
        var hi = sorted.size
        while (lo < hi) {
            val mid = (lo + hi) ushr 1
            if (sorted[mid] < key) lo = mid + 1 else hi = mid
        }
        return lo
    }

    companion object {
        /** Словарь из строк «слово<TAB>частота»; битые строки пропускаются. */
        fun fromTsv(lines: Sequence<String>): Suggester {
            val words = ArrayList<String>()
            val counts = ArrayList<Int>()
            for (line in lines) {
                val tab = line.indexOf('\t')
                if (tab <= 0) continue
                val n = line.substring(tab + 1).trim().toIntOrNull() ?: continue
                words.add(line.substring(0, tab))
                counts.add(n)
            }
            return Suggester(words, counts)
        }

        /** Слово из личного словаря поднимается выше словарных с похожей частотой. */
        const val USER_BOOST = 1000

        /** true, если [a] и [b] различаются не более чем одной правкой (включая перестановку соседних букв). */
        fun withinOne(a: String, b: String): Boolean {
            if (a == b) return true
            val la = a.length
            val lb = b.length
            if (kotlin.math.abs(la - lb) > 1) return false
            var p = 0
            while (p < la && p < lb && a[p] == b[p]) p++
            if (la == lb) {
                // замена или перестановка соседних
                if (a.regionMatches(p + 1, b, p + 1, la - p - 1)) return true
                return p + 1 < la && a[p] == b[p + 1] && a[p + 1] == b[p] && a.regionMatches(p + 2, b, p + 2, la - p - 2)
            }
            val (longer, shorter) = if (la > lb) a to b else b to a
            return longer.regionMatches(p + 1, shorter, p, shorter.length - p)
        }

        /** Регистр набранного слова переносим на подсказку: Abc -> Abcd, ABC -> ABCD. */
        fun applyCase(typed: String, word: String): String = when {
            typed.length > 1 && typed.all { !it.isLetter() || it.isUpperCase() } -> word.uppercase()
            typed.first().isUpperCase() -> word.replaceFirstChar { it.uppercaseChar() }
            else -> word
        }
    }
}
