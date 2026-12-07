package alsistemas.alstudio

fun main() {
    val p = FinalNarrationCaptions
    val first = "Começamos a viagem pela estrada de Minas Gerais. Depois de uma longa subida, paramos para descansar."
    val second = "O dia terminou com um café e a montagem da barraca."
    val sources = listOf(FinalNarrationCaptions.Source(second, 15000, 5000), FinalNarrationCaptions.Source(first, 1000, 10000))
    val lines = checkNotNull(p.plan(sources, 25000))
    check(lines.first().start == 1000L && lines.last().end == 20000L)
    check(lines.joinToString(" ") { it.text } == "$first $second")
    check(lines.all { it.end - it.start >= 250L && it.text.length <= 64 })
    check(lines.zipWithNext().all { (a,b) -> a.end <= b.start })
    check(lines.any { it.end == 11000L } && lines.any { it.start == 15000L })
    check(p.overlaps(lines, listOf(FinalNarrationCaptions.Line("original", 1000, 2000))))
    check(!p.overlaps(lines, listOf(FinalNarrationCaptions.Line("original", 11000, 15000))))
    check(p.plan(listOf(FinalNarrationCaptions.Source(first, 0, 10000), FinalNarrationCaptions.Source(second, 9000, 2000)), 20000) == null)
    check(p.plan(listOf(FinalNarrationCaptions.Source(first, 0, 250)), 1000) == null)
    check(p.plan(listOf(FinalNarrationCaptions.Source(first, 100, 1000)), 1000) == null)
    check(p.plan(listOf(FinalNarrationCaptions.Source("", 0, 1000)), 1000) == null)
    check(p.plan(listOf(FinalNarrationCaptions.Source("x".repeat(4001), 0, 10000)), 10000) == null)
    val long = List(120) { FinalNarrationCaptions.Source("cicloviagem ".repeat(80).trim(), it * 10000L, 10000L) }
    check(checkNotNull(p.plan(long, 1200000)).last().end == 1200000L)
    val unicode = "Café 🚲 e pão."
    check(p.plan(listOf(FinalNarrationCaptions.Source(unicode, 0, 1000)), 1000)!!.single().text == unicode)
    check(p.plan(listOf(FinalNarrationCaptions.Source(first, 0, Long.MAX_VALUE)), Long.MAX_VALUE)!!.last().end == Long.MAX_VALUE)
    println("OK: roteiro, tempos, lacunas, conflitos, limites, Unicode e 120 faixas")
}
