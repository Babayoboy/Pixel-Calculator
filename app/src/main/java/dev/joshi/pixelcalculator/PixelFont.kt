package dev.joshi.pixelcalculator

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.view.View
import kotlin.math.roundToInt

/**
 * Crisp 5x7 pixel-grid bitmap font renderer for authentic retro digital / LCD display.
 */
object PixelFont {
    // Each character is 7 rows of 5-bit patterns (MSB = leftmost pixel).
    private val glyphs: Map<Char, IntArray> = mapOf(
        '0' to intArrayOf(0b01110, 0b10001, 0b10011, 0b10101, 0b11001, 0b10001, 0b01110),
        '1' to intArrayOf(0b00100, 0b01100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110),
        '2' to intArrayOf(0b01110, 0b10001, 0b00001, 0b00110, 0b01000, 0b10000, 0b11111),
        '3' to intArrayOf(0b11110, 0b00001, 0b00001, 0b01110, 0b00001, 0b00001, 0b11110),
        '4' to intArrayOf(0b00010, 0b00110, 0b01010, 0b10010, 0b11111, 0b00010, 0b00010),
        '5' to intArrayOf(0b11111, 0b10000, 0b11110, 0b00001, 0b00001, 0b10001, 0b01110),
        '6' to intArrayOf(0b01110, 0b10000, 0b10000, 0b11110, 0b10001, 0b10001, 0b01110),
        '7' to intArrayOf(0b11111, 0b00001, 0b00010, 0b00100, 0b01000, 0b01000, 0b01000),
        '8' to intArrayOf(0b01110, 0b10001, 0b10001, 0b01110, 0b10001, 0b10001, 0b01110),
        '9' to intArrayOf(0b01110, 0b10001, 0b10001, 0b01111, 0b00001, 0b00001, 0b01110),

        'A' to intArrayOf(0b01110, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001),
        'B' to intArrayOf(0b11110, 0b10001, 0b10001, 0b11110, 0b10001, 0b10001, 0b11110),
        'C' to intArrayOf(0b01110, 0b10001, 0b10000, 0b10000, 0b10000, 0b10001, 0b01110),
        'D' to intArrayOf(0b11110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b11110),
        'E' to intArrayOf(0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b11111),
        'F' to intArrayOf(0b11111, 0b10000, 0b10000, 0b11110, 0b10000, 0b10000, 0b10000),
        'G' to intArrayOf(0b01110, 0b10001, 0b10000, 0b10111, 0b10001, 0b10001, 0b01110),
        'H' to intArrayOf(0b10001, 0b10001, 0b10001, 0b11111, 0b10001, 0b10001, 0b10001),
        'I' to intArrayOf(0b01110, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b01110),
        'K' to intArrayOf(0b10001, 0b10010, 0b10100, 0b11000, 0b10100, 0b10010, 0b10001),
        'L' to intArrayOf(0b10000, 0b10000, 0b10000, 0b10000, 0b10000, 0b10000, 0b11111),
        'M' to intArrayOf(0b10001, 0b11011, 0b10101, 0b10101, 0b10001, 0b10001, 0b10001),
        'N' to intArrayOf(0b10001, 0b11001, 0b10101, 0b10011, 0b10001, 0b10001, 0b10001),
        'O' to intArrayOf(0b01110, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110),
        'P' to intArrayOf(0b11110, 0b10001, 0b10001, 0b11110, 0b10000, 0b10000, 0b10000),
        'R' to intArrayOf(0b11110, 0b10001, 0b10001, 0b11110, 0b10100, 0b10010, 0b10001),
        'S' to intArrayOf(0b01111, 0b10000, 0b10000, 0b01110, 0b00001, 0b00001, 0b11110),
        'T' to intArrayOf(0b11111, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100, 0b00100),
        'U' to intArrayOf(0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01110),
        'V' to intArrayOf(0b10001, 0b10001, 0b10001, 0b10001, 0b10001, 0b01010, 0b00100),
        'W' to intArrayOf(0b10001, 0b10001, 0b10001, 0b10101, 0b10101, 0b11011, 0b10001),
        'X' to intArrayOf(0b10001, 0b10001, 0b01010, 0b00100, 0b01010, 0b10001, 0b10001),
        'Y' to intArrayOf(0b10001, 0b10001, 0b01010, 0b00100, 0b00100, 0b00100, 0b00100),

        '+' to intArrayOf(0b00000, 0b00100, 0b00100, 0b11111, 0b00100, 0b00100, 0b00000),
        '-' to intArrayOf(0b00000, 0b00000, 0b00000, 0b11111, 0b00000, 0b00000, 0b00000),
        '−' to intArrayOf(0b00000, 0b00000, 0b00000, 0b11111, 0b00000, 0b00000, 0b00000),
        '×' to intArrayOf(0b00000, 0b10001, 0b01010, 0b00100, 0b01010, 0b10001, 0b00000),
        '÷' to intArrayOf(0b00000, 0b00100, 0b00000, 0b11111, 0b00000, 0b00100, 0b00000),
        '%' to intArrayOf(0b11001, 0b11010, 0b00010, 0b00100, 0b01000, 0b01011, 0b10011),
        '±' to intArrayOf(0b00100, 0b00100, 0b11111, 0b00100, 0b00100, 0b00000, 0b11111),
        '=' to intArrayOf(0b00000, 0b00000, 0b11111, 0b00000, 0b11111, 0b00000, 0b00000),
        '.' to intArrayOf(0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b01100, 0b01100),
        ':' to intArrayOf(0b00000, 0b01100, 0b01100, 0b00000, 0b01100, 0b01100, 0b00000),
        '/' to intArrayOf(0b00001, 0b00010, 0b00010, 0b00100, 0b01000, 0b01000, 0b10000),
        '·' to intArrayOf(0b00000, 0b00000, 0b00000, 0b00100, 0b00000, 0b00000, 0b00000),
        '←' to intArrayOf(0b00000, 0b00100, 0b01000, 0b11111, 0b01000, 0b00100, 0b00000),
        '^' to intArrayOf(0b00100, 0b01010, 0b10001, 0b00000, 0b00000, 0b00000, 0b00000),
        ' ' to intArrayOf(0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000, 0b00000)
    )

