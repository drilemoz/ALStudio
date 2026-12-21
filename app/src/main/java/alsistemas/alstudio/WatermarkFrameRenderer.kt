package alsistemas.alstudio

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import kotlin.math.ceil

/** Rasterizes the actual watermark once per style/frame size. Both preview and export
 * draw this same transparent bitmap; manual line breaks and font choice are preserved. */
internal class WatermarkFrameRenderer {
    private data class Key(val cue: SubtitleCue, val width: Int, val height: Int)
    private var key: Key? = null
    private var cached: Bitmap? = null

    fun render(cue: SubtitleCue, frameWidth: Int, frameHeight: Int): Bitmap? {
        if (cue.text.isBlank() || frameWidth < 16 || frameHeight < 16) return null
        val next = Key(cue, frameWidth, frameHeight)
        if (key == next) return cached
        val nominal = WatermarkFramePolicy.fontPixels(cue.sizeSp, frameWidth)
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            textSize = nominal
            typeface = Typeface.create(SubtitleStyles.androidFamily(cue.fontFamily),
                if (cue.bold) Typeface.BOLD else Typeface.NORMAL)
        }
        val availableW = frameWidth * (1f - 2f * WatermarkFramePolicy.SIDE)
        val availableH = frameHeight * (1f - WatermarkFramePolicy.TOP - WatermarkFramePolicy.BOTTOM)
        val wanted = Layout.getDesiredWidth(cue.text, paint)
        val metrics = paint.fontMetrics
        val estimatedH = (metrics.bottom - metrics.top) * cue.text.lines().size
        val margin = nominal * .75f + 4f
        val fit = minOf(1f, availableW / (wanted + margin).coerceAtLeast(1f),
            availableH / (estimatedH + margin).coerceAtLeast(1f))
        paint.textSize = (nominal * fit).coerceAtLeast(.25f)
        val pad = ceil(paint.textSize * .34f).toInt() + 2
        val width = (ceil(Layout.getDesiredWidth(cue.text, paint)).toInt() + 2)
            .coerceIn(1, (availableW.toInt() - pad * 2).coerceAtLeast(1))
        val layout = StaticLayout.Builder.obtain(cue.text, 0, cue.text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER).setIncludePad(true)
            .setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NONE).build()
        val bitmap = Bitmap.createBitmap(width + pad * 2, layout.height.coerceAtLeast(1) + pad * 2,
            Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.translate(pad.toFloat(), pad.toFloat())
        val alpha = Color.alpha(cue.color)
        fun ink(color: Int) = (color and 0x00FFFFFF) or (alpha shl 24)
        if (cue.shadowOffsetDp > 0) {
            val shadow = SubtitleCaptionInk.shadowOffset(cue.shadowOffsetDp, paint.textSize)
            paint.color = ink(cue.shadowColor)
            canvas.save()
            canvas.translate(shadow, shadow)
            layout.draw(canvas)
            canvas.restore()
        }
        if (cue.outlineWidth > 0) {
            paint.color = ink(cue.outlineColor)
            paint.strokeJoin = Paint.Join.ROUND
            paint.strokeWidth = SubtitleCaptionInk.outlineRadius(cue.outlineWidth, paint.textSize) * 2f
            paint.style = Paint.Style.STROKE
            layout.draw(canvas)
        }
        paint.style = Paint.Style.FILL
        paint.color = cue.color
        layout.draw(canvas)
        // Never recycle a bitmap that may still be in use by Media3/Compose.
        key = next
        cached = bitmap
        return bitmap
    }
}
