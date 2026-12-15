package alsistemas.alstudio

fun main() {
    fun gray(v: Int) = 0xff000000.toInt() or (v shl 16) or (v shl 8) or v
    fun apply(c: Int, n: Int, f: FrameFilter, strength: Int = 100) = FrameEnhanceKernel.pixel(c,n,n,n,n,FrameTreatment(f,strength))
    val c = gray(130)
    check(apply(c,gray(120),FrameFilter.ORIGINAL) == c)
    for (f in FrameFilter.values()) check(apply(c,gray(120),f,0) == c)
    check((apply(c,gray(120),FrameFilter.DENOISE) and 255) in 120..129)
    check(apply(c,gray(0),FrameFilter.DENOISE) == c)
    check((apply(c,gray(120),FrameFilter.SHARPEN) and 255) > 130)
    check((apply(c,gray(120),FrameFilter.SMOOTH) and 255) < 130)
    check((apply(gray(200),gray(200),FrameFilter.CONTRAST) and 255) > 200)
    val red = 0x7fbc6040
    val saturated = apply(red,red,FrameFilter.COLOR)
    check((saturated ushr 24) == 127)
    check(((saturated ushr 16) and 255) > 188)
    check((saturated and 255) < 64)
    for (f in FrameFilter.values()) for (v in 0..255) {
        val result = apply(gray(v),gray(255-v),f)
        check(result ushr 24 == 255)
        check(((result ushr 16) and 255) == (result and 255))
    }
    println("OK: original, intensidade zero, ruído, contornos, nitidez, suavização, contraste, saturação e alfa")
}
