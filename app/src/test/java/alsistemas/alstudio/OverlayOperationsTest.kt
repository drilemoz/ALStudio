package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class OverlayOperationsTest {
    private val video = Clip(id="video", uri="video", title="Vídeo", sourceDurationMs=15000)
    private fun p(overlay: List<Overlay> = emptyList()) = VideoProject(clips=listOf(video), overlays=overlay)

    @Test fun insertAtCursorThenSequentialAndRequiresConfirmationWhenFullTime() {
        val first = OverlayOperations.insert(p(), "image", true, 5000L, "", false, 2500L)
            as OverlayInsertion.Proposed
        assertEquals(2500L, first.requested.single().startAtMs)
        val second = OverlayOperations.insert(p(first.requested), "next", true, 5000L, "", false, 0L)
            as OverlayInsertion.Proposed
        assertEquals(7500L, second.requested.last().startAtMs)
        val full = p(listOf(Overlay("video2", false, 15000, startAtMs=0)))
        assertEquals(OverlayInsertion.ConfirmSequential,
            OverlayOperations.insert(full, "next", true, 5000L, "", false, 0))
        assertTrue(OverlayOperations.insert(full, "next", true, 5000L, "", false, 0, true) is OverlayInsertion.Proposed)
    }

    @Test fun newPipUsesTwentyPercentAndOnePercentInsetInRealCanvas() {
        for (canvas in listOf(9f/16f, 16f/9f, 1f)) {
            for (asset in listOf(.5f, 1f, 3f)) {
                val project = p()
                val insertion = OverlayOperations.insert(project, "logo", true, 5000, "", false, 0,
                    canvasAspect = canvas, overlayAspect = asset) as OverlayInsertion.Proposed
                val layer = insertion.requested.single()
                val (w, h) = OverlayEditorLogic.dimensions(layer.scale, asset, canvas)
                val (mx, my) = OverlayEditorLogic.shortSideFractions(.01f, canvas)
                assertEquals(.20f, layer.scale, .0001f)
                assertEquals(mx, 1f - layer.x - w / 2f, .0001f)
                assertEquals(my, layer.y - h / 2f, .0001f)
                val result = OverlayOperations.apply(project, insertion.requested, layer.id, canvas, { asset })
                    as OverlayUpdate.Applied
                assertEquals(layer, result.project.overlays.single())
            }
        }
    }

    @Test fun customGlobalPresetFitsAllOrientationsAndPreservesReplacementGeometry() {
        val defaults = PipDefaults(sizePercent = 35, row = 2, column = 0, marginPercent = 4)
        for (canvas in listOf(9f / 16f, 16f / 9f, 1f)) {
            for (asset in listOf(.5f, 1f, 3f)) {
                val created = OverlayOperations.insert(p(), "logo", true, 5000, "", false, 0,
                    canvasAspect = canvas, overlayAspect = asset, defaults = defaults) as OverlayInsertion.Proposed
                val layer = created.requested.single()
                val (w, h) = OverlayEditorLogic.dimensions(layer.scale, asset, canvas)
                val (mx, my) = OverlayEditorLogic.shortSideFractions(.04f, canvas)
                assertEquals(.35f, layer.scale, .0001f)
                assertEquals(mx, layer.x - w / 2f, .0001f)
                assertEquals(my, 1f - layer.y - h / 2f, .0001f)
                val replaced = OverlayOperations.insert(p(listOf(layer)), "new", true, 5000,
                    layer.id, true, 0, canvasAspect = canvas, overlayAspect = asset,
                    defaults = PipDefaults()) as OverlayInsertion.Proposed
                assertEquals(layer.copy(uri = "new"), replaced.requested.single())
            }
        }
    }

    @Test fun globalPresetClampsInvalidValuesAndAllNinePositionsFit() {
        assertEquals(PipDefaults(5, 0, 2, 10), PipDefaults(0, -1, 9, 999).normalized())
        for (r in 0..2) for (c in 0..2) {
            val preset = PipDefaults(100, r, c, 10)
            val (w, h) = OverlayEditorLogic.dimensions(preset.scale, 4f / 3f, 9f / 16f)
            val (x, y) = preset.position(4f / 3f, 9f / 16f)
            assertTrue(x - w / 2f >= -.0001f && x + w / 2f <= 1.0001f)
            assertTrue(y - h / 2f >= -.0001f && y + h / 2f <= 1.0001f)
        }
    }

    @Test fun replacementMaintainsIdAndBlocksFifthPip() {
        val layers = (1..4).map { Overlay(uri="img$it", isImage=true, durationMs=2000, id="pip$it") }
        val project = p(layers)
        assertEquals(OverlayInsertion.LimitReached,
            OverlayOperations.insert(project, "new", true, 5000, "", false, 0))
        val replace = OverlayOperations.insert(project, "updated", true, 5000, "pip2", true, 0)
            as OverlayInsertion.Proposed
        assertEquals(4, replace.requested.size)
        assertEquals("updated", replace.requested[1].uri)
        assertEquals("pip2", replace.selectedId)
        assertEquals(layers[1].scale, replace.requested[1].scale)
        assertEquals(layers[1].x, replace.requested[1].x)
        assertEquals(layers[1].y, replace.requested[1].y)
        assertEquals(OverlayInsertion.LimitReached,
            OverlayOperations.insert(project, "updated", true, 5000, "nonexistent", true, 0))
    }

    @Test fun collisionRequiresApprovalAndKeepsItAfterConfirmation() {
        val layers = listOf(
            Overlay(uri="a", isImage=true, durationMs=4000, startAtMs=0, x=.5f,y=.5f,id="a"),
            Overlay(uri="b", isImage=true, durationMs=4000, startAtMs=0, x=.5f,y=.5f,id="b"))
        val project=p(layers)
        val request = OverlayOperations.apply(project, layers, "b", 16f/9f, {16f/9f})
        assertTrue(request is OverlayUpdate.Confirm)
        assertEquals(setOf("a" to "b"), (request as OverlayUpdate.Confirm).conflicts)
        val accepted = OverlayOperations.apply(project, layers, "b", 16f/9f, {16f/9f}, "keep")
            as OverlayUpdate.Applied
        assertTrue("a" in accepted.project.overlays.last().overlapWith)
        assertEquals(emptyList<String>(), project.overlays.last().overlapWith)
    }

    @Test fun removalReturnsNewSelectionWithoutChangingOriginal() {
        val layers = listOf(Overlay("x",true,1000,id="one"), Overlay("y",true,1000,id="two"))
        val (changed, selected) = OverlayOperations.remove(p(layers), "one")
        assertEquals("two", selected)
        assertEquals(listOf("two"), changed.overlays.map { it.id })
        assertEquals(2, layers.size)
    }
}
