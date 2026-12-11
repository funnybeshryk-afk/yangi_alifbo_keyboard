package uz.keyboard

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.view.SoundEffectConstants
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.text.TextUtils
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowInsets
import android.graphics.Paint
import android.widget.ScrollView
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class UzKeyboardService : InputMethodService() {

    // Что сейчас на экране; язык букв (letters) хранится отдельно, чтобы ABC возвращал на него
    private enum class Mode { LETTERS, SYM1, SYM2, EMOJI }

    private var letters = LayoutId.UZ
    private var mode = Mode.LETTERS
    private val shiftState = ShiftState()
    private val shift get() = shiftState.mode

    private lateinit var root: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private var navInset = 0
    private var emojiTab = 1 // 0 = недавние, 1.. = Emoji.CATEGORIES[tab - 1]
    private val glyphPaint = Paint()
    private val emojiCache = HashMap<Int, List<String>>()
    private val prefs by lazy { Prefs.of(this) }

    /** Отклик на нажатие: вибрация и звук по настройкам. */
    private fun haptic(v: View, constant: Int) {
        if (Prefs.haptic(this)) v.performHapticFeedback(constant)
        if (Prefs.sound(this)) v.playSoundEffect(SoundEffectConstants.CLICK)
    }

    // Тема клавиатуры: auto = как в системе, иначе принудительно светлая/тёмная через конфигурацию ресурсов
    private var colorCtx: Context = this

    private fun refreshTheme() {
        val theme = Prefs.theme(this)
        colorCtx = if (theme == Prefs.THEME_AUTO) {
            this
        } else {
            val cfg = Configuration(resources.configuration)
            val night = if (theme == Prefs.THEME_DARK) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
            cfg.uiMode = (cfg.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
            createConfigurationContext(cfg)
        }
    }

    private fun color(id: Int): Int = colorCtx.getColor(id)

    private fun rowHeight(): Int = dp(Prefs.rowHeightDp(this))

    private fun langOrder(): List<LayoutId> = Layouts.order(Prefs.langEn(this), Prefs.langRu(this))

    // ---------------------------------------------------------------- lifecycle

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener { onClipChanged() }

    override fun onCreate() {
        super.onCreate()
        getSystemService(ClipboardManager::class.java)?.addPrimaryClipChangedListener(clipListener)
    }

    override fun onDestroy() {
        getSystemService(ClipboardManager::class.java)?.removePrimaryClipChangedListener(clipListener)
        super.onDestroy()
    }

    /** Запоминаем скопированный текст, только если пользователь включил историю; пароли и конфиденциальное не сохраняем. */
    private fun onClipChanged() {
        if (!Prefs.clipboardHistory(this)) return
        val cm = getSystemService(ClipboardManager::class.java) ?: return
        val clip = cm.primaryClip ?: return
        if (clip.itemCount == 0) return
        val sensitive = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            clip.description?.extras?.getBoolean(ClipHistory.EXTRA_IS_SENSITIVE, false) == true
        val password = ClipHistory.isPasswordInputType(currentInputEditorInfo?.inputType ?: 0)
        val text = clip.getItemAt(0).text
        if (!ClipHistory.shouldStore(sensitive, password, text)) return
        val history = Prefs.loadClipHistory(this)
        if (history.add(text)) Prefs.saveClipHistory(this, history)
    }

    override fun onCreateInputView(): View {
        refreshTheme()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(color(R.color.kb_bg))
            setOnApplyWindowInsetsListener { _, insets ->
                navInset = navBarInset(insets)
                applyRootPadding()
                insets
            }
        }
        navInset = navBarInset(null)
        applyRootPadding()
        render()
        return root
    }

    // Снизу оставляем место под навбар / системную иконку переключателя IME (Honor, часть Xiaomi).
    private fun applyRootPadding() {
        root.setPadding(dp(3), dp(4), dp(3), maxOf(dp(16), navInset))
    }

    // Для API < 30 нет публичного API, который даёт высоту навбара внутри окна IME; на Honor/Xiaomi это нужно.
    @Suppress("DiscouragedApi", "InternalInsetResource")
    private fun navBarInset(insets: WindowInsets?): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && insets != null) {
            // systemBars и tappableElement: на Honor панель с кнопками IME выше обычного навбара
            maxOf(
                insets.getInsets(WindowInsets.Type.systemBars()).bottom,
                insets.getInsets(WindowInsets.Type.tappableElement()).bottom,
            )
        } else {
            // API < 30 (или инсетов ещё нет): высота навбара из ресурсов
            val id = resources.getIdentifier("navigation_bar_height", "dimen", "android")
            if (id > 0) resources.getDimensionPixelSize(id) else 0
        }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        touchesDown = 0
        renderPending = false
        suggestionsAllowed = WordAtCursor.suggestionsAllowed(info?.inputType ?: 0)
        personal = null // настройки могли стереть словарь: перечитать
        // инсеты могли прийти до показа или измениться после него: пересчитываем отступ снизу
        if (::root.isInitialized) root.requestApplyInsets()
        val cls = (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS
        mode = if (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) Mode.SYM1 else Mode.LETTERS
        val order = langOrder()
        if (letters !in order) letters = order.first()
        shiftState.applyAutoCaps(wantAutoCaps())
        if (::root.isInitialized) render()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        handler.removeCallbacksAndMessages(null)
        touchesDown = 0
        renderPending = false
        super.onFinishInputView(finishingInput)
    }

    // ---------------------------------------------------------------- rendering

    private fun render() {
        refreshTheme()
        root.setBackgroundColor(color(R.color.kb_bg))
        root.removeAllViews()
        suggestViews.clear()
        if (mode == Mode.EMOJI) {
            renderEmoji()
            return
        }
        val layout = when (mode) {
            Mode.SYM1 -> LayoutId.SYM1
            Mode.SYM2 -> LayoutId.SYM2
            else -> letters
        }
        val rows = Layouts.rows(layout, Prefs.numberRow(this) && mode == Mode.LETTERS)
        if (stripVisible()) root.addView(buildSuggestStrip())
        for ((i, row) in rows.withIndex()) {
            val rowView = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, rowHeight())
                // Нижний ряд отодвигаем от краёв экрана, чтобы крайние кнопки были вне зоны наложения иконки IME
                if (i == rows.lastIndex) setPadding(dp(9), 0, dp(9), 0)
            }
            for (key in row) rowView.addView(makeKey(key))
            root.addView(rowView)
        }
        updateSuggestions()
    }

    // ---------------------------------------------------------------- suggestions

    private var suggester: Suggester? = null
    private var suggesterLoading = false
    private var suggestionsAllowed = true
    private val suggestViews = ArrayList<TextView>()
    private var shownSuggestions: List<String> = emptyList()

    /** Полоса есть только в узбекской раскладке (словарь узбекский), если включена и поле подходит. */
    private fun stripVisible() =
        mode == Mode.LETTERS && letters == LayoutId.UZ && suggestionsAllowed && Prefs.suggestions(this)

    private var personal: PersonalWords? = null

    private fun personalWords(): PersonalWords? {
        if (!Prefs.personalWords(this)) return null
        return personal ?: Prefs.loadPersonalWords(this).also { personal = it }
    }

    /**
     * Конец слова (пробел, Enter, знак): если слова нет во встроенном словаре, учитываем его в личном.
     * Только узбекская раскладка и поля, где подсказки разрешены (не пароли, не почта, не адреса).
     */
    private fun learnWordBeforeCursor() {
        if (letters != LayoutId.UZ || !suggestionsAllowed) return
        val p = personalWords() ?: return
        val s = suggester ?: return
        val before = currentInputConnection?.getTextBeforeCursor(LOOKBEHIND, 0) ?: return
        val word = WordAtCursor.current(before)
        if (word.isEmpty() || s.contains(word)) return
        if (p.learn(word)) Prefs.savePersonalWords(this, p)
    }

    /** Словарь читаем один раз в фоне; при ошибке чтения подсказки просто не показываются. */
    private fun loadSuggester() {
        if (suggester != null || suggesterLoading) return
        suggesterLoading = true
        Thread {
            val loaded = try {
                assets.open("words_uz.tsv").bufferedReader().useLines { Suggester.fromTsv(it) }
            } catch (_: java.io.IOException) {
                null
            }
            if (loaded != null) handler.post {
                suggester = loaded
                updateSuggestions()
            }
        }.start()
    }

    private fun buildSuggestStrip(): View {
        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(40))
        }
        repeat(3) { i ->
            val tv = TextView(this).apply {
                gravity = Gravity.CENTER
                textSize = 17f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(color(R.color.kb_text))
                layoutParams = LinearLayout.LayoutParams(0, MATCH_PARENT, 1f)
                setOnClickListener { acceptSuggestion(i, this) }
            }
            suggestViews.add(tv)
            strip.addView(tv)
            if (i < 2) strip.addView(View(this).apply {
                setBackgroundColor(color(R.color.kb_hint))
                layoutParams = LinearLayout.LayoutParams(dp(1), dp(20)).apply { gravity = Gravity.CENTER_VERTICAL }
            })
        }
        return strip
    }

    /** Обновляет три ячейки по слову слева от курсора. Перерисовки не требует. */
    private fun updateSuggestions() {
        if (suggestViews.isEmpty()) return
        loadSuggester()
        val before = currentInputConnection?.getTextBeforeCursor(LOOKBEHIND, 0)
        val word = if (before == null) "" else WordAtCursor.current(before)
        val s = suggester
        shownSuggestions = if (s == null || word.isEmpty()) emptyList() else s.suggest(word, extra = personalWords()?.suggestable() ?: emptyMap())
        for ((i, tv) in suggestViews.withIndex()) tv.text = shownSuggestions.getOrNull(i) ?: ""
    }

    /** Заменяет набираемое слово выбранным и ставит пробел. */
    private fun acceptSuggestion(index: Int, view: View) {
        val pick = shownSuggestions.getOrNull(index) ?: return
        val ic = currentInputConnection ?: return
        val before = ic.getTextBeforeCursor(LOOKBEHIND, 0) ?: return
        val word = WordAtCursor.current(before)
        haptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
        lastConversion = null
        ic.beginBatchEdit()
        ic.deleteSurroundingText(word.length, 0)
        ic.commitText("$pick ", 1)
        ic.endBatchEdit()
        refreshAutoCaps()
        updateSuggestions()
    }

    /** Курсор переставили или текст изменили снаружи: подсказки должны соответствовать новому слову. */
    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int,
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        updateSuggestions()
    }

    // ---------------------------------------------------------------- emoji panel

    private fun renderEmoji() {
        // вкладки категорий
        val tabs = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(46))
        }
        val icons = listOf(Emoji.RECENT_ICON) + Emoji.CATEGORIES.map { it.icon } + CLIPBOARD_ICON
        val activeBg = (color(R.color.kb_accent) and 0x00FFFFFF) or 0x55000000
        for ((i, icon) in icons.withIndex()) {
            tabs.addView(TextView(this).apply {
                text = icon
                textSize = 20f
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, MATCH_PARENT, 1f).apply { setMargins(dp(1), dp(2), dp(1), dp(2)) }
                background = GradientDrawable().apply {
                    cornerRadius = dp(8).toFloat()
                    setColor(if (i == emojiTab) activeBg else Color.TRANSPARENT)
                }
                setOnClickListener {
                    haptic(this, HapticFeedbackConstants.KEYBOARD_TAP)
                    emojiTab = i
                    render()
                }
            })
        }
        root.addView(tabs)

        if (emojiTab == clipboardTab()) addClipboardPanel() else addEmojiGrid()
        addEmojiBottomRow()
    }

    private fun clipboardTab() = Emoji.CATEGORIES.size + 1

    // ---------------------------------------------------------------- clipboard panel

    private fun addClipboardPanel() {
        val enabled = Prefs.clipboardHistory(this)
        val passwordField = ClipHistory.isPasswordInputType(currentInputEditorInfo?.inputType ?: 0)
        val items = if (enabled && !passwordField) Prefs.loadClipHistory(this).items else emptyList()
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val message = when {
            passwordField -> R.string.clip_password_field
            !enabled -> R.string.clip_disabled
            items.isEmpty() -> R.string.clip_empty
            else -> 0
        }
        if (message != 0) {
            col.addView(TextView(this).apply {
                text = getString(message)
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(dp(16), 0, dp(16), 0)
                setTextColor(color(R.color.kb_hint))
                layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(EMOJI_GRID_HEIGHT))
            })
        } else {
            col.addView(TextView(this).apply {
                text = getString(R.string.clip_clear)
                textSize = 14f
                gravity = Gravity.END
                setPadding(dp(12), dp(8), dp(12), dp(8))
                setTextColor(color(R.color.kb_accent))
                setOnClickListener {
                    haptic(this, HapticFeedbackConstants.KEYBOARD_TAP)
                    Prefs.clearClipHistory(this@UzKeyboardService)
                    render()
                }
            })
            for (item in items) col.addView(clipRow(item))
        }
        root.addView(ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(EMOJI_GRID_HEIGHT))
            isVerticalScrollBarEnabled = false
            addView(col)
        })
    }

    private fun clipRow(item: String) = TextView(this).apply {
        text = item.replace('\n', ' ').trim()
        textSize = 15f
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        gravity = Gravity.CENTER_VERTICAL
        setTextColor(color(R.color.kb_text))
        setPadding(dp(12), 0, dp(12), 0)
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(44)).apply { setMargins(dp(4), dp(2), dp(4), dp(2)) }
        background = GradientDrawable().apply {
            cornerRadius = dp(8).toFloat()
            setColor(color(R.color.kb_key))
        }
        // нажатие вставляет текст, долгое нажатие удаляет запись
        setOnClickListener {
            haptic(this, HapticFeedbackConstants.KEYBOARD_TAP)
            commit(item)
        }
        setOnLongClickListener {
            val h = Prefs.loadClipHistory(this@UzKeyboardService)
            h.remove(item)
            Prefs.saveClipHistory(this@UzKeyboardService, h)
            render()
            true
        }
    }

    private fun addEmojiGrid() {
        // сетка эмодзи
        val items = emojiItems(emojiTab)
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        if (items.isEmpty()) {
            grid.addView(TextView(this).apply {
                text = getString(R.string.emoji_empty)
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(color(R.color.kb_hint))
                layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(EMOJI_GRID_HEIGHT))
            })
        }
        for (chunk in items.chunked(EMOJI_COLUMNS)) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(48))
            }
            for (e in chunk) row.addView(emojiCell(e))
            // добиваем последнюю строку пустышками, чтобы ячейки не растягивались
            repeat(EMOJI_COLUMNS - chunk.size) {
                row.addView(View(this), LinearLayout.LayoutParams(0, MATCH_PARENT, 1f))
            }
            grid.addView(row)
        }
        root.addView(ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, dp(EMOJI_GRID_HEIGHT))
            isVerticalScrollBarEnabled = false
            addView(grid)
        })
    }

    private fun addEmojiBottomRow() {
        // нижний ряд: ABC, пробел, ⌫
        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, rowHeight())
            setPadding(dp(9), 0, dp(9), 0)
        }
        for (k in listOf(Key("ABC", KeyType.ABC, 1.5f), Key(" ", KeyType.SPACE, 5f), Key("⌫", KeyType.DEL, 1.5f))) {
            bottom.addView(makeKey(k))
        }
        root.addView(bottom)
    }

    private fun emojiCell(e: String) = TextView(this).apply {
        text = e
        textSize = 24f
        gravity = Gravity.CENTER
        layoutParams = LinearLayout.LayoutParams(0, MATCH_PARENT, 1f)
        background = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), GradientDrawable().apply {
                cornerRadius = dp(8).toFloat()
                setColor(color(R.color.kb_key_pressed))
            })
        }
        setOnClickListener {
            haptic(this, HapticFeedbackConstants.KEYBOARD_TAP)
            commit(e)
            addRecent(e)
        }
    }

    private fun emojiItems(tab: Int): List<String> {
        if (tab == 0) return recentEmoji()
        return emojiCache.getOrPut(tab) {
            val all = Emoji.CATEGORIES[tab - 1].items
            // старые Android не знают новых эмодзи: прячем те, для которых нет глифа (иначе «квадратики»)
            all.filter { glyphPaint.hasGlyph(it) }.ifEmpty { all }
        }
    }

    private fun recentEmoji(): List<String> =
        prefs.getString(PREF_RECENT, null)?.split('|')?.filter { it.isNotEmpty() } ?: emptyList()

    private fun addRecent(e: String) {
        val list = (listOf(e) + recentEmoji().filter { it != e }).take(Emoji.RECENT_MAX)
        prefs.edit().putString(PREF_RECENT, list.joinToString("|")).apply()
    }

    /**
     * Перерисовка пересоздаёт все клавиши и отменяет касание, которое в этот момент лежит на клавише
     * (при быстрой печати пальцы перекрываются, и теряется, например, пробел). Поэтому, пока хоть один
     * палец на клавише, перерисовку откладываем до последнего отпускания.
     */
    private fun renderLater() {
        if (touchesDown > 0) renderPending = true else handler.post { render() }
    }

    private var touchesDown = 0
    private var renderPending = false

    private fun touchEnded() {
        if (touchesDown > 0) touchesDown--
        if (touchesDown == 0 && renderPending) {
            renderPending = false
            handler.post { render() }
        }
    }

    private fun isFunc(t: KeyType) = t != KeyType.CHAR && t != KeyType.SPACE

    // Shift действует только на буквах: в слоях символов «π» не должна превращаться в «Π»
    private fun charText(key: Key): String =
        if (shift != Shift.OFF && mode == Mode.LETTERS) key.label.uppercase(Locale.ROOT) else key.label

    private fun displayLabel(key: Key): CharSequence = when (key.type) {
        KeyType.CHAR -> charText(key)
        KeyType.SHIFT -> when (shift) {
            Shift.OFF -> "⇧"
            Shift.ONCE -> "⬆"
            Shift.LOCK -> "⇪"
        }
        KeyType.SPACE -> if (mode == Mode.LETTERS) Layouts.shortTitle(letters) else ""
        else -> key.label
    }

    private fun makeKey(key: Key): View {
        val lp = LinearLayout.LayoutParams(0, MATCH_PARENT, key.weight)
        if (key.type == KeyType.SPACER) return View(this).apply { layoutParams = lp }

        val func = isFunc(key.type)
        val shiftActive = key.type == KeyType.SHIFT && shift != Shift.OFF
        val textColor = if (shiftActive) Color.WHITE else color(R.color.kb_text)

        // Внешний контейнер без отступов принимает касания, включая зазоры между клавишами:
        // промах на пару миллиметров мимо пробела не теряется. Видимая клавиша лежит внутри с отступами.
        val container = FrameLayout(this).apply { layoutParams = lp }
        val visual = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) }
            background = keyBackground(func, shiftActive)
            isDuplicateParentStateEnabled = true
        }
        container.addView(visual)

        visual.addView(
            TextView(this).apply {
                text = displayLabel(key)
                gravity = Gravity.CENTER
                setTextColor(textColor)
                if (key.type == KeyType.SPACE) {
                    maxLines = 1
                    setTextColor(color(R.color.kb_hint))
                }
                textSize = when (key.type) {
                    KeyType.CHAR, KeyType.SHIFT, KeyType.DEL, KeyType.EMOJI -> 25f
                    KeyType.SPACE -> 14f
                    else -> 15f
                }
                layoutParams = FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            }
        )

        key.hint?.let { h ->
            visual.addView(
                TextView(this).apply {
                    text = h
                    textSize = 10f
                    setTextColor(color(R.color.kb_hint))
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP or Gravity.END,
                    ).apply { setMargins(0, dp(2), dp(5), 0) }
                }
            )
        }

        attachTouch(container, key)
        return container
    }

    private fun keyBackground(func: Boolean, accent: Boolean): StateListDrawable {
        fun shape(color: Int) = GradientDrawable().apply {
            cornerRadius = dp(6).toFloat()
            setColor(color)
        }
        val normal = when {
            accent -> color(R.color.kb_accent)
            func -> color(R.color.kb_func)
            else -> color(R.color.kb_key)
        }
        val pressed = if (func) color(R.color.kb_func_pressed) else color(R.color.kb_key_pressed)
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), shape(pressed))
            addState(intArrayOf(), shape(normal))
        }
    }

    // ---------------------------------------------------------------- touch

    // Клик на клавише обрабатываем сами (повтор, долгое нажатие, свайп), performClick не нужен
    @SuppressLint("ClickableViewAccessibility")
    private fun attachTouch(v: View, key: Key) {
        var longFired = false
        var downX = 0f
        var swiped = false
        val swipeThreshold = dp(40)
        val canSwipe = key.type == KeyType.SPACE && mode == Mode.LETTERS

        val longPress = Runnable {
            longFired = true
            if (key.type == KeyType.LANG) showImePicker() else key.hint?.let { commit(it) }
        }
        val repeatDelete = object : Runnable {
            override fun run() {
                deleteBack()
                handler.postDelayed(this, 55)
            }
        }

        v.setOnTouchListener { view, e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    touchesDown++
                    view.isPressed = true
                    haptic(view, HapticFeedbackConstants.KEYBOARD_TAP)
                    longFired = false
                    swiped = false
                    downX = e.x
                    when {
                        key.type == KeyType.DEL -> {
                            deleteBack()
                            handler.postDelayed(repeatDelete, 400)
                        }
                        key.type == KeyType.LANG -> handler.postDelayed(longPress, 500)
                        key.hint != null -> handler.postDelayed(longPress, 380)
                    }
                }
                MotionEvent.ACTION_MOVE -> if (canSwipe && !swiped) {
                    val dx = e.x - downX
                    if (kotlin.math.abs(dx) >= swipeThreshold) {
                        swiped = true
                        view.isPressed = false
                        val order = langOrder()
                        letters = if (dx > 0) Layouts.next(letters, order) else Layouts.prev(letters, order)
                        haptic(view, HapticFeedbackConstants.CLOCK_TICK)
                        renderLater()
                    }
                }
                MotionEvent.ACTION_UP -> {
                    view.isPressed = false
                    handler.removeCallbacks(longPress)
                    handler.removeCallbacks(repeatDelete)
                    if (key.type != KeyType.DEL && !longFired && !swiped) onKey(key)
                    touchEnded()
                }
                MotionEvent.ACTION_CANCEL -> {
                    view.isPressed = false
                    handler.removeCallbacks(longPress)
                    handler.removeCallbacks(repeatDelete)
                    touchEnded()
                }
            }
            true
        }
    }

    // ---------------------------------------------------------------- key logic

    private fun onKey(key: Key) {
        lastConversion = null
        if (key.type == KeyType.SPACE || key.type == KeyType.ENTER ||
            (key.type == KeyType.CHAR && !WordAtCursor.isWordChar(charText(key).firstOrNull() ?: 'a'))
        ) learnWordBeforeCursor()
        when (key.type) {
            KeyType.CHAR -> {
                typeChar(charText(key))
                if (mode == Mode.LETTERS && shiftState.onLetterTyped()) renderLater()
            }
            KeyType.SHIFT -> {
                shiftState.onShiftTap(SystemClock.uptimeMillis())
                renderLater()
            }
            KeyType.SPACE -> {
                commit(" ")
                refreshAutoCaps()
            }
            KeyType.ENTER -> {
                handleEnter()
                refreshAutoCaps()
            }
            KeyType.LANG -> {
                letters = Layouts.next(letters, langOrder())
                renderLater()
            }
            KeyType.SYMBOLS -> {
                mode = Mode.SYM1
                renderLater()
            }
            KeyType.SYM_PAGE -> {
                mode = if (mode == Mode.SYM1) Mode.SYM2 else Mode.SYM1
                renderLater()
            }
            KeyType.ABC -> {
                mode = Mode.LETTERS
                renderLater()
            }
            KeyType.EMOJI -> {
                mode = Mode.EMOJI
                // нет недавних — стартуем с вкладки 😀
                emojiTab = if (recentEmoji().isEmpty()) 1 else 0
                renderLater()
            }
            KeyType.DEL, KeyType.SPACER -> Unit
        }
        updateSuggestions()
    }

    private fun showImePicker() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        try {
            imm.showInputMethodPicker()
        } catch (_: RuntimeException) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) switchToNextInputMethod(false)
        }
    }

    private fun commit(text: String) {
        lastConversion = null
        currentInputConnection?.commitText(text, 1)
    }

    /** Последняя автозамена (sh→ş и т. п.): Backspace сразу после неё возвращает набранное. */
    private class Undo(val inserted: String, val original: String)

    private var lastConversion: Undo? = null

    /** Ввод буквы с автоконвертацией старой латиницы (только узбекская раскладка и если включено в настройках). */
    private fun typeChar(text: String) {
        val ic = currentInputConnection ?: return
        if (mode == Mode.LETTERS && letters == LayoutId.UZ && text.length == 1 && Prefs.autoConvert(this)) {
            val before = ic.getTextBeforeCursor(LOOKBEHIND, 0)
            val r = if (before != null) UzAutoConvert.onChar(before, text[0]) else null
            if (r != null) {
                ic.beginBatchEdit()
                ic.deleteSurroundingText(r.deleteBefore, 0)
                ic.commitText(r.insert, 1)
                ic.endBatchEdit()
                lastConversion = r.original?.let { Undo(r.insert, it) }
                return
            }
        }
        commit(text)
    }

    private fun deleteBack() {
        deleteBackNow()
        updateSuggestions()
    }

    private fun deleteBackNow() {
        val undo = lastConversion
        lastConversion = null
        if (undo != null) {
            val ic = currentInputConnection
            val before = ic?.getTextBeforeCursor(undo.inserted.length, 0)
            if (ic != null && before != null && before.toString() == undo.inserted) {
                ic.beginBatchEdit()
                ic.deleteSurroundingText(undo.inserted.length, 0)
                ic.commitText(undo.original, 1)
                ic.endBatchEdit()
                return
            }
        }
        sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
    }

    private fun handleEnter() {
        val ei = currentInputEditorInfo
        val action = (ei?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val noAction = ei == null ||
            (ei.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0 ||
            action == EditorInfo.IME_ACTION_NONE ||
            action == EditorInfo.IME_ACTION_UNSPECIFIED
        if (noAction) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        } else {
            currentInputConnection?.performEditorAction(action)
        }
    }

    // ---------------------------------------------------------------- auto caps

    private fun wantAutoCaps(): Boolean {
        val ei = currentInputEditorInfo ?: return false
        val caps = currentInputConnection?.getCursorCapsMode(ei.inputType) ?: 0
        return caps != 0
    }

    private fun refreshAutoCaps() {
        if (mode != Mode.LETTERS) return
        if (shiftState.applyAutoCaps(wantAutoCaps())) renderLater()
    }

    // ---------------------------------------------------------------- utils

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private companion object {
        const val EMOJI_GRID_HEIGHT = 192 // dp
        const val EMOJI_COLUMNS = 8
        const val PREF_RECENT = "recent_emoji"
        const val CLIPBOARD_ICON = "📋"
        const val LOOKBEHIND = 48 // символов слева от курсора для автоконвертации
    }
}
