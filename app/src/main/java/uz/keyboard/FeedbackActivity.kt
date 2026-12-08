package uz.keyboard

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Мини-экран «Обратная связь»: только кнопка со ссылкой на внешнюю форму/бота.
 * Приложение ничего не собирает и не отправляет само: ссылка открывается в браузере или Telegram.
 */
class FeedbackActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fg = getColor(R.color.kb_text)
        val muted = getColor(R.color.kb_hint)
        window.decorView.setBackgroundColor(getColor(R.color.kb_bg))

        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
        }
        col.addView(label(getString(R.string.feedback_title), 24f, fg, bold = true))
        col.addView(label(getString(R.string.feedback_body), 16f, fg).apply { setPadding(0, dp(16), 0, dp(8)) })
        col.addView(label(getString(R.string.feedback_privacy), 14f, muted).apply { setPadding(0, 0, 0, dp(24)) })

        col.addView(
            TextView(this).apply {
                gravity = Gravity.CENTER
                textSize = 18f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(0xFFFFFFFF.toInt())
                text = getString(R.string.feedback_button)
                background = GradientDrawable().apply {
                    cornerRadius = dp(28).toFloat()
                    setColor(getColor(R.color.kb_accent))
                }
                setOnClickListener { openForm() }
            },
            LinearLayout.LayoutParams(MATCH_PARENT, dp(60)),
        )

        col.addView(label(getString(R.string.feedback_version, versionName()), 13f, muted).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, 0)
        })

        setContentView(ScrollView(this).apply {
            isFillViewport = true
            addView(col)
            applySystemBarsPadding()
        })
    }

    private fun openForm() {
        val url = getString(R.string.feedback_url)
        if (!FeedbackLink.isValid(url)) {
            Toast.makeText(this, R.string.feedback_unavailable, Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.feedback_unavailable, Toast.LENGTH_SHORT).show()
        }
    }

    private fun versionName(): String = try {
        packageManager.getPackageInfo(packageName, 0).versionName ?: ""
    } catch (_: Exception) {
        ""
    }

    private fun label(t: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        text = t
        textSize = size
        setTextColor(color)
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()
}
