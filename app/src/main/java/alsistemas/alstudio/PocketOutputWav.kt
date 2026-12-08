package alsistemas.alstudio

import java.io.File
import java.io.RandomAccessFile
import kotlin.math.abs

/** Validate synthesized PCM16 WAV without decoding it into a full in-memory array. */
internal object PocketOutputWav {
    data class Info(val rate: Int, val channels: Int, val frames: Long) {
        val seconds: Double get() = frames.toDouble() / rate
    }

    fun inspect(file: File, maxBytes: Long, checkActive: () -> Unit = {}): Info = RandomAccessFile(file, "r").use { f ->
        fun tag() = ByteArray(4).also { f.readFully(it) }.toString(Charsets.US_ASCII)
        fun u16() = java.lang.Short.reverseBytes(f.readShort()).toInt() and 0xffff
        fun u32() = java.lang.Integer.reverseBytes(f.readInt()).toLong() and 0xffffffffL
        require(f.length() in 45..maxBytes && tag() == "RIFF") { "WAV inválido ou acima do limite." }
        require(u32() == f.length() - 8 && tag() == "WAVE") { "WAV truncado ou cabeçalho inválido." }
        var rate = 0; var channels = 0; var dataStart = -1L; var dataSize = 0L
        var formatSeen = false
        while (f.filePointer < f.length()) {
            checkActive()
            require(f.length() - f.filePointer >= 8) { "Cabeçalho WAV incompleto." }
            val type = tag(); val size = u32(); val pos = f.filePointer
            val padded = size + (size % 2)
            require(padded <= f.length() - pos) { "WAV truncado." }
            when (type) {
                "fmt " -> {
                    require(!formatSeen && size >= 16) { "Formato WAV inválido." }
                    formatSeen = true
                    val format = u16(); channels = u16(); val sampleRate = u32(); val byteRate = u32()
                    val align = u16(); val bits = u16()
                    require(format == 1 && channels in 1..2 && sampleRate in 8000..48000 && bits == 16 &&
                        align == channels * 2 && byteRate == sampleRate * align) { "Motor deve retornar WAV PCM16 mono ou estéreo (8–48 kHz)." }
                    rate = sampleRate.toInt()
                }
                "data" -> {
                    require(dataStart < 0) { "WAV com dados duplicados." }
                    dataStart = pos; dataSize = size
                }
            }
            f.seek(pos + padded)
        }
        require(formatSeen && dataStart >= 0 && dataSize > 0 && dataSize % (channels * 2) == 0L) { "WAV sem quadros PCM completos." }
        f.seek(dataStart)
        val buffer = ByteArray(16 * 1024)
        var remaining = dataSize
        var signal = false
        while (remaining > 0) {
            checkActive()
            val size = minOf(remaining, buffer.size.toLong()).toInt()
            f.readFully(buffer, 0, size)
            for (i in 0 until size step 2) {
                val sample = ((buffer[i].toInt() and 255) or (buffer[i + 1].toInt() shl 8)).toShort().toInt()
                if (abs(sample) > 32) signal = true
            }
            remaining -= size
        }
        require(signal) { "O motor retornou áudio silencioso." }
        Info(rate, channels, dataSize / (channels * 2))
    }
}
