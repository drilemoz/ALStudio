package alsistemas.alstudio
import java.time.Instant
import java.time.ZoneId
fun main() {
    val zone = ZoneId.of("America/Sao_Paulo")
    val now = Instant.parse("2026-12-08T12:00:00Z")
    val target = ChannelScheduleRules.parse("08/12/2026 11:00", zone)
    check(target == "2026-12-08T14:00:00Z")
    check(ChannelScheduleRules.label(target!!, zone) == "08/12/2026 11:00")
    check(ChannelScheduleRules.valid(target, "private", now))
    check(!ChannelScheduleRules.valid(target, "public", now))
    check(!ChannelScheduleRules.valid(target, "unlisted", now))
    check(!ChannelScheduleRules.valid("2026-12-08T12:59:59Z", "private", now))
    check(ChannelScheduleRules.valid("2026-12-08T13:00:00Z", "private", now))
    check(!ChannelScheduleRules.valid("invalid", "private", now))
    check(ChannelScheduleRules.valid(null, "public", now))
    check(ChannelScheduleRules.parse("31/02/2027 10:00", zone) == null)
    check(ChannelScheduleRules.parse("08/12/2026 24:00", zone) == null)
    check(ChannelScheduleRules.parse("08/03/2026 02:30", ZoneId.of("America/New_York")) == null)
    check(ChannelScheduleRules.parse("01/11/2026 01:30", ZoneId.of("America/New_York")) == null)
    check(ChannelScheduleRules.confirmed(target, "2026-12-08T14:00:00.000Z"))
    check(!ChannelScheduleRules.confirmed(target, null))
    check(!ChannelScheduleRules.confirmed(target, "2026-12-08T15:00:00Z"))
    println("OK: 16 verificações de horário e confirmação")
}
