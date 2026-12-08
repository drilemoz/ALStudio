package alsistemas.alstudio
import java.time.Instant
fun main() {
    val now = Instant.parse("2026-12-08T18:00:00Z")
    var count = 0
    fun verify(value: Boolean) { check(value); count++ }
    fun issue(state: String, seconds: Long?) = ChannelAlertRules.queue(state, seconds?.let { now.plusSeconds(it).toString() }, now)
    verify(issue("uncertain", null) == ChannelQueueAlert.UNCERTAIN)
    verify(issue("uncertain", 100000) == ChannelQueueAlert.UNCERTAIN)
    verify(issue("accepted", -1) == null)
    verify(issue("pending", null) == null)
    verify(issue("pending", -1) == ChannelQueueAlert.TOO_LATE)
    verify(issue("pending", 0) == ChannelQueueAlert.TOO_LATE)
    verify(issue("pending", 3599) == ChannelQueueAlert.TOO_LATE)
    verify(issue("pending", 3600) == ChannelQueueAlert.UPCOMING)
    verify(issue("pending", 86400) == ChannelQueueAlert.UPCOMING)
    verify(issue("pending", 86401) == null)
    verify(ChannelAlertRules.queue("pending", "bad", now) == ChannelQueueAlert.INVALID)
    verify(ChannelAlertRules.notifyFailure(false, true))
    verify(!ChannelAlertRules.notifyFailure(true, true))
    verify(!ChannelAlertRules.notifyFailure(false, false))
    verify(!ChannelAlertRules.notifyFailure(true, false))
    println("OK: $count verificações de alertas")
}
