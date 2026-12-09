package alsistemas.alstudio
fun main() {
    fun back(route: String, previous: String) = EditorNavigation.back(route, previous, "home")
    check(EditorNavigation.restoreRoute("voice_hub", false, "home", "new") == "voice_hub")
    check(back("voice_hub", "voice_studio") == "home")
    check(back("voice_center", "voice_hub") == "voice_hub")
    check(back("voice_studio", "voice_hub") == "voice_hub")
    check(back("voice_studio", "settings") == "settings")
    check(back("voice_center", "home") == "home")
    check(back("text_to_voice", "voice_hub") == "voice_hub")
    check(back("gemini_settings", "voice_hub") == "voice_hub")
    check(back("gemini_settings", "text_to_voice") == "text_to_voice")
    check(back("text_to_voice", "text_to_voice") == "voice_hub")
    println("OK: 10 cenários de navegação da Central de voz")
}
