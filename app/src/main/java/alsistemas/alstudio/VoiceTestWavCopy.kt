package alsistemas.alstudio

import java.io.File
import java.io.OutputStream

/** Validate before opening the destination; stream without owning or deleting the source. */
internal object VoiceTestWavCopy {
    fun copy(source: File, maxBytes: Long, checkActive: () -> Unit, open: () -> OutputStream): Long {
        PocketOutputWav.inspect(source, maxBytes, checkActive)
        val expected = source.length()
        checkActive()
        var total = 0L
        source.inputStream().use { input ->
            open().use { output ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    checkActive()
                    val n = input.read(buffer)
                    if (n < 0) break
                    total += n
                    require(total <= expected && total <= maxBytes) { "O WAV mudou durante a exportação." }
                    output.write(buffer, 0, n)
                }
                require(total == expected) { "WAV incompleto durante a exportação." }
                checkActive()
                output.flush()
            }
        }
        return total
    }
}
