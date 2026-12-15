package alsistemas.alstudio

internal enum class FrameFilter(val label: String) {
    ORIGINAL("Original (sem filtro)"), AUTO("Melhoria automática"),
    DENOISE("Redução de ruído"), SHARPEN("Nitidez"), SMOOTH("Suavização"),
    CONTRAST("Contraste"), COLOR("Cores")
}

internal data class FrameTreatment(val filter: FrameFilter = FrameFilter.ORIGINAL, val strength: Int = 35)

/** Filtros locais, determinísticos, sem reconstrução generativa. Mantém o canal alfa. */
internal object FrameEnhanceKernel {
    fun pixel(c: Int, l: Int, r: Int, u: Int, d: Int, treatment: FrameTreatment): Int {
        val strength = treatment.strength.coerceIn(0, 100)
        val filter = treatment.filter
        if (strength == 0 || filter == FrameFilter.ORIGINAL) return c
        fun channel(p: Int, shift: Int) = (p ushr shift) and 255
        val cr = channel(c, 16); val cg = channel(c, 8); val cb = channel(c, 0)
        fun distance(p: Int): Int = maxOf(kotlin.math.abs(cr - channel(p, 16)),
            kotlin.math.abs(cg - channel(p, 8)), kotlin.math.abs(cb - channel(p, 0)))
        fun weight(p: Int): Int = (32 - distance(p)).coerceAtLeast(0)
        val wl = weight(l); val wr = weight(r); val wu = weight(u); val wd = weight(d)
        val total = 64 + wl + wr + wu + wd
        val lum = (77 * cr + 150 * cg + 29 * cb) / 256
        fun corrected(shift: Int): Int {
            val v = channel(c, shift)
            val smooth = (64*v + wl*channel(l,shift) + wr*channel(r,shift) + wu*channel(u,shift) + wd*channel(d,shift)) / total
            val blur = (channel(l,shift) + channel(r,shift) + channel(u,shift) + channel(d,shift) + 2*v) / 6
            val detail = (v - blur).coerceIn(-22,22)
            val delta = when (filter) {
                FrameFilter.ORIGINAL -> 0
                FrameFilter.AUTO -> (smooth-v)*65/100 + detail*35/100 + (v-128)*8/100
                FrameFilter.DENOISE -> smooth-v
                FrameFilter.SHARPEN -> detail
                FrameFilter.SMOOTH -> (blur-v)*65/100
                FrameFilter.CONTRAST -> (v-128)*28/100
                FrameFilter.COLOR -> (v-lum)*30/100
            }
            return (v + delta*strength/100).coerceIn(0,255)
        }
        return (c and 0xff000000.toInt()) or (corrected(16) shl 16) or (corrected(8) shl 8) or corrected(0)
    }
}
