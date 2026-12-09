package alsistemas.alstudio
fun main() {
    val p = HomeShortcutPolicy
    val d = p.defaults
    check(p.order(listOf("music", "music", "bad")) == listOf("music") + d.filter { it != "music" })
    check(p.hidden(setOf("bad", "more", "music")) == setOf("music"))
    check(p.visible(d, emptySet(), 2) == d + "more")
    check(p.visible(d, emptySet(), 1) == d.take(3) + "more")
    check(p.visible(d, d.toSet(), 2) == listOf("more"))
    check(p.visible(d, setOf("audio"), 1) == d.drop(1).take(3) + "more")
    check(p.move(d, "audio", -1) == d)
    check(p.move(d, "music", -1)[4] == "music")
    check(p.move(d, "more", 1) == d)
    check(p.rows(0) == 1 && p.rows(3) == 2)
    println("OK: 10 cenários de política dos atalhos")
}
