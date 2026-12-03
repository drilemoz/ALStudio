package alsistemas.uaicortes.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile

/** Reversal is an explicitly authorized new queue item, never an automatic rollback. */
class UndoStorage(private val context: Context, private val library: Library, private val journal: HistoryJournal) {
    private val resolver = context.contentResolver
    private fun doc(uri: Uri) = requireNotNull(DocumentFile.fromSingleUri(context,uri))
    private fun checked(uri: Uri,name: String,size: Long,modified: Long,hash: String,check: () -> Unit): DocumentFile {
        val d = doc(uri)
        require(d.isFile && d.name == name && d.length() == size && d.lastModified() == modified && modified > 0) { "Arquivo ausente, renomeado ou modificado: $name" }
        require(UndoRules.matches(d.length(),d.lastModified(),library.sha(uri,check),size,modified,hash) && d.length() == size && d.lastModified() == modified) { "Arquivo diferente do registro: $name" }
        return d
    }
    private fun free(uri: Uri, name: String) {
        val parent = UndoRules.parentId(DocumentsContract.getDocumentId(uri))
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(uri,parent)
        requireNotNull(resolver.query(children,arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),null,null,null)) { "Pasta original inacessível" }.use { c ->
            while(c.moveToNext()) require(OrganizationRules.conflictKey(listOf(c.getString(0))) != OrganizationRules.conflictKey(listOf(name))) { "Nome original ocupado: $name" }
        }
    }
    fun undo(id: String,check: () -> Unit,progress: (String,Long) -> Unit, relocated: (FileReceipt) -> Unit = {}): String {
        val entry = journal.read(id); require(entry.canUndo) { "Reversão já efetuada ou indisponível" }
        val r = requireNotNull(entry.receipt); val source = Uri.parse(r.source); val target = Uri.parse(r.target)
        require(!sameLocalDocument(source,target)) { "Origem e destino iguais" }
        journal.begin(id)
        try {
            progress("Conferindo arquivos",0)
            val d = checked(target,r.targetName,r.size,r.targetModified,r.hash,check)
            val song = Song(target,r.targetName,r.targetName,"","","","",0L,r.size,r.mime,r.targetModified)
            var relocation: FileReceipt? = null
            val message = when(entry.mode) {
                "Copiar" -> {
                    // The user explicitly authorized removing this copy; never delete the only verified copy.
                    checked(source,r.originalName,r.size,r.sourceModified,r.hash,check)
                    checked(target,r.targetName,r.size,r.targetModified,r.hash,check)
                    checked(source,r.originalName,r.size,r.sourceModified,r.hash,check)
                    require(d.length() == r.size && d.lastModified() == r.targetModified && d.name == r.targetName) { "Destino alterado" }
                    check()
                    require(DocumentsContract.deleteDocument(resolver,target)) { "Provedor recusou remover a cópia" }
                    relocation = FileReceipt(r.target,r.source,r.targetName,r.originalName,r.hash,r.size,r.targetModified,r.sourceModified,r.mime)
                    "Cópia removida; original verificado: ${r.originalName}"
                }
                "Renomear" -> {
                    require(UndoRules.parentId(DocumentsContract.getDocumentId(source)) == UndoRules.parentId(DocumentsContract.getDocumentId(target))) { "Pasta original divergente" }
                    free(target,r.originalName)
                    library.rename(song,r.originalName,check,r.hash) { relocation = it }
                    "Nome original restaurado: ${r.originalName}"
                }
                "Mover" -> {
                    val rootId = DocumentsContract.getTreeDocumentId(source)
                    val parentId = UndoRules.parentId(DocumentsContract.getDocumentId(source))
                    val folders = UndoRules.relativeFolders(rootId,parentId)
                    val parent = DocumentsContract.buildDocumentUriUsingTree(source,parentId)
                    require(doc(parent).isDirectory) { "Pasta original não existe ou está inacessível" }
                    free(source,r.originalName)
                    val root = DocumentsContract.buildTreeDocumentUri(UndoRules.LOCAL,rootId)
                    val text = library.copy(Plan(song,"","",r.originalName,folders=folders),root,true,check,progress,r.hash) { relocation = it }
                    require(text.startsWith("Movida:")) { text }
                    "Movimentação revertida: ${r.originalName}"
                }
                else -> error("Operação não reversível")
            }
            journal.finish(id,UndoState.DONE,message)
            relocation?.let(relocated)
            return message
        } catch(e: Exception) {
            val message = "Revisão necessária: ${e.message ?: "falha na reversão"}. Confira origem e destino; não será repetida automaticamente."
            runCatching { journal.finish(id,UndoState.REVIEW,message) }
            throw OperationReviewException(message)
        }
    }
}
