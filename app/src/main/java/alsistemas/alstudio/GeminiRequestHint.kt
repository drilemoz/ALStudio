package alsistemas.alstudio

import org.json.JSONObject
import java.util.Locale

/** Somente categorias fixas. A mensagem de erro bruta nunca sai desta função. */
internal enum class GeminiRequestHint(val label: String) {
    LANGUAGE("Parâmetro de idioma"), MEDIA_REFERENCE("Referência de áudio"),
    MEDIA_FORMAT("Formato de áudio"), TRANSCRIPTION_CONFIG("Configuração da transcrição"),
    INVALID_ARGUMENT("Argumento inválido"), PERMISSION("Autorização"),
    QUOTA("Limite de uso"), UNAVAILABLE("Serviço indisponível"), OTHER("Motivo não classificado");

    companion object {
        fun from(body: JSONObject): GeminiRequestHint {
            val error = body.optJSONObject("error") ?: return OTHER
            val status = error.optString("status").uppercase(Locale.ROOT)
            val text = error.optString("message").lowercase(Locale.ROOT)
            return when {
                status == "PERMISSION_DENIED" || status == "UNAUTHENTICATED" -> PERMISSION
                status == "RESOURCE_EXHAUSTED" -> QUOTA
                status == "UNAVAILABLE" -> UNAVAILABLE
                "language_codes" in text || "language code" in text || "language_codes" in error.optJSONArray("details")?.toString().orEmpty() -> LANGUAGE
                "file_uri" in text || "file uri" in text || "audio.uri" in text || "file reference" in text -> MEDIA_REFERENCE
                "mime_type" in text || "mime type" in text || "audio format" in text -> MEDIA_FORMAT
                "transcription_config" in text || "diarization" in text || "timestamp_granularities" in text -> TRANSCRIPTION_CONFIG
                status == "INVALID_ARGUMENT" -> INVALID_ARGUMENT
                else -> OTHER
            }
        }
    }
}
