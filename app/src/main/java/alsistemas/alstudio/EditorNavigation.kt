package alsistemas.alstudio

/** Rotas e regras de recuperação em um único lugar para todas as ferramentas. */
internal object EditorNavigation {
    private val routes = setOf(
        "home", "narration_projects", "quick_split", "quick_audio", "edit_audio", "projects", "statistics", "api_center", "settings", "gemini_settings", "polly_settings", "elevenlabs_settings", "voice_center", "voice_studio", "text_to_voice", "voice_hub", "general", "pip_defaults", "backup_settings", "ending_defaults", "appearance", "about", "whats_new", "diagnostics", "speech_model",
        "editor", "media_repair", "media", "pip", "audio", "voices", "clip_audio", "trim", "transition", "subtitles",
        "watermark", "publication", "export", "autosubtitle", "narration", "narration_voices", "narration_script", "narration_mode", "narration_preview"
    )
    private val projectRoutes = setOf(
        "editor", "media_repair", "pip", "audio", "voices", "clip_audio", "trim", "transition", "subtitles", "watermark",
        "publication", "export", "autosubtitle", "narration", "narration_voices", "narration_script", "narration_mode", "narration_preview"
    )

    private val mediaActions = setOf("new", "append", "image_insert", "audio_extract", "add", "replace")

    fun knownRoute(value: String): String = value.takeIf { it in routes } ?: "home"

    fun restoreRoute(route: String, hasProject: Boolean, mediaOrigin: String, mediaAction: String): String {
        val validRoute = knownRoute(route)
        if (!hasProject && validRoute in projectRoutes) return "home"
        if (validRoute == "media") {
            if (mediaAction !in mediaActions || knownRoute(mediaOrigin) != mediaOrigin) return "home"
            if (!hasProject && mediaAction != "new") return "home"
        }
        return validRoute
    }

    fun back(route: String, previous: String, mediaOrigin: String, narrationMode: Boolean = false): String {
        if (route == "narration_preview") return if (narrationMode) "narration_mode" else "editor"
        if (narrationMode && route in setOf("editor", "audio", "subtitles", "narration", "narration_voices", "narration_script", "export")) return "narration_mode"
        return when (route) {
        "narration_mode", "narration_projects", "editor", "home", "quick_split", "quick_audio", "edit_audio", "projects", "statistics" -> "home"
        "api_center" -> "settings"
        "settings" -> if (previous == "audio" || previous == "voices") previous else "home"
        "media" -> knownRoute(mediaOrigin)
        "voice_hub" -> "home"
        "voice_center", "voice_studio" -> when (previous) {
            "settings", "voice_hub" -> previous
            else -> "home"
        }
        "text_to_voice" -> "voice_hub"
        "gemini_settings" -> if (previous == "audio" || previous == "voices" || previous == "api_center" || previous == "voice_hub" || previous == "text_to_voice" || previous == "narration" ||
            previous == "narration_voices" || previous == "narration_script" || previous == "statistics") previous else "settings"
        "polly_settings", "elevenlabs_settings" -> "api_center"
        "general", "pip_defaults", "backup_settings", "ending_defaults", "appearance", "about", "diagnostics" -> "settings"
        "whats_new" -> if (previous == "settings" || previous == "about") previous else "home"
        "speech_model" -> if (previous == "autosubtitle") "autosubtitle" else "settings"
        "media_repair", "pip", "audio", "voices", "clip_audio", "trim", "transition", "subtitles", "watermark", "publication", "export" -> "editor"
        "autosubtitle" -> "subtitles"
        "narration" -> "subtitles"
        "narration_voices", "narration_script" -> "narration"
        else -> knownRoute(previous)
        }
    }
}
