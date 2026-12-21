package alsistemas.alstudio

import android.graphics.Bitmap
import kotlin.math.roundToInt

/** Bounded CPU still-frame preview of the export kernel (nearest-tap approximation). */
internal object LocalizedBlurPreview {
    fun render(source: Bitmap, region: LocalizedBlur, checkCancelled: () -> Unit = {}): Bitmap {
        val area = requireNotNull(region.safe())
        val width = source.width
        val height = source.height
        val pixels = IntArray(width * height)
        source.getPixels(pixels,0,width,0,0,width,height)
        val output = pixels.copyOf()
        val step = minOf(width,height)*area.sampleStep()
        for (y in 0 until height) {
            checkCancelled()
            if ((y+.5f)/height !in area.top..area.bottom) continue
            for (x in 0 until width) {
                if ((x+.5f)/width !in area.left..area.right) continue
                var red=0; var green=0; var blue=0; var alpha=0
                for (dy in -2..2) for (dx in -2..2) {
                    val sx=(x+dx*step).roundToInt().coerceIn(0,width-1)
                    val sy=(y+dy*step).roundToInt().coerceIn(0,height-1)
                    val color=pixels[sy*width+sx]
                    val weight=(3-kotlin.math.abs(dx))*(3-kotlin.math.abs(dy))
                    red += ((color ushr 16) and 255)*weight
                    green += ((color ushr 8) and 255)*weight
                    blue += (color and 255)*weight
                    alpha += ((color ushr 24) and 255)*weight
                }
                output[y*width+x] = ((alpha/81) shl 24) or ((red/81) shl 16) or
                    ((green/81) shl 8) or (blue/81)
            }
        }
        return Bitmap.createBitmap(output,width,height,Bitmap.Config.ARGB_8888)
    }
}
