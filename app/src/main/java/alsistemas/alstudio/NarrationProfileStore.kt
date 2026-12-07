package alsistemas.alstudio

import java.io.File
import java.util.Locale
import java.util.Properties

/** Only reusable settings: never a script, credential, audio path or timeline. */
internal data class NarrationProfile(val name: String, val voiceId: String, val voiceName: String,
    val model: String, val interpretation: String, val language: String, val documentary: DocumentaryOptions) {
    val key: String get() = name.trim().lowercase(Locale.ROOT)
}

internal class NarrationProfileStore(private val root: File) {
    private val target = File(root, "narration_profiles_v1.properties")
    companion object {
        const val MAX_PROFILES = 20
        const val MAX_NAME = 50
        private const val MAX_BYTES = 262144L
        private val lock = Any()
        fun valid(p: NarrationProfile): Boolean = p.name == p.name.trim() && p.name.length in 1..MAX_NAME &&
            p.name.none { it.isISOControl() } && p.voiceId.length in 1..150 && p.voiceId.none { it.isISOControl() } &&
            p.voiceId.isNotBlank() && p.voiceName.length <= 120 && p.voiceName.none { it.isISOControl() } &&
            p.model in GeminiModels.supported &&
            (p.interpretation == VoiceStudioPlan.AUTO || GeminiNarrationStyling.presets.any { it.label == p.interpretation }) &&
            p.language in GeminiSpeechLanguage.choices && p.documentary.instructions.length <= DocumentaryOptions.MAX_INSTRUCTIONS
    }

    /** null indicates unreadable or corrupt; never silently overwrite such a catalog. */
    fun load(): List<NarrationProfile>? = synchronized(lock) { read() }
    private fun read(): List<NarrationProfile>? {
        if (!target.exists()) return emptyList()
        if (!target.isFile || target.length() !in 1..MAX_BYTES) return null
        return runCatching {
            val props = Properties().apply { target.inputStream().use { load(it) } }
            require(props.getProperty("schema") == "1")
            val count = props.getProperty("count").toInt().also { require(it in 0..MAX_PROFILES) }
            List(count) { i ->
                fun field(k: String): String = requireNotNull(props.getProperty("$i.$k"))
                NarrationProfile(field("name"), field("voiceId"), field("voiceName"), field("model"),
                    field("interpretation"), field("language"), DocumentaryOptions(
                        DocumentaryStyle.valueOf(field("style")), DocumentaryPerson.valueOf(field("person")),
                        field("instructions"))).also { require(valid(it)) }
            }.also { require(it.map { p -> p.key }.distinct().size == count) }
        }.getOrNull()
    }

    fun save(profile: NarrationProfile, replace: NarrationProfile? = null): Boolean = synchronized(lock) {
        val all = read() ?: return@synchronized false
        if (!valid(profile)) return@synchronized false
        if (replace != null && (replace !in all || replace.key != profile.key)) return@synchronized false
        if (replace == null && (all.size >= MAX_PROFILES || all.any { it.key == profile.key })) return@synchronized false
        write((all.filterNot { it.key == profile.key } + profile).sortedBy { it.key })
    }

    fun delete(profile: NarrationProfile): Boolean = synchronized(lock) {
        val all = read() ?: return@synchronized false
        profile in all && write(all.filterNot { it == profile })
    }

    private fun write(all: List<NarrationProfile>): Boolean {
        val props = Properties().apply {
            setProperty("schema", "1"); setProperty("count", all.size.toString())
            all.forEachIndexed { i, p ->
                fun field(k: String, v: String) { setProperty("$i.$k", v) }
                field("name", p.name); field("voiceId", p.voiceId); field("voiceName", p.voiceName)
                field("model", p.model); field("interpretation", p.interpretation); field("language", p.language)
                field("style", p.documentary.style.name); field("person", p.documentary.person.name)
                field("instructions", p.documentary.instructions)
            }
        }
        val part = File(root, "${target.name}.part")
        return try {
            part.outputStream().use { props.store(it, "ALStudio narration profiles"); it.fd.sync() }
            part.length() <= MAX_BYTES && part.renameTo(target)
        } catch (_: Exception) { false } finally { part.delete() }
    }
}