    fun drawText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        pixelSize: Float,
        paint: Paint
    ) {
        val upper = text.uppercase()
        var cursorX = x
        val charAdvance = 6f * pixelSize
        for (ch in upper) {
            val rows = glyphs[ch] ?: glyphs[' ']!!
            for (r in 0 until 7) {
                val rowBits = rows[r]
                for (c in 0 until 5) {
                    if ((rowBits and (1 shl (4 - c))) != 0) {
                        val left = cursorX + c * pixelSize
                        val top = y + r * pixelSize
                        canvas.drawRect(left, top, left + pixelSize, top + pixelSize, paint)
                    }
                }
            }
            cursorX += charAdvance
        }
    }

    fun measureWidth(text: String, pixelSize: Float): Float {
        if (text.isEmpty()) return 0f
        return (text.length * 6 - 1) * pixelSize
    }

    fun measureHeight(pixelSize: Float): Float = 7f * pixelSize
}

class PixelTextView(
    context: Context,
    var text: String = "",
    var pixelSizeDp: Float = 3f,
    var color: Int = 0xFF000000.toInt(),
    var align: Align = Align.CENTER
) : View(context) {

    enum class Align { LEFT, CENTER, RIGHT }

    private val paint = Paint().apply {
        isAntiAlias = false
        style = Paint.Style.FILL
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (text.isEmpty()) return
        paint.color = color
        val px = pixelSizeDp * resources.displayMetrics.density
        val textW = PixelFont.measureWidth(text, px)
        val textH = PixelFont.measureHeight(px)

        val x = when (align) {
            Align.LEFT -> paddingLeft.toFloat()
            Align.CENTER -> (width - textW) / 2f
            Align.RIGHT -> width - paddingRight - textW
        }
        val y = (height - textH) / 2f
        PixelFont.drawText(canvas, text, x, y, px, paint)
    }
}

/**
 * Tiled retro LCD pixel-matrix background drawable so the pixel grid is subtly visible.
 */
class PixelGridDrawable(
    bgColor: Int,
    inkColor: Int,
    cellSizePx: Float
) : Drawable() {
    private val size = cellSizePx.roundToInt().coerceAtLeast(3)
    private val paint = Paint().apply {
        isAntiAlias = false
        val tile = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val c = Canvas(tile)
        c.drawColor(bgColor)
        val linePaint = Paint().apply {
            isAntiAlias = false
            color = Color.argb(
                24,
                Color.red(inkColor),
                Color.green(inkColor),
                Color.blue(inkColor)
            )
            strokeWidth = 1f
        }
        c.drawLine(0f, 0f, size.toFloat(), 0f, linePaint)
        c.drawLine(0f, 0f, 0f, size.toFloat(), linePaint)
        shader = BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    }

    override fun draw(canvas: Canvas) {
        canvas.drawRect(bounds, paint)
    }

    override fun setAlpha(alpha: Int) {
        paint.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        paint.colorFilter = colorFilter
    }

    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}
