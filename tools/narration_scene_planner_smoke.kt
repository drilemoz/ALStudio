package alsistemas.alstudio
fun main() {
    fun plan(text: String, windows: List<Long>, density: Int = 50) = NarrationScenePlanner.plan(text, windows, density, VoiceStudioPlan.AUTO, VoiceStudioPlan.suggest(text))
    val text = "Saí de Iguatama. Passei por uma subida. Preparei café e descansei. Continuei pela estrada."
    val p = plan(text, listOf(10_000, 20_000, 30_000))
    check(p.totalMs == 60_000L && p.budgetMs == 30_000L)
    check(p.scenes.map { it.startMs } == listOf(0L, 10_000L, 30_000L))
    check(p.scenes.map { it.text }.filter { it.isNotBlank() }.joinToString(" ") == text)
    check(p.scenes.all { it.suggestedStartMs >= it.startMs && it.suggestedStartMs <= it.startMs + it.windowMs })
    check(plan(text, listOf(1000L)).overBudget && plan(text, listOf(1000L)).overSceneCount == 1)
    check(plan(text, listOf(60_000), 30).budgetMs == 18_000L)
    check(plan(text, listOf(60_000), 100).budgetMs == 60_000L)
    check(plan("Olá!", List(160) { 1000L }).scenes.count { it.text.isNotBlank() } == 1)
    check(runCatching { plan("", listOf(1000L)) }.isFailure)
    check(runCatching { plan(text, List(161) { 1000L }) }.isFailure)
    check(runCatching { plan(text, listOf(0L)) }.isFailure)
    check(runCatching { plan("a".repeat(120_001), listOf(1000L)) }.isFailure)
    val long = "Estrada, café, bicicleta. 😀\n\n".repeat(4000).take(120_000)
    val large = plan(long, List(160) { 60_000L })
    val tokens = Regex("\\S+")
    check(tokens.findAll(long).map { it.value }.toList() == large.scenes.flatMap { tokens.findAll(it.text).map { t -> t.value }.toList() })
    val random = kotlin.random.Random(401)
    repeat(200) {
        val windows = List(random.nextInt(1, 161)) { random.nextLong(1, 60_001) }
        val source = List(random.nextInt(1, 1000)) { if (it % 5 == 0) "Café." else "trecho$it" }.joinToString(" ")
        val result = plan(source, windows)
        check(result.scenes.size == windows.size)
        check(result.scenes.map { it.windowMs } == windows)
        check(result.scenes.map { it.text }.filter { it.isNotBlank() }.joinToString(" ") == source)
        check(result.scenes.zipWithNext().all { (a,b) -> a.startMs + a.windowMs == b.startMs })
    }
    println("OK: planejamento de cenas, metas de ocupação, excesso de fala, 160 clipes, texto longo e 200 casos aleatórios")
}
