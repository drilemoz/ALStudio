package alsistemas.alstudio

import kotlin.math.abs

fun main() {
    var checks = 0
    fun near(a: Float, b: Float) { check(abs(a - b) < .0001f) { "$a != $b" }; checks++ }
    fun verify(value: Boolean) { check(value); checks++ }
    for ((width, height) in listOf(1080f to 1920f, 1920f to 1080f, 1080f to 1080f)) {
        val aspect = width / height
        val (w, h) = OverlayEditorLogic.dimensions(.3f, 3f, aspect)
        for (margin in listOf(0f, .02f, .04f, .06f, .10f)) {
            for (row in listOf(0, 2)) for (col in listOf(0, 2)) {
                val (x, y) = OverlayEditorLogic.quickPreset(row, col, w, h, aspect, margin)
                near(((if (col == 0) x else 1f-x)-w/2)*width/minOf(width,height), margin)
                near(((if (row == 0) y else 1f-y)-h/2)*height/minOf(width,height), margin)
            }
        }
        val moved = OverlayEditorLogic.nudge(.5f, .5f, w, h, aspect, 1, -1, .005f, false)
        near((moved.first-.5f)*width/minOf(width,height), .005f)
        near((.5f-moved.second)*height/minOf(width,height), .005f)
        val edge = OverlayEditorLogic.quickPreset(0, 0, w, h, aspect, 0f)
        verify(OverlayEditorLogic.nudge(edge.first, edge.second,w,h,aspect,-1,-1,.05f,false) == edge)
        val free = OverlayEditorLogic.nudge(edge.first, edge.second,w,h,aspect,-1,-1,.05f,true)
        verify(free.first < edge.first && free.second <= edge.second)
        verify(OverlayEditorLogic.nearestPreset(edge.first+.001f,edge.second+.001f,w,h,aspect,0f)==edge)
        verify(OverlayEditorLogic.nearestPreset(.5f,.5f,w,h,aspect,.04f)==(.5f to .5f))
    }
    near(OverlayEditorLogic.quickPreset(0,0,1.2f,.6f,1f,.1f).first,.5f)
    val a = PlacementItem("a",0,1000,0f,.5f,.4f,.3f)
    val b = PlacementItem("b",0,1000,.5f,.5f,.3f,.3f)
    verify(OverlayPlacement.collisions(listOf(a,b)).isNotEmpty())
    verify(OverlayPlacement.collisions(listOf(a.copy(freePosition=true),b)).isEmpty())
    verify(OverlayPlacement.collisions(listOf(a,b.copy(startMs=1000))).isEmpty())
    println("OK: $checks verificações de geometria, margens, passo, alinhamento e colisões")
}
