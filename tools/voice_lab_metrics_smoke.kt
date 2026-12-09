package alsistemas.alstudio

import java.util.Locale
fun main() {
    Locale.setDefault(Locale.US)
    check(VoiceLabMetrics(2.0, 6.0, 24000, 1, 100).speedLabel() == "3.00×")
    check(VoiceLabMetrics(4.0, 2.0, 24000, 1, 100).speedLabel() == "0.50×")
    check(VoiceLabMetrics(0.0, 2.0, 24000, 1, 100).speedLabel() == "—")
    check(VoiceLabMetrics(Double.NaN, 2.0, 24000, 1, 100).speedLabel() == "—")
    check(VoiceLabMetrics.clock(65000) == "1:05")
    check(VoiceLabMetrics.clock(-1) == "0:00")
    println("6 cenários de métricas aprovados")
}
