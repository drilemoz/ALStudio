package alsistemas.alstudio

import org.junit.Assert.assertEquals
import org.junit.Test

class PocketVoiceBatchTest {
    @Test fun onlyPendingExplicitOfflineVoicesInTimeOrder() {
        val pt = VoiceCloneProfile("pt", "Mineiro", VoiceClonePolicy.POCKET_PT, 0, "pack::voice")
        val local = VoiceCloneProfile("en", "Other", VoiceClonePolicy.POCKET, 0)
        val remote = VoiceCloneProfile("remote", "Remote", VoiceClonePolicy.COQUI, 0)
        fun cue(id: String, start: Long, speaker: String? = null) =
            SubtitleCue(id = id, text = "Olá", startMs = start, endMs = start + 100, speakerId = speaker)
        val first = cue("first", 0, "s")
        val second = cue("second", 200)
        val existing = cue("existing", 400, "s")
        val original = cue("original", 600, "s")
        val remoteCue = cue("remote", 800)
        val missing = cue("missing", 1000)
        val project = VideoProject(
            clips = listOf(Clip(uri = "content://fixture", title = "video", sourceDurationMs = 2000)),
            subtitles = listOf(second, first, existing, original, remoteCue, missing),
            subtitleSpeakers = listOf(SubtitleSpeaker("s", "Personagem", 0)),
            voiceIaVoices = VoiceIaVoiceAssignments(speakerCloneProfiles = mapOf("s" to "pt"),
                cueCloneProfiles = mapOf("second" to "en", "remote" to "remote")),
            audioTracks = listOf(AudioTrack(uri = "file:///existing.wav", title = "existing", startMs = 400,
                durationMs = 100, kind = VoiceIaPolicy.KIND, subtitleId = "existing")),
            originalVoiceCues = setOf("original"))
        assertEquals(listOf("first" to "pt", "second" to "en"),
            PocketVoiceBatch.pending(project, listOf(pt, local, remote)).map { it.cue.id to it.profile.id })
    }
}
