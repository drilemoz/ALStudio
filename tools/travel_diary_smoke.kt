package alsistemas.alstudio
import java.nio.file.Files
fun main() {
    val root = Files.createTempDirectory("diary-test").toFile()
    try {
        val a = TravelDiaryStore(root,"a"); val b = TravelDiaryStore(root,"b")
        val first = TravelDiaryEntry(positionMs=3000, place="Iguatama", distance="35 km", notes="Café ☕")
        val second = TravelDiaryEntry(positionMs=0, road="Subida íngreme")
        check(a.load() == emptyList<TravelDiaryEntry>())
        check(a.save(emptyList(), listOf(first,second)))
        check(TravelDiaryStore(root,"a").load() == listOf(first,second))
        check(b.load()!!.isEmpty()); check(!a.save(emptyList(),listOf(second)))
        check(!a.save(listOf(first,second),listOf(first,first)))
        check(!TravelDiary.valid(first.copy(positionMs=-1))); check(!TravelDiary.valid(TravelDiaryEntry(positionMs=0)))
        check(!TravelDiary.valid(first.copy(notes="x".repeat(1501))))
        val text = TravelDiary.context(listOf(first,second))!!
        check(text.indexOf("Subida") < text.indexOf("Iguatama")); check("35 km" in text && "Café ☕" in text)
        check(TravelDiary.append("legenda",text) == "legenda\n\n$text")
        check(TravelDiary.append("x".repeat(4000),text)==null)
        check(TravelDiary.context(List(3) { TravelDiaryEntry(positionMs=it.toLong(),notes="x".repeat(1500)) })==null)
        check(TravelDiary.valid(List(200) { TravelDiaryEntry(positionMs=it.toLong(),place="Local") }))
        check(!TravelDiary.valid(List(201) { TravelDiaryEntry(positionMs=it.toLong(),place="Local") }))
        val edited = first.copy(notes="Acampamento")
        check(a.save(listOf(first,second),listOf(edited))); check(a.load()==listOf(edited))
        check(a.save(listOf(edited),emptyList())); check(a.load()!!.isEmpty())
        root.listFiles()!!.single().writeText("broken")
        check(a.load()==null && !a.save(emptyList(),listOf(first)))
        check(root.listFiles()!!.single().readText()=="broken")
        println("OK: persistência, isolamento, contexto, limites, edição, exclusão e corrupção")
    } finally { root.deleteRecursively() }
}
