package alsistemas.alstudio

fun main() {
    fun clip(i: Int, start: Long, end: Long, image: Boolean = false) =
        VisualNarrationPolicy.ClipRange(i, "private:$i", start, end, image)
    val clips = listOf(clip(0, 10000, 30000), clip(1, 0, 10000, true), clip(2, 40000, 100000))
    val samples = VisualNarrationPolicy.samples(clips, 15000, 60)
    check(samples.isNotEmpty() && samples.size <= 8)
    check(samples.all { it.timelineMs in 15000L until 75000L && it.clipIndex != 1 })
    check(samples.all { if (it.clipIndex == 0) it.sourceMs == 10000 + it.timelineMs else it.sourceMs == 40000 + it.timelineMs - 30000 })
    check(samples.zipWithNext().all { (a,b) -> a.timelineMs < b.timelineMs })
    check(VisualNarrationPolicy.samples(clips, 20000, 30).none { it.clipIndex == 1 })
    check(VisualNarrationPolicy.samples(clips, 90000, 30).isEmpty())
    check(VisualNarrationPolicy.samples(listOf(clip(0,0,1000,true)),0,30).isEmpty())
    check(VisualNarrationPolicy.samples(listOf(clip(0,0,900000)),0,180).size == 8)
    check(VisualNarrationPolicy.samples(listOf(clip(0,0,1)),0,30).single().sourceMs == 0L)
    val frames = samples.map { VisualNarrationPolicy.Frame(it, ByteArray(VisualNarrationPolicy.MAX_JPEG)) }
    check(VisualNarrationPolicy.validFrames(frames))
    check(!VisualNarrationPolicy.validFrames(emptyList()))
    check(!VisualNarrationPolicy.validFrames(frames.reversed()))
    check(!VisualNarrationPolicy.validFrames(listOf(frames.first().copy(jpeg=ByteArray(VisualNarrationPolicy.MAX_JPEG+1)))))
    check(!VisualNarrationPolicy.validFrames(List(9) { frames.first() }))
    for (style in DocumentaryStyle.entries) for (person in DocumentaryPerson.entries) {
        val prompt = VisualNarrationPolicy.instruction(DocumentaryOptions(style, person, "mineiro"))
        check(style.guidance in prompt && person.guidance in prompt && "mineiro" in prompt && "Não invente" in prompt)
    }
    println("OK: intervalos, recortes, fotos excluídas, ordenação, limite de quadros e JPEG, 6 perfis de prompt")
}
