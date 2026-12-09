package alsistemas.alstudio
fun main() {
    fun cue(id: Int, text: String = "fala $id", start: Long = id * 1000L,
        end: Long = start + 500) = NarrationSubtitleLine("$id", text, start, end)
    val source = (1..25).map { cue(it) }.reversed() + cue(26, " ") + cue(27, end = 99_000)
    val batches = SubtitleNarrationCenterPolicy.batches(source, 30_000)
    check(batches.map { it.lines.size } == listOf(12,12,1))
    check(batches.flatMap { it.lines }.map { it.id } == (1..25).map { it.toString() })
    check(batches.all { it.canImport })
    check(batches.first().startMs == 1000L && batches.first().endMs == 12500L)
    val long = SubtitleNarrationCenterPolicy.batches(listOf(cue(1,"a".repeat(3999)),cue(2,"b"),cue(3,"c".repeat(4001)),cue(4,"  oi  mundo  ")), 10000)
    check(long.map { it.lines.size } == listOf(1,1,1,1))
    check(long.map { it.canImport } == listOf(true,true,false,true))
    check(long[2].text.length == 4001 && long[3].text == "oi mundo")
    check(SubtitleNarrationCenterPolicy.batches(emptyList(), 1000).isEmpty())
    check(SubtitleNarrationCenterPolicy.batches(listOf(cue(1),cue(1)), 10000).single().lines.size == 1)
    for (route in listOf("narration", "narration_voices", "narration_script")) {
        check(EditorNavigation.restoreRoute(route, false, "home", "new") == "home")
        check(EditorNavigation.restoreRoute(route, true, "home", "new") == route)
        check(EditorNavigation.back("gemini_settings", route, "home") == route)
    }
    check(EditorNavigation.back("narration", "gemini_settings", "home") == "subtitles")
    check(EditorNavigation.back("narration_voices", "gemini_settings", "home") == "narration")
    check(EditorNavigation.back("narration_script", "gemini_settings", "home") == "narration")
    check(EditorNavigation.back("text_to_voice", "home", "home") == "voice_hub")
    println("OK: lotes locais, limites, ordenação, preservação de texto e rotas de narração")
}
