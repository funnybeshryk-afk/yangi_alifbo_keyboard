package uz.keyboard

enum class Shift { OFF, ONCE, LOCK }

/** Состояние Shift без зависимостей от Android, чтобы тестировать на JVM. */
class ShiftState {

    var mode: Shift = Shift.OFF
        private set

    private var lastTapMs = 0L

    /** Нажатие на ⇧: OFF→ONCE, быстрый второй тап→LOCK, из LOCK→OFF. */
    fun onShiftTap(nowMs: Long) {
        mode = when {
            mode == Shift.LOCK -> Shift.OFF
            mode == Shift.ONCE && nowMs - lastTapMs < DOUBLE_TAP_MS -> Shift.LOCK
            mode == Shift.OFF -> Shift.ONCE
            else -> Shift.OFF
        }
        lastTapMs = nowMs
    }

    /** Введена буква. @return true, если состояние изменилось (нужна перерисовка). */
    fun onLetterTyped(): Boolean {
        if (mode != Shift.ONCE) return false
        mode = Shift.OFF
        return true
    }

    /** Автокапитализация от поля ввода. LOCK не трогаем. @return true, если состояние изменилось. */
    fun applyAutoCaps(wanted: Boolean): Boolean {
        if (mode == Shift.LOCK) return false
        val target = if (wanted) Shift.ONCE else Shift.OFF
        if (target == mode) return false
        mode = target
        return true
    }

    companion object {
        const val DOUBLE_TAP_MS = 350L
    }
}
