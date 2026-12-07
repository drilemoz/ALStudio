package alsistemas.alstudio

fun main() {
    for (route in listOf("editor", "audio", "subtitles", "narration", "narration_voices", "narration_script", "export")) {
        check(EditorNavigation.back(route, "home", "home", true) == "narration_mode")
        check(EditorNavigation.back(route, "home", "home", false) != "narration_mode")
    }
    check(EditorNavigation.back("narration_mode", "home", "home", true) == "home")
    check(EditorNavigation.back("narration_projects", "home", "home") == "home")
    check(EditorNavigation.restoreRoute("narration_mode", false, "home", "new") == "home")
    check(EditorNavigation.restoreRoute("narration_mode", true, "home", "new") == "narration_mode")
    check(EditorNavigation.restoreRoute("narration_projects", false, "home", "new") == "narration_projects")
    check(EditorNavigation.restoreRoute("media", false, "narration_projects", "new") == "media")
    check(EditorNavigation.back("media", "home", "narration_projects") == "narration_projects")
    check(EditorNavigation.back("gemini_settings", "narration_script", "home", true) == "narration_script")
    check(EditorNavigation.back("autosubtitle", "subtitles", "home", true) == "subtitles")
    check(EditorNavigation.back("trim", "editor", "home", true) == "editor")
    println("OK: rotas, importação, retorno, configurações e editor tradicional")
}
