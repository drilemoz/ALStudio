package alsistemas.uaicortes.music

import android.content.Context
import android.net.Uri
import android.util.AtomicFile
import java.io.File
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class OperationView(
    val id: String = "", val mode: String = "", val phase: OperationPhase = OperationPhase.IDLE,
    val cursor: OperationCursor = OperationCursor(0), val message: String = "", val current: String = "",
    val step: String = "", val bytes: Long = 0, val fileSize: Long = 0, val speed: Long = 0,
    val eta: Long? = null, val stopping: Boolean = false
) {
    val active get() = phase == OperationPhase.RUNNING
    val resumable get() = phase == OperationPhase.PAUSED && cursor.next < cursor.total
    val locked get() = active || resumable || phase == OperationPhase.BLOCKED
    val percentage get() = if (cursor.total == 0) 0 else (cursor.next.toLong() * 100 / cursor.total).toInt()
}
data class OperationBatch(val destination: Uri?, val plans: List<Plan>)

/** App-private immutable plan + small atomic checkpoint. One batch at a time. */
class OperationStore private constructor(private val context: Context, private val online: Boolean) {
    private val folder = File(context.filesDir, "operations").apply { mkdirs() }
    private val checkpoint = AtomicFile(File(folder, if (online) "online-checkpoint.json" else "checkpoint.json"))
    private val mutable = MutableStateFlow(OperationView())
    val state = mutable.asStateFlow()
    init {
        try {
            migrateLegacy(folder)
            if (checkpoint.baseFile.exists() || File(folder, "${checkpoint.baseFile.name}.bak").exists()) {
                val j = JSONObject(String(checkpoint.readFully(), Charsets.UTF_8))
                val c = OperationCursor(j.getInt("total"), j.getInt("next"), j.getBoolean("inFlight"), j.getInt("ok"), j.getInt("failed"), j.getInt("review"))
                val saved = OperationView(j.getString("id"), j.getString("mode"), OperationPhase.valueOf(j.getString("phase")), c, j.optString("message"), j.optString("current"))
                require(saved.id.matches(Regex("[a-f0-9-]{36}")))
                require(QueueRules.accepts(online, saved.mode)) { "Fila incompatível" }
                if (saved.active) {
                    val recovered = QueueRules.recover(c, online)
                    val message = if (saved.mode == "Identificar") "Pesquisa interrompida. Retome quando desejar." else if (c.inFlight) "Interrompida: ${saved.current}. Confira origem e destino no histórico; não será repetida automaticamente." else "Fila interrompida. Retome quando desejar."
                    persist(saved.copy(cursor = recovered, phase = if (recovered.next == recovered.total) OperationPhase.COMPLETE else OperationPhase.PAUSED, message = message, current = ""))
                    runCatching { Library(context).log(message) }
                } else mutable.value = saved
            }
        } catch (e: Exception) { mutable.value = OperationView(phase = OperationPhase.BLOCKED, message = "Não foi possível recuperar a fila. Consulte o diagnóstico antes de novas operações."); runCatching { Library(context).log("Fila indisponível: ${e.message}") } }
    }
    private fun planFile(id: String) = AtomicFile(File(folder, "$id.json"))
    private fun write(file: AtomicFile, data: JSONObject) {
        val output = file.startWrite()
        try { output.write(data.toString().toByteArray(Charsets.UTF_8)); file.finishWrite(output) }
        catch (e: Exception) { file.failWrite(output); throw e }
    }
    private fun persist(v: OperationView) {
        val c = v.cursor
        write(checkpoint, JSONObject().put("id", v.id).put("mode", v.mode).put("phase", v.phase.name)
            .put("total", c.total).put("next", c.next).put("inFlight", c.inFlight).put("ok", c.ok).put("failed", c.failed).put("review", c.review)
            .put("message", v.message).put("current", v.current))
        mutable.value = v
    }
    @Synchronized fun enqueue(mode: String, destination: Uri?, plans: List<Plan>) {
        require(!mutable.value.locked) { "Finalize a fila anterior." }
        require(QueueRules.accepts(online, mode)) { "Tipo de fila incompatível" }
        require(plans.isNotEmpty() && mode in listOf("Copiar", "Mover", "Renomear", "Metadados", "Identificar", "Desfazer", "Backup de tags", "Restaurar tags"))
        require(mode in listOf("Renomear", "Metadados", "Identificar", "Desfazer", "Backup de tags", "Restaurar tags") || destination != null)
        require(mode != "Metadados" || plans.all { it.tags != null && (it.onlineRelease.isEmpty() || OnlineRules.validId(it.onlineRelease)) })
        require(mode != "Desfazer" || plans.all { UndoRules.validEntryId(it.undoId) } && plans.map { it.undoId }.distinct().size == plans.size)
        val old = mutable.value.id
        val id = UUID.randomUUID().toString()
        val list = JSONArray()
        plans.forEach { p -> list.put(JSONObject().put("uri", p.song.uri.toString()).put("original", p.song.original)
            .put("size", p.song.size).put("modified", p.song.modified).put("mime", p.song.mime).put("artist", p.artist).put("album", p.album).put("filename", p.filename).put("folders", JSONArray(p.folders)).put("onlineRelease", p.onlineRelease).put("undoId", p.undoId).put("identificationMode",p.identificationMode).put("sourceTitle",p.song.title).put("sourceArtist",p.song.artist).put("sourceAlbum",p.song.album).put("sourceYear",p.song.year).put("sourceTrack",p.song.track).put("sourceGenre",p.song.genre).put("sourceDuration",p.song.duration).put("titleMissing",p.song.titleMissing).put("artistMissing",p.song.artistMissing).put("hasCover",p.song.hasCover ?: JSONObject.NULL).apply { p.tags?.let { t -> put("tags", JSONObject().put("title", t.title).put("artist", t.artist).put("album", t.album).put("year", t.year).put("genre", t.genre).put("track", t.track).put("coverAction", t.coverAction.name).put("coverAsset", t.coverAsset)) } }) }
        write(planFile(id), JSONObject().put("destination", destination?.toString() ?: "").put("plans", list))
        persist(OperationView(id, mode, OperationPhase.PAUSED, OperationCursor(plans.size), "Fila salva."))
        if (old.isNotEmpty()) planFile(old).delete()
        if (online) runCatching { OnlineMusic.prune(context, id) }
        else CoverAssets.prune(context, plans.mapNotNull { it.tags?.coverAsset?.takeIf(String::isNotEmpty) }.toSet())
    }
    @Synchronized fun load(): OperationBatch {
        val v = mutable.value
        val j = JSONObject(String(planFile(v.id).readFully(), Charsets.UTF_8))
        val a = j.getJSONArray("plans")
        require(a.length() == v.cursor.total)
        val plans = List(a.length()) { i ->
            val p = a.getJSONObject(i)
            val original = p.getString("original")
            Plan(Song(Uri.parse(p.getString("uri")), original, p.optString("sourceTitle", original), p.optString("sourceArtist"), p.optString("sourceAlbum"), p.optString("sourceYear"), p.optString("sourceTrack"), p.optLong("sourceDuration",0L), p.getLong("size"), p.getString("mime"), p.optLong("modified", 0L), p.optString("sourceGenre"), p.optBoolean("titleMissing"), p.optBoolean("artistMissing"), if (p.isNull("hasCover")) null else p.optBoolean("hasCover")),
                p.getString("artist"), p.getString("album"), p.getString("filename"), p.optJSONObject("tags")?.let { t -> TagPatch(t.getString("title"), t.getString("artist"), t.getString("album"), t.getString("year"), t.getString("genre"), t.getString("track"), coverAction = CoverAction.valueOf(t.optString("coverAction", "KEEP")), coverAsset = t.optString("coverAsset")) },
                p.optJSONArray("folders")?.let { f -> List(f.length()) { f.getString(it) } } ?: listOf(p.getString("artist"), p.getString("album")).filter { it.isNotBlank() }, p.optString("onlineRelease"), p.optString("undoId"), AcousticRules.mode(p.optString("identificationMode")))
        }
        return OperationBatch(j.getString("destination").takeIf { it.isNotEmpty() }?.let(Uri::parse), plans)
    }
    @Synchronized fun start() {
        val v = mutable.value; require(v.resumable)
        persist(v.copy(phase = OperationPhase.RUNNING, message = "Preparando…", stopping = false))
    }
    @Synchronized fun begin(p: Plan) {
        val v = mutable.value; require(v.active)
        persist(v.copy(cursor = v.cursor.begin(), current = p.song.original, step = "Preparando", bytes = 0, fileSize = p.song.size, speed = 0, eta = null))
    }
    @Synchronized fun progress(step: String, bytes: Long, speed: Long, eta: Long?) {
        val v = mutable.value
        if (v.active && v.cursor.inFlight) mutable.value = v.copy(step = step, bytes = bytes, speed = speed, eta = eta)
    }
    @Synchronized fun result(result: OperationResult, message: String) {
        val v = mutable.value
        persist(v.copy(cursor = v.cursor.finish(result), message = message, current = "", step = "", bytes = 0, fileSize = 0, speed = 0, eta = null))
    }
    @Synchronized fun retryOnline(message: String) {
        val v = mutable.value
        require(v.active && v.mode == "Identificar" && v.cursor.inFlight)
        persist(v.copy(cursor = v.cursor.copy(inFlight = false), message = message, current = "", step = ""))
    }
    @Synchronized fun stopping(message: String) { mutable.value = mutable.value.copy(stopping = true, message = message) }
    @Synchronized fun end(cancel: Boolean, message: String) {
        val v = mutable.value
        if (!v.active && !v.resumable) return
        val c = QueueRules.recover(v.cursor, online)
        if (v.cursor.inFlight && !online) runCatching { Library(context).log("Revisar item interrompido: ${v.current}") }
        persist(v.copy(cursor = c, phase = if (c.next == c.total) OperationPhase.COMPLETE else if (cancel) OperationPhase.CANCELLED else OperationPhase.PAUSED,
            message = message, current = "", step = "", bytes = 0, fileSize = 0, speed = 0, eta = null, stopping = false))
    }
    @Synchronized fun block(message: String) { mutable.value = mutable.value.copy(phase = OperationPhase.BLOCKED, message = message, stopping = false) }
    companion object {
        private var instance: OperationStore? = null
        private var onlineInstance: OperationStore? = null
        /** Move only the checkpoint; the immutable plan and result paths stay unchanged.
         * Atomic rename within the same directory preserves the old queue if migration fails. */
        private fun migrateLegacy(folder: File) {
            val old = AtomicFile(File(folder, "checkpoint.json"))
            if (!old.baseFile.exists() && !File(folder, "checkpoint.json.bak").exists()) return
            val saved = JSONObject(String(old.readFully(), Charsets.UTF_8))
            if (saved.optString("mode") != "Identificar") return
            val target = File(folder, "online-checkpoint.json")
            require(!target.exists() && !File(folder, "online-checkpoint.json.bak").exists() && !File(folder, "online-checkpoint.json.new").exists()) { "Conflito ao migrar pesquisa antiga; dados preservados" }
            require(old.baseFile.renameTo(target)) { "Não foi possível migrar pesquisa antiga; dados preservados" }
        }
        @Synchronized fun get(context: Context, online: Boolean = false): OperationStore = if (online) {
            onlineInstance ?: OperationStore(context.applicationContext, true).also { onlineInstance = it }
        } else {
            instance ?: OperationStore(context.applicationContext, false).also { instance = it }
        }
    }
}
