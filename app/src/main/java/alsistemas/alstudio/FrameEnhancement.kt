package alsistemas.alstudio

import android.graphics.Bitmap

/** Processa por linhas, sem matrizes de pixels do tamanho da imagem. Não redimensiona. */
internal object FrameEnhancement {
    fun apply(source: Bitmap, treatment: FrameTreatment, checkCancelled: () -> Unit = {}): Bitmap {
        if (treatment.filter == FrameFilter.ORIGINAL || treatment.strength <= 0) return source
        val width = source.width
        val height = source.height
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            result.density = source.density
            result.setHasAlpha(source.hasAlpha())
            var previous = IntArray(width)
            var current = IntArray(width)
            var next = IntArray(width)
            val output = IntArray(width)
            source.getPixels(current, 0, width, 0, 0, width, 1)
            current.copyInto(previous)
            source.getPixels(next, 0, width, 0, minOf(1,height-1), width, 1)
            for (y in 0 until height) {
                checkCancelled()
                for (x in 0 until width) {
                    output[x] = FrameEnhanceKernel.pixel(current[x], current[maxOf(0,x-1)],
                        current[minOf(width-1,x+1)], previous[x], next[x], treatment)
                }
                result.setPixels(output, 0, width, 0, y, width, 1)
                val spare = previous
                previous = current
                current = next
                next = spare
                if (y+2 < height) source.getPixels(next,0,width,0,y+2,width,1)
                else current.copyInto(next)
            }
            return result
        } catch (t: Throwable) {
            result.recycle()
            throw t
        }
    }
}
