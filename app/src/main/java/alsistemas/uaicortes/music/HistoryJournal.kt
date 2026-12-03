package alsistemas.uaicortes.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.AtomicFile
import java.io.File
import org.json.JSONObject

internal fun sameLocalDocument(a: Uri, b: Uri): Boolean = a.authority == UndoRules.LOCAL && b.authority == UndoRules.LOCAL &&
    runCatching { DocumentsContract.getDocumentId(a) == DocumentsContract.getDocumentId(b) }.getOrDefault(false)

data class FileReceipt(val source: String, val target: String, val originalName: String, val targetName: String,
    val hash: String, val size: Long, val sourceModified: Long, val targetModified: Long, val mime: String) {
    fun eligible(mode: String): Boolean = runCatching {
        val a = Uri.parse(source); val b = Uri.parse(target)
        UndoRules.reversible(mode) && a.authority == UndoRules.LOCAL && b.authority == UndoRules.LOCAL &&
            DocumentsContract.isTreeUri(a) && DocumentsContract.isTreeUri(b) && !sameLocalDocument(a,b) &&
            UndoRules.validHash(hash) && size > 0 && targetModified > 0 && (mode != "Copiar" || sourceModified > 0) &&
            OrganizationRules.isSafeComponent(originalName) && OrganizationRules.isSafeComponent(targetName)
    }.getOrDefault(false)
    fun json() = JSONObject().put("source",source).put("target",target).put("originalName",originalName).put("targetName",targetName)
        .put("hash",hash).put("size",size).put("sourceModified",sourceModified).put("targetModified",targetModified).put("mime",mime)
    companion object { fun read(j: JSONObject) = FileReceipt(j.getString("source"),j.getString("target"),j.getString("originalName"),j.getString("targetName"),j.getString("hash"),j.getLong("size"),j.getLong("sourceModified"),j.getLong("targetModified"),j.getString("mime")) }
}
enum class UndoState { NONE, READY, RUNNING, DONE, REVIEW }
data class HistoryEntry(val id: String, val batch: String, val index: Int, val time: Long, val mode: String, val name: String,
    val result: OperationResult, val message: String, val receipt: FileReceipt?, val undoState: UndoState, val undoMessage: String = "") {
    val canUndo get() = undoState == UndoState.READY && result == OperationResult.OK && receipt?.eligible(mode) == true
    fun plan(): Plan {
        require(canUndo)
        val r = requireNotNull(receipt)
        return Plan(Song(Uri.parse(r.target),r.targetName,r.targetName,"","","","",0L,r.size,r.mime,r.targetModified),"","",r.originalName,undoId=id)
    }
    fun json() = JSONObject().put("id",id).put("batch",batch).put("index",index).put("time",time).put("mode",mode).put("name",name)
        .put("result",result.name).put("message",message).put("receipt",receipt?.json() ?: JSONObject.NULL).put("undoState",undoState.name).put("undoMessage",undoMessage)
    companion object { fun read(j: JSONObject) = HistoryEntry(j.getString("id"),j.getString("batch"),j.getInt("index"),j.getLong("time"),j.getString("mode"),j.getString("name"),OperationResult.valueOf(j.getString("result")),j.getString("message"),j.optJSONObject("receipt")?.let(FileReceipt::read),UndoState.valueOf(j.getString("undoState")),j.optString("undoMessage")) }
}
data class HistorySnapshot(val entries: List<HistoryEntry>, val unreadable: Int)

/** Per-item atomic receipts survive replacement of the operation queue. Never interpret old text logs as undo instructions. */
class HistoryJournal(context: Context) {
    private val folder = File(context.filesDir,"history-v1").apply { mkdirs() }
    private fun file(id: String): AtomicFile { require(UndoRules.validEntryId(id)); return AtomicFile(File(folder,"$id.json")) }
    private fun write(e: HistoryEntry) {
        val f = file(e.id); val out = f.startWrite()
        try { out.write(e.json().toString().toByteArray(Charsets.UTF_8)); f.finishWrite(out) }
        catch (ex: Exception) { f.failWrite(out); throw ex }
    }
    fun read(id: String): HistoryEntry = synchronized(lock) {
        HistoryEntry.read(JSONObject(String(file(id).readFully(),Charsets.UTF_8))).also { require(it.id == id) }
    }
    fun record(batch: String,index: Int,mode: String,name: String,result: OperationResult,message: String,receipt: FileReceipt?) = synchronized(lock) {
        val id = "$batch-$index"
        val f = file(id)
        require(!f.baseFile.exists() && !File(folder,"$id.json.bak").exists()) { "Registro já existe" }
        val usable = result == OperationResult.OK && receipt?.eligible(mode) == true
        write(HistoryEntry(id,batch,index,System.currentTimeMillis(),mode,name,result,message,receipt,if(usable) UndoState.READY else UndoState.NONE))
    }
    fun snapshot(): HistorySnapshot = synchronized(lock) {
        val files = requireNotNull(folder.listFiles()) { "Histórico indisponível" }
        val ids = files.map { it.name.removeSuffix(".bak").removeSuffix(".json") }.filter(UndoRules::validEntryId).distinct()
        var unreadable = 0
        val entries = ids.mapNotNull { id -> runCatching { read(id) }.getOrElse { unreadable++; null } }
            .sortedWith(compareByDescending<HistoryEntry> { it.time }.thenByDescending { it.index })
        HistorySnapshot(entries,unreadable)
    }
    fun begin(id: String) = synchronized(lock) {
        val e = read(id); require(e.canUndo) { "Registro não disponível para desfazer" }
        write(e.copy(undoState=UndoState.RUNNING,undoMessage="Reversão iniciada; se interrompida, confira os arquivos manualmente."))
    }
    fun finish(id: String,state: UndoState,message: String) = synchronized(lock) {
        require(state == UndoState.DONE || state == UndoState.REVIEW)
        val e = read(id); require(e.undoState == UndoState.RUNNING)
        write(e.copy(undoState=state,undoMessage=message))
    }
    companion object { private val lock = Any() }
}
