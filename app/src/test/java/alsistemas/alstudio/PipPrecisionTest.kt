package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class PipPrecisionTest {
    @Test fun zeroMarginTouchesEveryCornerWithoutCuttingLogo() {
        for (aspect in listOf(9f/16f, 16f/9f)) {
            val (w,h) = OverlayEditorLogic.dimensions(.4f, 3f, aspect)
            val a = OverlayEditorLogic.quickPreset(0,0,w,h,aspect,0f)
            val b = OverlayEditorLogic.quickPreset(2,2,w,h,aspect,0f)
            assertEquals(0f,a.first-w/2,.0001f)
            assertEquals(0f,a.second-h/2,.0001f)
            assertEquals(1f,b.first+w/2,.0001f)
            assertEquals(1f,b.second+h/2,.0001f)
        }
    }
    @Test fun nudgeUsesPhysicalDistanceAndRespectsMode() {
        val a = OverlayEditorLogic.nudge(.5f,.5f,.2f,.2f,2f,1,-1,.01f,false)
        assertEquals(.505f,a.first,.0001f)
        assertEquals(.49f,a.second,.0001f)
        assertEquals(.1f,OverlayEditorLogic.nudge(.1f,.5f,.2f,.2f,1f,-1,0,.01f,false).first,.0001f)
        assertEquals(.09f,OverlayEditorLogic.nudge(.1f,.5f,.2f,.2f,1f,-1,0,.01f,true).first,.0001f)
    }
    @Test fun nearestAlignmentAndLargeLayerRespectCanvas() {
        assertEquals(OverlayEditorLogic.quickPreset(2,2,.2f,.2f,1f,.02f),
            OverlayEditorLogic.nearestPreset(.9f,.9f,.2f,.2f,1f,.02f))
        assertEquals(.5f,OverlayEditorLogic.quickPreset(0,0,1.1f,.3f,1f,0f).first,.0001f)
    }
    @Test fun collisionUsesEffectiveCenterNotHiddenLegacyCoordinate() {
        val a=PlacementItem("a",0,1000,0f,.5f,.4f,.3f)
        val b=PlacementItem("b",0,1000,.5f,.5f,.3f,.3f)
        assertTrue(OverlayPlacement.collisions(listOf(a,b)).isNotEmpty())
        assertTrue(OverlayPlacement.collisions(listOf(a.copy(freePosition=true),b)).isEmpty())
    }
}
