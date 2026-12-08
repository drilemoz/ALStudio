package alsistemas.alstudio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

/** Apenas falas pendentes com vínculo explícito a uma voz offline autorizada. */
internal object PocketVoiceBatch {
    const val LIMIT = 10
    data class Item(val cue: SubtitleCue, val profile: VoiceCloneProfile)

    fun pending(project: VideoProject, profiles: List<VoiceCloneProfile>): List<Item> {
        val byId = profiles.associateBy { it.id }
        val existing = project.audioTracks.filter { it.kind == VoiceIaPolicy.KIND }.mapNotNull { it.subtitleId }.toSet()
        val speakers = project.subtitleSpeakers.map { it.id }.toSet()
        return project.subtitles.sortedBy { it.startMs }.distinctBy { it.id }.mapNotNull { cue ->
            if (cue.id in existing || cue.id in project.originalVoiceCues ||
                cue.text.isBlank() || cue.text.length > 400 || cue.startMs < 0 ||
                cue.endMs <= cue.startMs || cue.endMs > project.durationMs) return@mapNotNull null
            val speakerId = cue.speakerId
            val voiceId = if (speakerId != null && speakerId in speakers) project.voiceIaVoices.speakerCloneProfiles[speakerId]
                else project.voiceIaVoices.cueCloneProfiles[cue.id]
            val profile = byId[voiceId] ?: return@mapNotNull null
            if (profile.engine != VoiceClonePolicy.POCKET && profile.engine != VoiceClonePolicy.POCKET_PT) return@mapNotNull null
            if (profile.engine == VoiceClonePolicy.POCKET_PT &&
                !VoiceClonePolicy.validCompanionVoice(profile.companionVoice.orEmpty())) return@mapNotNull null
            Item(cue, profile)
        }
    }

    /** Serial, no fallback; all new WAVs are discarded unless a single project save succeeds. */
    suspend fun generate(context: Context, initial: VideoProject, items: List<Item>,
        current: () -> VideoProject, onSave: (VideoProject) -> Boolean,
        progress: (Int, Int, String) -> Unit) {
        require(items.isNotEmpty() && items.size <= LIMIT)
        val outputs = mutableListOf<File>()
        var committed = false
        var revised = initial
        try {
            for ((index, item) in items.withIndex()) {
                currentCoroutineContext().ensureActive()
                require(current() == initial) { "Projeto alterado durante o lote." }
                PocketVoiceLocal.requireMemory(context)
                progress(index, items.size, item.profile.name)
                val file = when (item.profile.engine) {
                    VoiceClonePolicy.POCKET -> PocketVoiceLocal.synthesize(context, item.profile, item.cue.text)
                    VoiceClonePolicy.POCKET_PT -> PocketPortugueseBridge.synthesize(context,
                        requireNotNull(item.profile.companionVoice), item.cue.text)
                    else -> error("Lote aceita somente motores offline.")
                }
                outputs.add(file)
                val audio = withContext(Dispatchers.IO) {
                    VoiceCloneAudio.prepare(file, revised, item.cue, item.profile)
                }
                require(revised.audioTracks.none { it.kind == VoiceIaPolicy.KIND &&
                    it.startMs < audio.startMs + audio.durationMs &&
                    audio.startMs < it.startMs + it.durationMs }) {
                    "Fala ${index + 1} sobrepõe outra voz. Ajuste o texto ou gere individualmente."
                }
                revised = revised.copy(
                    clips = GeneratedVoiceMix.lowerOriginal(revised.clips, audio.startMs, audio.durationMs),
                    audioTracks = revised.audioTracks + audio)
                progress(index + 1, items.size, item.profile.name)
            }
            currentCoroutineContext().ensureActive()
            require(current() == initial) { "Projeto alterado durante o lote." }
            check(onSave(revised)) { "Falha ao salvar o lote." }
            committed = true
        } finally {
            if (!committed) outputs.forEach { it.delete() }
        }
    }
}
