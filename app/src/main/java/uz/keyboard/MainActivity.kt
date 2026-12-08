package uz.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Outline
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.ViewOutlineProvider
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** Онбординг в одном окне: включить клавиатуру → выбрать её → попробовать ввод. */
class MainActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private val imm by lazy { getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager }

    private lateinit var step1: TextView
    private lateinit var step2: TextView
    private lateinit var button: TextView
    private lateinit var hint: TextView
    private lateinit var field: EditText

    private var waitingEnable = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bg = getColor(R.color.kb_bg)
        val text = getColor(R.color.kb_text)
        val muted = getColor(R.color.kb_hint)
        window.decorView.setBackgroundColor(bg)

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
        }

        col.addView(ImageView(this).apply {
            setImageResource(R.mipmap.ic_launcher)
            layoutParams = LinearLayout.LayoutParams(dp(88), dp(88))
            // Скругляем иконку, чтобы она выглядела как на домашнем экране
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, dp(22).toFloat())
                }
            }
            clipToOutline = true
        })
        col.addView(label(getString(R.string.setup_title), 26f, text, bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(16), 0, dp(4))
        })
        col.addView(label(getString(R.string.setup_subtitle), 15f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(24))
        })

        step1 = label("", 17f, text).apply { setPadding(0, dp(4), 0, dp(4)) }
        step2 = label("", 17f, text).apply { setPadding(0, dp(4), 0, dp(16)) }
        col.addView(step1, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        col.addView(step2, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        button = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(0xFFFFFFFF.toInt())
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                setColor(getColor(R.color.kb_accent))
            }
            setOnClickListener { onMainButton() }
        }
        col.addView(button, LinearLayout.LayoutParams(MATCH_PARENT, dp(60)))

        hint = label("", 14f, muted).apply { setPadding(dp(4), dp(12), dp(4), dp(20)) }
        col.addView(hint, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))

        field = EditText(this).apply {
            hint = getString(R.string.test_hint)
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
            setTextColor(text)
            setHintTextColor(muted)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                cornerRadius = dp(12).toFloat()
                setColor(getColor(R.color.kb_key))
            }
        }
        col.addView(field, LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        col.addView(label(getString(R.string.test_caption), 14f, muted).apply { setPadding(dp(4), dp(8), 0, 0) })

        col.addView(label(getString(R.string.settings_link), 15f, getColor(R.color.kb_accent), bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(24), dp(4), dp(8))
            setOnClickListener { startActivity(Intent(this@MainActivity, SettingsActivity::class.java)) }
        })

        // Ссылка на «Обратную связь» видна, только если владелец задал FEEDBACK_URL в gradle.properties
        if (FeedbackLink.isValid(getString(R.string.feedback_url))) {
            col.addView(label(getString(R.string.feedback_link), 15f, getColor(R.color.kb_accent), bold = true).apply {
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(24), dp(4), dp(8))
                setOnClickListener { startActivity(Intent(this@MainActivity, FeedbackActivity::class.java)) }
            })
        }

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(col)
            applySystemBarsPadding()
        })
    }

    override fun onResume() {
        super.onResume()
        refresh()
        // Вернулись из системных настроек: клавиатура включена, но не выбрана → сразу открываем пикер
        if (waitingEnable && isEnabled()) {
            waitingEnable = false
            if (!isSelected()) {
                handler.postDelayed({
                    if (!isFinishing && !isSelected()) imm.showInputMethodPicker()
                }, 400)
            }
        }
    }

    override fun onPause() {
        handler.removeCallbacksAndMessages(null)
        super.onPause()
    }

    // Фокус возвращается после закрытия пикера
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) refresh()
    }

    // ---------------------------------------------------------------- state

    private fun isEnabled() = imm.enabledInputMethodList.any { it.packageName == packageName }

    private fun isSelected(): Boolean =
        Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
            ?.startsWith("$packageName/") == true

    private fun refresh() {
        val enabled = isEnabled()
        val selected = enabled && isSelected()
        step1.text = getString(R.string.step_fmt, mark(enabled), getString(R.string.step_enable))
        step2.text = getString(R.string.step_fmt, mark(selected), getString(R.string.step_pick))
        when {
            !enabled -> {
                button.text = getString(R.string.btn_enable)
                hint.text = getString(R.string.hint_enable)
            }
            !selected -> {
                button.text = getString(R.string.btn_pick)
                hint.text = getString(R.string.hint_pick)
            }
            else -> {
                button.text = getString(R.string.btn_ready)
                hint.text = getString(R.string.hint_ready)
            }
        }
    }

    private fun onMainButton() {
        when {
            !isEnabled() -> {
                waitingEnable = true
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
            !isSelected() -> imm.showInputMethodPicker()
            else -> {
                field.requestFocus()
                imm.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
            }
        }
    }

    // ---------------------------------------------------------------- utils

    private fun mark(done: Boolean) = if (done) "✅" else "⬜"

    private fun label(t: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
