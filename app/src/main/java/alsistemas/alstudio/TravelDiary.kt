package alsistemas.alstudio

import java.io.File
import java.security.MessageDigest
import java.util.Properties
import java.util.UUID

/** Informações declaradas pelo usuário; posição é referência editorial, não GPS. */
internal data class TravelDiaryEntry(val id: String = UUID.randomUUID().toString(), val positionMs: Long,
    val date: String = "", val place: String = "", val distance: String = "", val road: String = "", val notes: String = "")

internal object TravelDiary {
    const val MAX_ENTRIES = 200
    const val MAX_CONTEXT = 4000
    fun valid(entry: TravelDiaryEntry): Boolean = entry.id.length in 1..80 && entry.positionMs >= 0 &&
        entry.date.length <= 30 && entry.place.length <= 120 && entry.distance.length <= 40 &&
        entry.road.length <= 240 && entry.notes.length <= 1500 &&
        listOf(entry.place, entry.distance, entry.road, entry.notes).any { it.isNotBlank() }
    fun valid(entries: List<TravelDiaryEntry>): Boolean = entries.size <= MAX_ENTRIES && entries.all(::valid) &&
        entries.map { it.id }.distinct().size == entries.size
    fun context(entries: List<TravelDiaryEntry>): String? {
        if (entries.isEmpty() || !valid(entries)) return null
        val text = entries.sortedBy { it.positionMs }.joinToString("\n\n") { e ->
            listOf("Registro do usuário (posição no vídeo: ${e.positionMs / 1000}s)",
                "Data: ${e.date}".takeIf { e.date.isNotBlank() }, "Local: ${e.place}".takeIf { e.place.isNotBlank() },
                "Distância informada: ${e.distance}".takeIf { e.distance.isNotBlank() },
                "Estrada: ${e.road}".takeIf { e.road.isNotBlank() }, e.notes.takeIf { it.isNotBlank() })
                .filterNotNull().joinToString("\n")
        }
        return text.takeIf { it.length <= MAX_CONTEXT }
    }
    fun append(existing: String, addition: String): String? = listOf(existing, addition).filter { it.isNotBlank() }
        .joinToString("\n\n").takeIf { it.length <= MAX_CONTEXT }
}

/** Catálogo privado por projeto. Uma falha de leitura não autoriza sobrescrita. */
internal class TravelDiaryStore(root: File, projectId: String) {
    private val key = MessageDigest.getInstance("SHA-256").digest(projectId.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it.toInt() and 255) }
    private val file = File(root, "travel_diary_$key.properties")
    companion object { private val lock = Any(); private const val MAX_BYTES = 4_000_000L }
    fun load(): List<TravelDiaryEntry>? = synchronized(lock) { read() }
    private fun read(): List<TravelDiaryEntry>? = runCatching {
        if (!file.exists()) return emptyList()
        require(file.isFile && file.length() in 1..MAX_BYTES)
        val p = Properties().apply { file.inputStream().use { load(it) } }
        require(p.getProperty("schema") == "1")
        val count = p.getProperty("count").toInt().also { require(it in 0..TravelDiary.MAX_ENTRIES) }
        List(count) { i ->
            fun field(name: String) = requireNotNull(p.getProperty("$i.$name"))
            TravelDiaryEntry(field("id"), field("position").toLong(), field("date"), field("place"),
                field("distance"), field("road"), field("notes"))
        }.also { require(TravelDiary.valid(it)) }
    }.getOrNull()
    fun save(expected: List<TravelDiaryEntry>, updated: List<TravelDiaryEntry>): Boolean = synchronized(lock) {
        if (!TravelDiary.valid(updated) || read() != expected) return@synchronized false
        runCatching {
            val p = Properties().apply {
                setProperty("schema", "1"); setProperty("count", updated.size.toString())
                updated.forEachIndexed { i, e ->
                    listOf("id" to e.id, "position" to e.positionMs.toString(), "date" to e.date, "place" to e.place,
                        "distance" to e.distance, "road" to e.road, "notes" to e.notes).forEach { (k,v) -> setProperty("$i.$k", v) }
                }
            }
            val part = File.createTempFile("diary-", ".part", file.parentFile!!)
            try {
                part.outputStream().use { p.store(it, "ALStudio private travel diary"); it.fd.sync() }
                part.length() <= MAX_BYTES && part.renameTo(file)
            } finally { part.delete() }
        }.getOrDefault(false)
    }
}
