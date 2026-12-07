package alsistemas.alstudio
import java.nio.file.Files
fun main() {
    val root = Files.createTempDirectory("narration-recovery").toFile()
    try {
        val a = NarrationChapterStore(root, "project:a")
        val b = NarrationChapterStore(root, "project:b")
        val initial = NarrationChapters.split("Primeiro trecho. Segundo trecho.")
        val edited = NarrationChapters.edit(initial, 0, "Texto revisado.")!!
        val wav = "voz_20261207_140000_12345678-1234-1234-1234-123456789abc.wav"
        val ready = NarrationChapters.edit(edited, 0, edited[0].text, wav)!!
        check(a.checkpoint(initial, edited) && a.load() == edited)
        check(a.checkpoint(edited, ready) && a.load() == ready)
        check(a.checkpoint(edited, ready))
        check(!a.checkpoint(initial, edited) && a.load() == ready)
        check(!a.checkpoint(ready, emptyList()) && a.load() == ready)
        check(!b.exists())
        root.listFiles()!!.single().writeText("schema=invalid")
        check(!a.checkpoint(ready, edited) && a.load() == null)
        check(b.checkpoint(initial, initial) && b.load() == initial)
        val clips = listOf(VisualNarrationPolicy.ClipRange(0,"private:0",0,180000,false))
        val normal = VisualNarrationPolicy.samples(clips, 0, 180)
        val economy = VisualNarrationPolicy.samples(clips, 0, 180, VisualNarrationPolicy.ECONOMY_FRAMES)
        check(normal.size == 8 && economy.size == 3)
        check(economy.zipWithNext().all { (a,b) -> a.timelineMs < b.timelineMs })
        check(economy.all { it.sourceMs in 0 until 180000 })
        check(runCatching { VisualNarrationPolicy.samples(clips, 0, 180, 0) }.isFailure)
        check(runCatching { VisualNarrationPolicy.samples(clips, 0, 180, 9) }.isFailure)
    } finally { root.deleteRecursively() }
    println("OK: checkpoint antes/depois, conflito, corrupção, isolamento e modo econômico")
}
