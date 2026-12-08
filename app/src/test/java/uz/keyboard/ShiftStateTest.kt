package uz.keyboard

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftStateTest {

    @Test
    fun singleTapIsOnce() {
        val s = ShiftState()
        s.onShiftTap(1000)
        assertEquals(Shift.ONCE, s.mode)
    }

    @Test
    fun fastDoubleTapIsLock() {
        val s = ShiftState()
        s.onShiftTap(1000)
        s.onShiftTap(1200)
        assertEquals(Shift.LOCK, s.mode)
    }

    @Test
    fun slowSecondTapTurnsOff() {
        val s = ShiftState()
        s.onShiftTap(1000)
        s.onShiftTap(2000)
        assertEquals(Shift.OFF, s.mode)
    }

    @Test
    fun tapOnLockTurnsOff() {
        val s = ShiftState()
        s.onShiftTap(1000)
        s.onShiftTap(1100)
        s.onShiftTap(5000)
        assertEquals(Shift.OFF, s.mode)
    }

    @Test
    fun letterConsumesOnceOnly() {
        val s = ShiftState()
        s.onShiftTap(0)
        assertTrue(s.onLetterTyped())
        assertEquals(Shift.OFF, s.mode)
        assertFalse(s.onLetterTyped())
    }

    @Test
    fun letterKeepsLock() {
        val s = ShiftState()
        s.onShiftTap(0)
        s.onShiftTap(100)
        assertFalse(s.onLetterTyped())
        assertEquals(Shift.LOCK, s.mode)
    }

    @Test
    fun autoCapsTurnsOnAndOff() {
        val s = ShiftState()
        assertTrue(s.applyAutoCaps(true))
        assertEquals(Shift.ONCE, s.mode)
        assertFalse(s.applyAutoCaps(true))
        assertTrue(s.applyAutoCaps(false))
        assertEquals(Shift.OFF, s.mode)
    }

    @Test
    fun autoCapsNeverTouchesLock() {
        val s = ShiftState()
        s.onShiftTap(0)
        s.onShiftTap(100)
        assertFalse(s.applyAutoCaps(false))
        assertFalse(s.applyAutoCaps(true))
        assertEquals(Shift.LOCK, s.mode)
    }
}
