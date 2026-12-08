package alsistemas.alstudio

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

internal object ChannelScheduleRules {
    private val format = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT)
    const val MIN_LEAD_SECONDS = 3600L
    fun parse(text: String, zone: ZoneId): String? = runCatching {
        val local = LocalDateTime.parse(text.trim(), format)
        val offsets = zone.rules.getValidOffsets(local)
        require(offsets.size == 1) // reject ambiguous/nonexistent local times
        local.toInstant(offsets.single()).toString()
    }.getOrNull()
    fun label(value: String, zone: ZoneId): String = runCatching { format.format(Instant.parse(value).atZone(zone)) }.getOrDefault(value)
    fun valid(value: String?, visibility: String, now: Instant = Instant.now()): Boolean = value == null ||
        (visibility == "private" && runCatching { !Instant.parse(value).isBefore(now.plusSeconds(MIN_LEAD_SECONDS)) }.getOrDefault(false))
    fun confirmed(expected: String?, actual: String?): Boolean = expected != null && actual != null &&
        runCatching { Instant.parse(expected) == Instant.parse(actual) }.getOrDefault(false)
}
