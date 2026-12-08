package uz.keyboard

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast

/**
 * Пункты системного меню выделения текста (ACTION_PROCESS_TEXT). Без интерфейса: берём выделенный текст,
 * конвертируем на устройстве и возвращаем в приложение. Если поле только для чтения, результат копируется
 * в буфер обмена. Ничего никуда не отправляется.
 */
abstract class ProcessTextBase : Activity() {

    protected abstract fun convert(text: String): String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val source = intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString()
        if (source.isNullOrEmpty()) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }
        val result = convert(source)
        if (intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false)) {
            val clipboard = getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText("", result))
            Toast.makeText(applicationContext, R.string.process_copied, Toast.LENGTH_SHORT).show()
            setResult(RESULT_CANCELED)
        } else {
            setResult(RESULT_OK, Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, result))
        }
        finish()
    }
}

/** «В новую латиницу»: старая латиница → новая. */
class OldToNewActivity : ProcessTextBase() {
    override fun convert(text: String) = TextConverter.oldToNew(text)
}

/** «Из кириллицы в новую латиницу». */
class CyrillicToNewActivity : ProcessTextBase() {
    override fun convert(text: String) = TextConverter.cyrillicToNew(text)
}

/** «Из новой в старую латиницу». */
class NewToOldActivity : ProcessTextBase() {
    override fun convert(text: String) = TextConverter.newToOld(text)
}
