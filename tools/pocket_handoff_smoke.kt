package alsistemas.alstudio
fun main() {
    check(PocketHandoffPolicy.newVoices(null, listOf("pt::a")).isEmpty())
    check(PocketHandoffPolicy.newVoices(listOf("pt::a", "pt::removed"), listOf("pt::a", "pt::b", "pt::c", "pt::b")) == setOf("pt::b", "pt::c"))
    check(PocketHandoffPolicy.newVoices(emptyList(), listOf("pt::a")) == setOf("pt::a"))
    check(PocketHandoffPolicy.newVoices(listOf("pt::a"), listOf("pt::a")).isEmpty())
    println("4 cenários Pocket Handoff OK")
}
