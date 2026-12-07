package alsistemas.alstudio

import java.io.File
import java.security.MessageDigest
import java.util.Properties

/** Plano local, independente dos limites de cada solicitação TTS. */
internal object NarrationChapters {
    const val MAX_SOURCE = 120_000
    const val TARGET = 2000
    const val MAX_CHAPTERS = 120
    private val filename = Regex("voz_[0-9]{8}_[0-9]{6}_[a-f0-9-]{36}\\.wav")
    data class Chapter(val text: String, val audioName: String = "")
    fun validText(text: String) = text.isNotBlank() && text.length <= StandaloneVoiceTextPolicy.MAX_CHARS
    fun validAudio(name: String) = name.isEmpty() || filename.matches(name)
    fun valid(plan: List<Chapter>) = plan.size in 1..MAX_CHAPTERS &&
        plan.all { validText(it.text) && validAudio(it.audioName) } && plan.sumOf { it.text.length } <= MAX_SOURCE

    /** Prefere parágrafos, finais de frase e espaços; não corta pares UTF-16. */
    fun split(source: String): List<Chapter> {
        require(source.length <= MAX_SOURCE) { "O roteiro excede 120.000 caracteres." }
        if (source.isBlank()) return emptyList()
        val result = mutableListOf<Chapter>()
        var start = 0
        while (start < source.length) {
            while (start < source.length && source[start].isWhitespace()) start++
            if (start == source.length) break
            var end = minOf(start + TARGET, source.length)
            if (end < source.length) {
                val low = start + TARGET / 2
                val paragraph = (end downTo low).firstOrNull { source[it-1] == '\n' && source[it] == '\n' }
                val sentence = (end downTo low).firstOrNull { source[it-1] in ".!?…" && source[it].isWhitespace() }
                val space = (end downTo low).firstOrNull { source[it].isWhitespace() }
                end = paragraph ?: sentence ?: space ?: end
                if (Character.isHighSurrogate(source[end-1]) && Character.isLowSurrogate(source[end])) end--
            }
            result += Chapter(source.substring(start, end).trim())
            start = end
        }
        require(valid(result)) { "Plano de capítulos acima do limite." }
        return result
    }

    fun edit(plan: List<Chapter>, index: Int, text: String, audioName: String? = null): List<Chapter>? {
        if (index !in plan.indices || !validText(text) || (audioName != null && !validAudio(audioName))) return null
        val old = plan[index]
        val updated = Chapter(text, audioName ?: if (old.text == text) old.audioName else "")
        return plan.mapIndexed { i, chapter -> if (i == index) updated else chapter }.takeIf(::valid)
    }
}

/** Um plano por escopo; gravação atômica, sem duplicar os WAVs. */
internal class NarrationChapterStore(root: File, scope: String) {
    private val key = MessageDigest.getInstance("SHA-256").digest(scope.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
    private val target = File(root, "narration_chapters_$key.properties")
    fun exists() = target.isFile
    companion object { private val lock = Any() }
    /** Não sobrescreve plano desconhecido ou ilegível durante uma geração. */
    fun checkpoint(expected: List<NarrationChapters.Chapter>, next: List<NarrationChapters.Chapter>): Boolean = synchronized(lock) {
        val saved = load()
        if (target.exists() && (saved == null || (saved != expected && saved != next))) false
        else save(next)
    }
    fun save(plan: List<NarrationChapters.Chapter>): Boolean = synchronized(lock) { saveLocked(plan) }
    private fun saveLocked(plan: List<NarrationChapters.Chapter>): Boolean {
        if (!NarrationChapters.valid(plan)) return false
        return runCatching {
            val p = Properties().apply {
                setProperty("schema", "1"); setProperty("count", plan.size.toString())
                plan.forEachIndexed { i, item ->
                    setProperty("text.$i", item.text); setProperty("audio.$i", item.audioName)
                }
            }
            val part = File.createTempFile("chapters-", ".part", target.parentFile!!)
            try {
                part.outputStream().use { p.store(it, "ALStudio local chapters"); it.fd.sync() }
                part.renameTo(target)
            } finally { part.delete() }
        }.getOrDefault(false)
    }
    fun load(): List<NarrationChapters.Chapter>? = runCatching {
        if (!target.isFile || target.length() !in 1..1_500_000) return null
        val p = Properties().apply { target.inputStream().use { load(it) } }
        if (p.getProperty("schema") != "1") return null
        val count = p.getProperty("count")?.toIntOrNull() ?: return null
        if (count !in 1..NarrationChapters.MAX_CHAPTERS) return null
        List(count) { i -> NarrationChapters.Chapter(p.getProperty("text.$i") ?: return null,
            p.getProperty("audio.$i", "")) }.takeIf(NarrationChapters::valid)
    }.getOrNull()
}
