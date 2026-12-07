package alsistemas.alstudio

fun main() {
    val start = NarrationGuideSession("p1")
    check(start.advance(true, true, false) == start)
    check(start.advance(false, false, false) == start)
    val context = start.advance(false, true, false)
    check(context.reviewed == setOf(NarrationGuideStep.MEDIA))
    val script = context.advance(true, true, false)
    check(script.skipped == setOf(NarrationGuideStep.CONTEXT))
    val voice = script.advance(false, true, false)
    check(voice.advance(false, true, false) == voice)
    val mix = voice.advance(false, true, true)
    val captions = mix.advance(true, true, true)
    val export = captions.advance(true, true, true)
    val done = export.advance(false, true, true).copy(guided = false)
    check(done.reviewed.size == 4 && done.skipped.size == 3)
    check(NarrationGuideCodec.decode("p1", NarrationGuideCodec.encode(done)) == done)
    check(done.forProject("p2") == NarrationGuideSession("p2"))
    check(done.reconcileEvidence(false, false).reviewed.isEmpty())
    val lostVoice = done.reconcileEvidence(true, false)
    check(lostVoice.step == NarrationGuideStep.VOICE && lostVoice.reviewed == voice.reviewed && lostVoice.skipped == voice.skipped)
    check(done.copy(step = NarrationGuideStep.CONTEXT).advance(false, true, true).reviewed == setOf(NarrationGuideStep.MEDIA, NarrationGuideStep.CONTEXT))
    listOf("", "2|MEDIA|1||", "1|BAD|1||", "1|MEDIA|2||", "1|MEDIA|1|MEDIA|MEDIA", "1|MEDIA|1||VOICE", "1|MEDIA|1|MEDIA,MEDIA|", "x".repeat(257)).forEach {
        check(runCatching { NarrationGuideCodec.decode("p1", it) }.isFailure)
    }
    check(NarrationGuideCodec.decode("p1", NarrationGuideCodec.encode(start)) == start)
    println("OK: confirmação, dispensa, recuperação, invalidação, isolamento e codec inválido")
}
