package uz.keyboard

import android.os.Build
import android.view.View
import android.view.WindowInsets

/**
 * targetSdk 35+: edge-to-edge принудительно. Отодвигаем содержимое от status/nav bar и IME.
 * На API < 30 система сама оставляет место под панели.
 */
fun View.applySystemBarsPadding() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
    setOnApplyWindowInsetsListener { v, insets ->
        val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
        v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
        WindowInsets.CONSUMED
    }
}
