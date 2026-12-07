package alsistemas.alstudio

import java.nio.file.Files
import java.io.File

fun main() {
    val source = ("Hoje pedalei até a próxima cidade. A paisagem era bonita.\n\n".repeat(1800)) + "Fim."
    val chapters = NarrationChapters.split(source)
    check(chapters.size > 1 && chapters.all { it.text.length <= NarrationChapters.TARGET })
    fun words(t: String) = t.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    check(words(chapters.joinToString(" ") { it.text }) == words(source))
    val unicode = "x".repeat(1999) + "🚲" + "y".repeat(2000)
    check(NarrationChapters.split(unicode).joinToString("") { it.text } == unicode)
    check(NarrationChapters.split(" ").isEmpty())
    check(runCatching { NarrationChapters.split("x".repeat(120001)) }.isFailure)
    check(NarrationChapters.split("x".repeat(120000)).size == 60)
    val root = Files.createTempDirectory("chapters-test").toFile()
    try {
        val a = NarrationChapterStore(root, "project:a")
        val b = NarrationChapterStore(root, "project:b")
        val home = NarrationChapterStore(root, "home")
        val wav = "voz_20261207_140000_12345678-1234-1234-1234-123456789abc.wav"
        val ready = NarrationChapters.edit(chapters, 0, chapters.first().text, wav)!!
        check(ready[0].audioName == wav && ready.drop(1) == chapters.drop(1))
        check(NarrationChapters.edit(ready, 0, "Texto alterado.")!![0].audioName.isEmpty())
        check(NarrationChapters.edit(ready, 0, ready[0].text) == ready)
        check(NarrationChapters.edit(ready, 0, "Texto", "../bad.wav") == null)
        check(NarrationChapters.edit(ready, -1, "Texto") == null)
        check(NarrationChapters.edit(ready, 0, "z".repeat(4001)) == null)
        check(a.save(ready) && a.load() == ready)
        check(!b.exists() && !home.exists())
        check(!a.save(emptyList()) && a.load() == ready)
        check(b.save(listOf(NarrationChapters.Chapter("Outro projeto"))) && b.load() != a.load())
        root.listFiles()!!.forEach { if (it.isFile) it.writeText("schema=invalid") }
        check(a.load() == null && b.load() == null)
    } finally { root.deleteRecursively() }
    println("OK: divisão, conteúdo, Unicode, limites, WAV, persistência, isolamento e corrupção")
}
