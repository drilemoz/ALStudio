package alsistemas.alstudio

import java.time.Instant

internal enum class ChannelQueueAlert(val label: String) {
    UNCERTAIN("Envio não confirmado • confira no Studio"),
    TOO_LATE("Horário exige revisão • não há antecedência suficiente"),
    UPCOMING("Publicação próxima • falta enviar o vídeo"),
    INVALID("Horário inválido • revise o rascunho")
}

internal object ChannelAlertRules {
    fun queue(state: String, publishAt: String?, now: Instant): ChannelQueueAlert? {
        if (state == "uncertain") return ChannelQueueAlert.UNCERTAIN
        if (state != "pending" || publishAt == null) return null
        val time = runCatching { Instant.parse(publishAt) }.getOrNull() ?: return ChannelQueueAlert.INVALID
        return when {
            time.isBefore(now.plusSeconds(ChannelScheduleRules.MIN_LEAD_SECONDS)) -> ChannelQueueAlert.TOO_LATE
            !time.isAfter(now.plusSeconds(24 * 3600L)) -> ChannelQueueAlert.UPCOMING
            else -> null
        }
    }
    fun notifyFailure(previous: Boolean, optedIn: Boolean): Boolean = !previous && optedIn
}
