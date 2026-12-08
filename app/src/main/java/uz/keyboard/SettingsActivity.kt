package uz.keyboard

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/** Экран настроек. Открывается из системных настроек клавиатуры (шестерёнка) и с главного экрана. */
class SettingsActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fg = getColor(R.color.kb_text)
        val muted = getColor(R.color.kb_hint)
        window.decorView.setBackgroundColor(getColor(R.color.kb_bg))

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
        }
        col.addView(TextView(this).apply {
            text = getString(R.string.settings_title)
            textSize = 24f
            setTextColor(fg)
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, 0, 0, dp(16))
        })

        addSwitch(col, fg, muted, Prefs.KEY_AUTO_CONVERT, true, R.string.set_auto_convert, R.string.set_auto_convert_desc)
        addSwitch(col, fg, muted, Prefs.KEY_HAPTIC, true, R.string.set_haptic, R.string.set_haptic_desc)

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(col)
            applySystemBarsPadding()
        })
    }

    private fun addSwitch(parent: LinearLayout, fg: Int, muted: Int, key: String, def: Boolean, title: Int, desc: Int) {
        parent.addView(Switch(this).apply {
            text = getString(title)
            textSize = 17f
            setTextColor(fg)
            isChecked = Prefs.of(this@SettingsActivity).getBoolean(key, def)
            setPadding(0, dp(12), 0, dp(2))
            setOnCheckedChangeListener { _, checked -> Prefs.set(this@SettingsActivity, key, checked) }
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
        })
        parent.addView(TextView(this).apply {
            text = getString(desc)
            textSize = 14f
            setTextColor(muted)
            setPadding(0, 0, 0, dp(12))
        })
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
