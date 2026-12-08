package alsistemas.alstudio
fun main() {
    var n = 0
    fun verify(ok: Boolean) { check(ok); n++ }
    verify(ChannelEvolutionRules.summarize(emptyList()) == null)
    val single = ChannelEvolutionRules.summarize(listOf(1L to 942665L))!!
    verify(single.count == 1 && !single.unchanged && single.lastChangeTime == null)
    val flat = ChannelEvolutionRules.summarize((1L..14L).map { it to 942665L })!!
    verify(flat.unchanged && flat.min == 942665L && flat.max == 942665L)
    verify(flat.lastTime == 14L && flat.firstTime == 1L && flat.lastChangeTime == null)
    val mixed = ChannelEvolutionRules.summarize(listOf(5L to 200L, 2L to 100L, 3L to 200L, 4L to 200L))!!
    verify(!mixed.unchanged && mixed.lastChangeTime == 3L && mixed.lastTime == 5L && mixed.last == 200L)
    val correction = ChannelEvolutionRules.summarize(listOf(1L to 400L, 2L to 350L, 3L to 350L))!!
    verify(correction.lastChangeTime == 2L && correction.min == 350L && correction.max == 400L)
    verify(!ChannelSyncRules.due(0, 100000L, null, null))
    verify(ChannelSyncRules.due(60, 100000L, null, null))
    verify(!ChannelSyncRules.due(60, 100000L, null, 99999L))
    verify(!ChannelSyncRules.manualDue(100000L, null, 99999L))
    verify(ChannelSyncRules.manualDue(100000L, null, 40000L))
    println("OK: $n verificações de evolução e intervalo")
}
