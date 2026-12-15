package dev.joshi.pixelcalculator

import android.app.Activity
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private enum class ThemeMode { LIGHT, DARK, SUN }
    private enum class Panel { CALC, HISTORY, SETTINGS }

    private var themeMode = ThemeMode.LIGHT
    private var tintStage = 10 // 1..10 (10 = max green matching reference)
    private var contrastStage = 10 // 1..10 (10 = max contrast)
    private var scientificMode = false
    private var radiansMode = false
    private var activePanel = Panel.CALC

    private var current = "0"
    private var accumulator: Double? = null
    private var operator: Char? = null
    private var fresh = true
    private var memory = 0.0
    private var lastExpression = ""
    private val history = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadSettings()
        render()
    }

    override fun onPause() {
        super.onPause()
        saveSettings()
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences("pixel_calc_prefs", MODE_PRIVATE)
        val modeName = prefs.getString("themeMode", ThemeMode.LIGHT.name)
        themeMode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.LIGHT
        tintStage = prefs.getInt("tintStage", 10).coerceIn(1, 10)
        contrastStage = prefs.getInt("contrastStage", 10).coerceIn(1, 10)
        scientificMode = prefs.getBoolean("scientificMode", false)
        radiansMode = prefs.getBoolean("radiansMode", false)
    }

    private fun saveSettings() {
        getSharedPreferences("pixel_calc_prefs", MODE_PRIVATE).edit()
            .putString("themeMode", themeMode.name)
            .putInt("tintStage", tintStage)
            .putInt("contrastStage", contrastStage)
            .putBoolean("scientificMode", scientificMode)
            .putBoolean("radiansMode", radiansMode)
            .apply()
    }

    private fun isDark(): Boolean = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SUN -> {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            hour < 6 || hour >= 19
        }
    }

    private fun lerpColor(neutral: Int, green: Int, t: Float): Int {
        val a = Color.alpha(neutral)
        val r = (Color.red(neutral) + (Color.red(green) - Color.red(neutral)) * t).roundToInt()
        val g = (Color.green(neutral) + (Color.green(green) - Color.green(neutral)) * t).roundToInt()
        val b = (Color.blue(neutral) + (Color.blue(green) - Color.blue(neutral)) * t).roundToInt()
        return Color.argb(a, r, g, b)
    }

    private fun tintT(): Float = (tintStage - 1) / 9f
    private fun contrastT(): Float = 0.35f + 0.65f * ((contrastStage - 1) / 9f)

    private fun bg(): Int = if (isDark()) {
        lerpColor(0xFF181A16.toInt(), 0xFF141B10.toInt(), tintT())
    } else {
        lerpColor(0xFFE4E2D8.toInt(), 0xFF93AB63.toInt(), tintT())
    }

    private fun keyBg(): Int = if (isDark()) {
        lerpColor(0xFF1E201B.toInt(), 0xFF141B10.toInt(), tintT())
    } else {
        lerpColor(0xFFD8D6CC.toInt(), 0xFF88A058.toInt(), tintT())
    }

    private fun ink(): Int {
        val fullInk = if (isDark()) {
            lerpColor(0xFFD7DDC4.toInt(), 0xFF93AB63.toInt(), tintT())
        } else {
            lerpColor(0xFF1F221C.toInt(), 0xFF1D2716.toInt(), tintT())
        }
        return lerpColor(bg(), fullInk, contrastT())
    }

    private fun render() {
        val dark = isDark()
        window.statusBarColor = bg()
        window.navigationBarColor = bg()
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (dark) 0 else
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
            setOnApplyWindowInsetsListener { v, insets ->
                @Suppress("DEPRECATION")
                v.setPadding(
                    insets.systemWindowInsetLeft + dp(20),
                    insets.systemWindowInsetTop + dp(12),
                    insets.systemWindowInsetRight + dp(20),
                    insets.systemWindowInsetBottom + dp(12)
                )
                insets
            }
            setBackgroundColor(bg())
        }

        // Top-left MODE: BASIC / MODE: SCI button
        val modeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val modeLabel = if (scientificMode) "MODE: SCI" else "MODE: BASIC"
        val modeBtn = PixelTextView(
            this,
            text = modeLabel,
            pixelSizeDp = 1.8f,
            color = ink(),
            align = PixelTextView.Align.CENTER
        ).apply {
            isClickable = true
            isFocusable = true
            background = pixelShadowBox(keyBg(), ink(), borderDp = 2, shadowDp = 2)
            setOnClickListener {
                scientificMode = !scientificMode
                activePanel = Panel.CALC
                render()
            }
        }
        modeRow.addView(modeBtn, LinearLayout.LayoutParams(dp(140), dp(34)))
        root.addView(modeRow, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(8)
        })

        // LCD Display
        val lcd = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(10), dp(12), dp(10))
            background = borderBox(bg(), ink(), 2)
        }

        val topLineText = when {
            accumulator != null && operator != null -> {
                val leftStr = format(accumulator!!)
                val opStr = symbol(operator!!)
                if (fresh) "$leftStr $opStr" else "$leftStr $opStr $current"
            }
            else -> lastExpression
        }
        val histView = PixelTextView(
            this,
            text = topLineText,
            pixelSizeDp = 2.0f,
            color = ink(),
            align = PixelTextView.Align.RIGHT
        )
        lcd.addView(histView, LinearLayout.LayoutParams(-1, dp(24)))

        val divider = View(this).apply { setBackgroundColor(ink()) }
        lcd.addView(divider, LinearLayout.LayoutParams(-1, dp(1)).apply {
            topMargin = dp(6)
            bottomMargin = dp(6)
        })

        val indicators = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val memView = PixelTextView(
            this,
            text = if (memory != 0.0) "M" else "",
            pixelSizeDp = 1.8f,
            color = ink(),
            align = PixelTextView.Align.LEFT
        )
        val degView = PixelTextView(
            this,
            text = if (radiansMode) "RAD" else "DEG",
            pixelSizeDp = 1.8f,
            color = ink(),
            align = PixelTextView.Align.RIGHT
        ).apply {
            isClickable = true
            isFocusable = true
            setOnClickListener { radiansMode = !radiansMode; render() }
        }
        indicators.addView(memView, LinearLayout.LayoutParams(0, dp(20), 1f))
        indicators.addView(degView, LinearLayout.LayoutParams(dp(48), dp(20)))
        lcd.addView(indicators)

        val displayPx = if (current.length > 9) 4.2f else 6.0f
        val display = PixelTextView(
            this,
            text = current,
            pixelSizeDp = displayPx,
            color = ink(),
            align = PixelTextView.Align.RIGHT
        )
        lcd.addView(display, LinearLayout.LayoutParams(-1, 0, 1f))

        root.addView(lcd, LinearLayout.LayoutParams(-1, dp(164)).apply {
            bottomMargin = dp(12)
        })

        // Middle Content: Calculator Keypad, History Panel, or Settings Panel
        val middleContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        when (activePanel) {
            Panel.CALC -> middleContainer.addView(buildKeypad(), LinearLayout.LayoutParams(-1, -1))
            Panel.HISTORY -> middleContainer.addView(buildHistoryPanel(), LinearLayout.LayoutParams(-1, -1))
            Panel.SETTINGS -> middleContainer.addView(buildSettingsPanel(), LinearLayout.LayoutParams(-1, -1))
        }
        root.addView(middleContainer, LinearLayout.LayoutParams(-1, 0, 1f))

        // Full-width divider above footer
        root.addView(
            View(this).apply { setBackgroundColor(ink()) },
            LinearLayout.LayoutParams(-1, dp(2)).apply {
                topMargin = dp(12)
                bottomMargin = dp(10)
            }
        )

        // Footer: SETTINGS (left) & HISTORY (right) with short thick underlines
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        footer.addView(
            footerTab("SETTINGS", PixelTextView.Align.LEFT, activePanel == Panel.SETTINGS) {
                activePanel = if (activePanel == Panel.SETTINGS) Panel.CALC else Panel.SETTINGS
                render()
            },
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        footer.addView(
            footerTab("HISTORY", PixelTextView.Align.RIGHT, activePanel == Panel.HISTORY) {
                activePanel = if (activePanel == Panel.HISTORY) Panel.CALC else Panel.HISTORY
                render()
            },
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        root.addView(footer, LinearLayout.LayoutParams(-1, -2))

        setContentView(root)
    }

    private fun buildKeypad(): GridLayout {
        val sciRows = if (scientificMode) {
            listOf(
                listOf("SIN", "COS", "TAN", "SQRT"),
                listOf("LN", "LOG", "X^2", "X^Y")
            )
        } else {
            emptyList()
        }
        val basicRows = listOf(
            listOf("MC", "MR", "M+", "M-"),
            listOf("AC", "±", "%", "÷"),
            listOf("7", "8", "9", "X"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "←", "=")
        )
        val rows = sciRows + basicRows
        val keys = GridLayout(this).apply {
            columnCount = 4
            rowCount = rows.size
            useDefaultMargins = false
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        rows.forEachIndexed { row, values ->
            values.forEachIndexed { col, key ->
                val button = keyButton(key)
                val params = GridLayout.LayoutParams(
                    GridLayout.spec(row, 1, 1f),
                    GridLayout.spec(col, 1, 1f)
                ).apply {
                    width = 0
                    height = 0
                    setMargins(dp(4), dp(4), dp(4), dp(4))
                }
                keys.addView(button, params)
            }
        }
        return keys
    }

    private fun buildHistoryPanel(): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = borderBox(bg(), ink(), 2)
        }
        panel.addView(
            PixelTextView(this, "HISTORY", pixelSizeDp = 2.2f, color = ink(), align = PixelTextView.Align.LEFT),
            LinearLayout.LayoutParams(-1, dp(26))
        )
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        if (history.isEmpty()) {
            list.addView(
                PixelTextView(this, "NO HISTORY", pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.CENTER),
                LinearLayout.LayoutParams(-1, dp(48))
            )
        } else {
            history.forEach { entry ->
                val item = PixelTextView(this, entry, pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.RIGHT).apply {
                    isClickable = true
                    isFocusable = true
                    setPadding(dp(6), dp(8), dp(6), dp(8))
                    setOnClickListener {
                        val res = entry.substringAfterLast("= ").trim()
                        if (res.isNotEmpty()) {
                            current = res
                            fresh = true
                            activePanel = Panel.CALC
                            render()
                        }
                    }
                }
                list.addView(item, LinearLayout.LayoutParams(-1, dp(36)))
            }
        }
        scroll.addView(list)
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(8)
            bottomMargin = dp(8)
        })

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(
            actionButton("CLEAR") { history.clear(); render() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(6) }
        )
        actions.addView(
            actionButton("CLOSE") { activePanel = Panel.CALC; render() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(6) }
        )
        panel.addView(actions)
        return panel
    }

    private fun buildSettingsPanel(): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(12), dp(12), dp(12))
            background = borderBox(bg(), ink(), 2)
        }

        panel.addView(
            PixelTextView(this, "ANGLE", pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.LEFT),
            LinearLayout.LayoutParams(-1, dp(24))
        )
        val angleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        angleRow.addView(
            optionButton("DEG", !radiansMode) { radiansMode = false; render() },
            LinearLayout.LayoutParams(0, dp(40), 1f).apply { rightMargin = dp(4) }
        )
        angleRow.addView(
            optionButton("RAD", radiansMode) { radiansMode = true; render() },
            LinearLayout.LayoutParams(0, dp(40), 1f).apply { leftMargin = dp(4) }
        )
        panel.addView(angleRow, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(6)
            bottomMargin = dp(12)
        })

        panel.addView(
            PixelTextView(this, "THEME", pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.LEFT),
            LinearLayout.LayoutParams(-1, dp(24))
        )
        val themeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        themeRow.addView(
            optionButton("LIGHT", themeMode == ThemeMode.LIGHT) { themeMode = ThemeMode.LIGHT; render() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(4) }
        )
        themeRow.addView(
            optionButton("DARK", themeMode == ThemeMode.DARK) { themeMode = ThemeMode.DARK; render() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(4); rightMargin = dp(4) }
        )
        themeRow.addView(
            optionButton("SUN", themeMode == ThemeMode.SUN) { themeMode = ThemeMode.SUN; render() },
            LinearLayout.LayoutParams(0, dp(44), 1f).apply { leftMargin = dp(4) }
        )
        panel.addView(themeRow, LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(8)
            bottomMargin = dp(18)
        })

        panel.addView(
            PixelTextView(this, "GREEN TINT  $tintStage/10", pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.LEFT),
            LinearLayout.LayoutParams(-1, dp(24))
        )
        panel.addView(
            pixelSlider(tintStage) { tintStage = it; render() },
            LinearLayout.LayoutParams(-1, dp(34)).apply {
                topMargin = dp(6)
                bottomMargin = dp(14)
            }
        )

        panel.addView(
            PixelTextView(this, "CONTRAST  $contrastStage/10", pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.LEFT),
            LinearLayout.LayoutParams(-1, dp(24))
        )
        panel.addView(
            pixelSlider(contrastStage) { contrastStage = it; render() },
            LinearLayout.LayoutParams(-1, dp(34)).apply {
                topMargin = dp(6)
            }
        )

        panel.addView(View(this), LinearLayout.LayoutParams(-1, 0, 1f))
        panel.addView(
            actionButton("CLOSE") { activePanel = Panel.CALC; render() },
            LinearLayout.LayoutParams(-1, dp(44))
        )
        return panel
    }

    private fun optionButton(label: String, selected: Boolean, onClick: () -> Unit): PixelTextView {
        val fill = if (selected) ink() else keyBg()
        val text = if (selected) bg() else ink()
        return PixelTextView(this, label, pixelSizeDp = 2.0f, color = text, align = PixelTextView.Align.CENTER).apply {
            isClickable = true
            isFocusable = true
            background = pixelShadowBox(fill, ink(), borderDp = 2, shadowDp = 2)
            setOnClickListener { onClick() }
        }
    }

    private fun pixelSlider(stage: Int, onChange: (Int) -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(
                PixelTextView(this@MainActivity, "-", pixelSizeDp = 2.2f, color = ink(), align = PixelTextView.Align.CENTER).apply {
                    isClickable = true
                    isFocusable = true
                    background = pixelShadowBox(keyBg(), ink(), borderDp = 2, shadowDp = 2)
                    setOnClickListener { if (stage > 1) onChange(stage - 1) }
                },
                LinearLayout.LayoutParams(dp(36), -1).apply { rightMargin = dp(6) }
            )
            val bar = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                for (i in 1..10) {
                    val active = i <= stage
                    val cell = View(this@MainActivity).apply {
                        background = borderBox(if (active) ink() else keyBg(), ink(), 2)
                        isClickable = true
                        isFocusable = true
                        setOnClickListener { onChange(i) }
                    }
                    addView(cell, LinearLayout.LayoutParams(0, -1, 1f).apply {
                        if (i < 10) rightMargin = dp(3)
                    })
                }
            }
            addView(bar, LinearLayout.LayoutParams(0, -1, 1f))
            addView(
                PixelTextView(this@MainActivity, "+", pixelSizeDp = 2.2f, color = ink(), align = PixelTextView.Align.CENTER).apply {
                    isClickable = true
                    isFocusable = true
                    background = pixelShadowBox(keyBg(), ink(), borderDp = 2, shadowDp = 2)
                    setOnClickListener { if (stage < 10) onChange(stage + 1) }
                },
                LinearLayout.LayoutParams(dp(36), -1).apply { leftMargin = dp(6) }
            )
        }
    }

    private fun actionButton(label: String, onClick: () -> Unit): PixelTextView {
        return PixelTextView(this, label, pixelSizeDp = 2.0f, color = ink(), align = PixelTextView.Align.CENTER).apply {
            isClickable = true
            isFocusable = true
            background = pixelShadowBox(keyBg(), ink(), borderDp = 2, shadowDp = 2)
            setOnClickListener { onClick() }
        }
    }

    private fun footerTab(
        title: String,
        align: PixelTextView.Align,
        active: Boolean,
        onClick: () -> Unit
    ): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = if (align == PixelTextView.Align.LEFT) Gravity.START else Gravity.END
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
            addView(
                PixelTextView(this@MainActivity, title, pixelSizeDp = 1.7f, color = ink(), align = align),
                LinearLayout.LayoutParams(-1, dp(18))
            )
            addView(
                View(this@MainActivity).apply { setBackgroundColor(ink()) },
                LinearLayout.LayoutParams(dp(68), dp(if (active) 5 else 4)).apply { topMargin = dp(6) }
            )
        }
    }

    private fun keyButton(key: String): PixelTextView {
        val memoryKey = key in setOf("MC", "MR", "M+", "M-")
        val sciKey = key in setOf("SIN", "COS", "TAN", "SQRT", "LN", "LOG", "X^2", "X^Y")
        val resultKey = key == "="
        val faceColor = if (resultKey) ink() else keyBg()
        val textColor = if (resultKey) bg() else ink()
        val pxSize = when {
            sciKey -> 1.8f
            memoryKey -> 2.2f
            else -> if (scientificMode) 2.8f else 3.4f
        }

        return PixelTextView(
            this,
            text = key,
            pixelSizeDp = pxSize,
            color = textColor,
            align = PixelTextView.Align.CENTER
        ).apply {
            isClickable = true
            isFocusable = true
            contentDescription = when (key) {
                "X" -> "Multiply"; "÷" -> "Divide"; "-" -> "Subtract"; "=" -> "Equals"; "←" -> "Backspace"
                else -> key
            }
            background = pixelShadowBox(faceColor, ink(), borderDp = 2, shadowDp = 3)
            setOnClickListener { press(key); render() }
        }
    }

    private fun borderBox(fill: Int, stroke: Int, borderDp: Int) = GradientDrawable().apply {
        setColor(fill)
        setStroke(dp(borderDp), stroke)
        cornerRadius = 0f
    }

    private fun pixelShadowBox(fill: Int, stroke: Int, borderDp: Int, shadowDp: Int): LayerDrawable {
        val shadow = GradientDrawable().apply {
            setColor(stroke)
            cornerRadius = 0f
        }
        val face = GradientDrawable().apply {
            setColor(fill)
            setStroke(dp(borderDp), stroke)
            cornerRadius = 0f
        }
        val s = dp(shadowDp)
        return LayerDrawable(arrayOf(shadow, face)).apply {
            setLayerInset(0, s, s, 0, 0)
            setLayerInset(1, 0, 0, s, s)
        }
    }

    private fun press(key: String) {
        if (current == "Error" && key != "AC") current = "0"
        if (key.length == 1 && key[0].isDigit()) {
            current = if (fresh || current == "0") key else current + key
            fresh = false
            return
        }
        when (key) {
            "←" -> {
                if (!fresh) {
                    current = if (current.length <= 1 || (current.length == 2 && current.startsWith('-'))) {
                        "0"
                    } else {
                        current.dropLast(1)
                    }
                }
            }
            "." -> if (fresh) { current = "0."; fresh = false } else if (!current.contains('.')) current += "."
            "AC" -> {
                current = "0"
                accumulator = null
                operator = null
                fresh = true
                lastExpression = ""
            }
            "±" -> if (current != "0") current = if (current.startsWith('-')) current.drop(1) else "-$current"
            "%" -> { current = format(parse(current) / 100.0); fresh = true }
            "MC" -> memory = 0.0
            "MR" -> { current = format(memory); fresh = true }
            "M+" -> memory += parse(current)
            "M-" -> memory -= parse(current)
            "SIN", "COS", "TAN", "SQRT", "LN", "LOG", "X^2" -> {
                val x = parse(current)
                val angle = if (radiansMode) x else Math.toRadians(x)
                val res = when (key) {
                    "SIN" -> kotlin.math.sin(angle)
                    "COS" -> kotlin.math.cos(angle)
                    "TAN" -> kotlin.math.tan(angle)
                    "SQRT" -> if (x < 0) Double.NaN else kotlin.math.sqrt(x)
                    "LN" -> if (x <= 0) Double.NaN else kotlin.math.ln(x)
                    "LOG" -> if (x <= 0) Double.NaN else kotlin.math.log10(x)
                    else -> x * x
                }
                val expr = "$key(${format(x)}) = ${format(res)}"
                lastExpression = expr
                history.add(0, expr)
                while (history.size > 10) history.removeAt(history.lastIndex)
                current = if (res.isFinite()) format(res) else "Error"
                fresh = true
            }
            "+", "-", "X", "÷", "X^Y" -> {
                val next = when (key) { "+" -> '+'; "-" -> '-'; "X" -> '*'; "X^Y" -> '^'; else -> '/' }
                val value = parse(current)
                val oldOp = operator
                if (accumulator != null && oldOp != null) {
                    if (!fresh) {
                        accumulator = calculate(accumulator!!, value, oldOp)
                        current = format(accumulator!!)
                    }
                } else accumulator = value
                operator = next
                fresh = true
            }
            "=" -> {
                val left = accumulator
                val op = operator
                if (left != null && op != null) {
                    val right = parse(current)
                    val result = calculate(left, right, op)
                    val expr = "${format(left)} ${symbol(op)} ${format(right)} = ${format(result)}"
                    lastExpression = expr
                    history.add(0, expr)
                    while (history.size > 10) history.removeAt(history.lastIndex)
                    current = if (result.isFinite()) format(result) else "Error"
                    accumulator = null
                    operator = null
                    fresh = true
                }
            }
        }
    }

    private fun parse(value: String) = value.toDoubleOrNull() ?: 0.0
    private fun calculate(a: Double, b: Double, op: Char) = when (op) {
        '+' -> a + b; '-' -> a - b; '*' -> a * b; '^' -> Math.pow(a, b); '/' -> if (b == 0.0) Double.NaN else a / b; else -> b
    }
    private fun symbol(op: Char) = when (op) { '*' -> 'X'; '/' -> '÷'; '-' -> '-'; '^' -> '^'; else -> '+' }
    private fun format(value: Double): String {
        if (!value.isFinite()) return "Error"
        return String.format(Locale.US, "%.10f", value).trimEnd('0').trimEnd('.')
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
