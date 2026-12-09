package alsistemas.alstudio
fun main() {
    val p = HomeShortcutPolicy
    val d = p.defaults
    check(p.order(listOf("music", "music", "bad")) == listOf("music") + d.filter { it != "music" })
    check(p.hidden(setOf("bad", "more", "music")) == setOf("music"))
    check(p.visible(d, emptySet()) == d)
    check(p.visible(listOf("more", "music"), emptySet()) == listOf("music", "audio", "voices", "video"))
    check(p.visible(d, d.toSet()).isEmpty())
    check(p.visible(d, setOf("audio")) == d.drop(1))
    check(p.move(d, "audio", -1) == d)
    check(p.move(d, "music", -1)[2] == "music")
    check(p.move(d, "more", 1) == d)
    check(p.visible(d, setOf("bad", "more")) == d)
    check(p.order(listOf("compilation", "music", "narration", "audio")) == listOf("music", "audio", "voices", "video"))
    check(p.hidden(setOf("compilation", "narration", "video")) == setOf("video"))
    check(p.order(listOf("extract", "music", "audio")) == listOf("music", "audio", "voices", "video"))
    check(p.hidden(setOf("extract", "music")) == setOf("music"))
    check("extract" !in p.visible(listOf("extract"), emptySet()))
    println("OK: 15 cenários de política dos atalhos")
}
