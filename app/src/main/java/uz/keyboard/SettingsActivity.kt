package uz.keyboard

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import android.widget.Switch
import android.widget.TextView

/** Экран настроек. Открывается из системных настроек клавиатуры (шестерёнка) и с главного экрана. */
class SettingsActivity : Activity() {

    private var fg = 0
    private var muted = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fg = getColor(R.color.kb_text)
        muted = getColor(R.color.kb_hint)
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

        addChoice(
            col, Prefs.KEY_THEME, Prefs.THEME_AUTO, R.string.set_theme,
            listOf(Prefs.THEME_AUTO to R.string.theme_auto, Prefs.THEME_LIGHT to R.string.theme_light, Prefs.THEME_DARK to R.string.theme_dark),
        )
        addChoice(
            col, Prefs.KEY_HEIGHT, Prefs.HEIGHT_NORMAL, R.string.set_height,
            listOf(Prefs.HEIGHT_SMALL to R.string.height_small, Prefs.HEIGHT_NORMAL to R.string.height_normal, Prefs.HEIGHT_LARGE to R.string.height_large),
        )
        addSwitch(col, Prefs.KEY_AUTO_CONVERT, true, R.string.set_auto_convert, R.string.set_auto_convert_desc)
        addSwitch(col, Prefs.KEY_SUGGESTIONS, true, R.string.set_suggestions, R.string.set_suggestions_desc)
        // при выключении личный словарь стирается
        addSwitch(col, Prefs.KEY_PERSONAL_WORDS, false, R.string.set_personal, R.string.set_personal_desc) { enabled ->
            if (!enabled) Prefs.clearPersonalWords(this)
        }
        col.addView(TextView(this).apply {
            text = getString(R.string.personal_clear)
            textSize = 15f
            setTextColor(getColor(R.color.kb_accent))
            setPadding(0, 0, 0, dp(12))
            setOnClickListener {
                Prefs.clearPersonalWords(this@SettingsActivity)
                Toast.makeText(this@SettingsActivity, R.string.personal_cleared, Toast.LENGTH_SHORT).show()
            }
        })
        addSwitch(col, Prefs.KEY_NUMBER_ROW, false, R.string.set_number_row, R.string.set_number_row_desc)
        addSwitch(col, Prefs.KEY_LANG_EN, true, R.string.set_lang_en, R.string.set_lang_desc)
        addSwitch(col, Prefs.KEY_LANG_RU, true, R.string.set_lang_ru, R.string.set_lang_desc)
        addSwitch(col, Prefs.KEY_HAPTIC, true, R.string.set_haptic, R.string.set_haptic_desc)
        addSwitch(col, Prefs.KEY_SOUND, false, R.string.set_sound, R.string.set_sound_desc)
        // при выключении сохранённая история стирается
        addSwitch(col, Prefs.KEY_CLIPBOARD, false, R.string.set_clipboard, R.string.set_clipboard_desc) { enabled ->
            if (!enabled) Prefs.clearClipHistory(this)
        }

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(col)
            applySystemBarsPadding()
        })
    }

    private fun addSwitch(
        parent: LinearLayout,
        key: String,
        def: Boolean,
        title: Int,
        desc: Int,
        onChange: ((Boolean) -> Unit)? = null,
    ) {
        parent.addView(Switch(this).apply {
            text = getString(title)
            textSize = 17f
            setTextColor(fg)
            isChecked = Prefs.of(this@SettingsActivity).getBoolean(key, def)
            setPadding(0, dp(12), 0, dp(2))
            setOnCheckedChangeListener { _, checked ->
                Prefs.set(this@SettingsActivity, key, checked)
                onChange?.invoke(checked)
            }
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
        })
        parent.addView(TextView(this).apply {
            text = getString(desc)
            textSize = 14f
            setTextColor(muted)
            setPadding(0, 0, 0, dp(12))
        })
    }

    /** Строка «название: значение», по нажатию диалог выбора одного варианта. */
    private fun addChoice(parent: LinearLayout, key: String, def: String, title: Int, options: List<Pair<String, Int>>) {
        val valueView = TextView(this).apply {
            textSize = 14f
            setTextColor(getColor(R.color.kb_accent))
            setPadding(0, 0, 0, dp(12))
        }
        fun refreshValue() {
            val current = Prefs.of(this).getString(key, def) ?: def
            val res = options.firstOrNull { it.first == current }?.second ?: options.first().second
            valueView.text = getString(res)
        }
        refreshValue()
        val row = TextView(this).apply {
            text = getString(title)
            textSize = 17f
            setTextColor(fg)
            setPadding(0, dp(12), 0, dp(2))
            setOnClickListener {
                val labels = options.map { getString(it.second) }.toTypedArray()
                val current = Prefs.of(this@SettingsActivity).getString(key, def) ?: def
                val checked = options.indexOfFirst { it.first == current }.coerceAtLeast(0)
                AlertDialog.Builder(this@SettingsActivity)
                    .setTitle(title)
                    .setSingleChoiceItems(labels, checked) { dialog, which ->
                        Prefs.setString(this@SettingsActivity, key, options[which].first)
                        refreshValue()
                        dialog.dismiss()
                    }
                    .show()
            }
        }
        parent.addView(row, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        parent.addView(valueView)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
