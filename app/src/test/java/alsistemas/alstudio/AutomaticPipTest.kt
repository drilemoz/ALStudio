package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class AutomaticPipTest {
    private val clip = Clip(uri="video", title="Vídeo", sourceDurationMs=8000L)
    private val logo = PipDefaults(logoId = "a".repeat(64)+".png", automatic = true, opacityPercent = 75)
    @Test fun attachesOnlyNewProjectAndTracksDuration() {
        val base = VideoProject(clips=listOf(clip))
        assertTrue(AutomaticPip.add(base,"logo",PipDefaults(),1f,1f).overlays.isEmpty())
        val added = AutomaticPip.add(base,"logo",logo,9f/16f,1f)
        val layer = added.overlays.single()
        assertEquals(8000L,layer.durationMs)
        assertEquals(0L,layer.startAtMs)
        assertTrue(layer.followProjectDuration)
        assertEquals(.75f,layer.opacity,.001f)
        assertEquals(added,AutomaticPip.add(added,"other",logo,1f,1f))
        val extended=AutomaticPip.follow(added.copy(clips=listOf(clip,clip.copy(id="next"))))
        assertEquals(16000L,extended.overlays.single().durationMs)
        val reduced=AutomaticPip.follow(extended.copy(clips=listOf(clip)))
        assertEquals(8000L,reduced.overlays.single().durationMs)
        val detached=extended.copy(overlays=listOf(layer.copy(followProjectDuration=false)))
        assertEquals(detached,AutomaticPip.follow(detached))
        assertTrue(AutomaticPip.follow(extended.copy(overlays=emptyList())).overlays.isEmpty())
    }
}
