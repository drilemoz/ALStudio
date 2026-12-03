package alsistemas.uaicortes.music

/** Reported stream properties, not measured perceptual quality. */
data class AudioProfile(val codec: String, val bitrate: Int?, val sampleRate: Int?, val channels: Int?) {
    val lossless: Boolean get() = codec in setOf("audio/flac", "audio/alac", "audio/raw")
    val lossy: Boolean get() = codec in setOf("audio/mpeg", "audio/mp4a-latm", "audio/opus", "audio/vorbis", "audio/ac3", "audio/eac3")
}
data class DuplicateQualityEntry(
    val id: String, val album: String, val year: String, val duration: Long,
    val size: Long, val tags: Int, val cover: Boolean?, val audio: AudioProfile?
)
data class DuplicatePreference(val id: String, val reason: String)

object DuplicateQualityRules {
    fun tagCount(vararg fields: String): Int = fields.count { it.isNotBlank() }

    fun preference(kind: DuplicateKind, entries: List<DuplicateQualityEntry>): DuplicatePreference? {
        val rows = entries.distinctBy { it.id }
        if (rows.size < 2) return null
        // An identical file/payload needs no bitrate comparison. Prefer complete metadata only.
        if (kind != DuplicateKind.POSSIBLE) {
            val best = rows.maxOf { it.tags }
            val leaders = rows.filter { it.tags == best }
            // Unknown cover information must not be treated as absence.
            val winner = leaders.singleOrNull() ?: leaders.singleOrNull { it.cover == true }
                ?.takeIf { leaders.all { row -> row.cover != null } }
            return winner?.let { DuplicatePreference(it.id, "Metadados mais completos entre arquivos com conteúdo coincidente") }
        }
        // Suspected matches can be distinct recordings or editions. No recommendation across known conflicting albums/years.
        if (rows.map { DuplicateRules.normalized(it.album) }.filter { it.isNotEmpty() }.distinct().size > 1 ||
            rows.map { it.year.trim() }.filter { it.isNotEmpty() }.distinct().size > 1) return null
        if (rows.any { it.duration <= 0 } || rows.maxOf { it.duration } - rows.minOf { it.duration } > 1000L) return null
        val profiles = rows.map { it.audio ?: return null }
        if (profiles.any { it.sampleRate == null || it.channels == null || it.sampleRate <= 0 || it.channels <= 0 } ||
            profiles.map { it.sampleRate to it.channels }.distinct().size != 1) return null
        val lossless = rows.filter { it.audio?.lossless == true }
        if (lossless.size == 1 && profiles.all { it.lossless || it.lossy }) {
            return DuplicatePreference(lossless.single().id, "Formato sem perdas; confirme a gravação e a origem (pode ser uma conversão)")
        }
        if (profiles.any { !it.lossy || it.bitrate == null || it.bitrate <= 0 } || profiles.map { it.codec }.distinct().size != 1) return null
        val highest = profiles.maxOf { it.bitrate!! }
        val best = rows.filter { it.audio?.bitrate == highest }.singleOrNull() ?: return null
        return DuplicatePreference(best.id, "Maior bitrate informado no mesmo codec; não comprova qualidade sonora")
    }

    fun codecLabel(codec: String): String = when(codec) {
        "audio/mpeg" -> "MP3 (MPEG áudio)"
        "audio/mp4a-latm" -> "AAC"
        "audio/flac" -> "FLAC"
        "audio/alac" -> "ALAC"
        "audio/raw" -> "PCM"
        "audio/opus" -> "Opus"
        "audio/vorbis" -> "Vorbis"
        else -> codec.removePrefix("audio/")
    }
}
