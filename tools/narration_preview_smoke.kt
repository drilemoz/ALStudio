package alsistemas.alstudio
fun main() {
    check(EditorNavigation.restoreRoute("narration_preview", true, "home", "new") == "narration_preview")
    check(EditorNavigation.restoreRoute("narration_preview", false, "home", "new") == "home")
    check(EditorNavigation.back("narration_preview", "narration_mode", "home", true) == "narration_mode")
    check(EditorNavigation.back("narration_preview", "home", "home", false) == "editor")
    val p = NarrationPreviewPolicy
    check(!p.near(7999L, 10000L, 1000L))
    check(p.near(8000L, 10000L, 1000L))
    check(p.active(10000L, 10000L, 1000L))
    check(p.active(10999L, 10000L, 1000L))
    check(!p.near(11000L, 10000L, 1000L))
    check(!p.near(0L, -1L, 1000L) && !p.near(0L, 0L, 0L))
    check(p.jump(500L, 60000L, false) == 0L)
    check(p.jump(55000L, 60000L, true) == 60000L)
    check(p.jump(30000L, 60000L, true) == 40000L)
    check(p.jump(Long.MAX_VALUE - 10, Long.MAX_VALUE, true) == Long.MAX_VALUE)
    val tracks = List(120) { it * 30_000L }
    for (at in 0L..3_600_000L step 500L) check(tracks.count { p.near(at, it, 29_000L) } <= 2)
    println("OK: navegação, limites dos saltos, janelas de áudio e 120 capítulos")
}
