package alsistemas.uaicortes.music

import kotlin.math.roundToInt

object AcousticRules {
    const val TEXT = "text"
    const val AUDIO = "audio"
    const val MAX_SECONDS = 120
    const val MIN_SECONDS = 10
    fun validKey(value: String) = value.length in 1..200 && value.all { it in 'a'..'z' || it in 'A'..'Z' || it in '0'..'9' || it == '-' || it == '_' }
    fun seconds(milliseconds: Long): Int = (milliseconds / 1000.0).roundToInt().also { require(it in MIN_SECONDS..86400) { "Duração incompatível com reconhecimento acústico" } }
    fun score(value: Double): Int = if (value.isFinite()) (value.coerceIn(0.0, 1.0)*100).roundToInt() else 0
    fun validFingerprint(value: String) = value.length in 20..100000 && value.all { it.isLetterOrDigit() && it.code < 128 || it == '-' || it == '_' || it == '=' }
    fun mode(value: String) = if (value == AUDIO) AUDIO else TEXT
}
