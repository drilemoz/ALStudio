package alsistemas.uaicortes.music

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract

/** The receipt is emitted only after the file engine verified the destination and removed the source. */
internal object ReferenceStorage {
    val lock = Any()
    fun documentKey(id: String): String = runCatching {
        val uri = Uri.parse(id)
        if (uri.authority == UndoRules.LOCAL && DocumentsContract.isTreeUri(uri))
            "${UndoRules.LOCAL}:${DocumentsContract.getDocumentId(uri)}" else id
    }.getOrDefault(id)

    fun relocate(context: Context, receipt: FileReceipt, check: () -> Unit): List<String> {
        if (receipt.source == receipt.target) return emptyList()
        val errors = mutableListOf<String>()
        if (!PlaybackRules.isLocalId(receipt.source) || !PlaybackRules.isLocalId(receipt.target) || !UndoRules.validHash(receipt.hash))
            return listOf("Comprovante de alteração inválido")
        synchronized(lock) {
            runCatching {
                val store = PlaylistStorage(context)
                val old = store.read()
                val next = ReferenceRules.playlists(old, receipt.source, receipt.target, ::documentKey)
                if (next != old) store.write(next, durable = true)
            }.onFailure { errors.add("Playlists: ${it.message}") }
            runCatching {
                val store = PlaybackStorage(context)
                store.read(strict = true)?.let { old ->
                    val next = ReferenceRules.checkpoint(old, receipt.source, receipt.target, ::documentKey)
                    if (next != old) store.save(next, durable = true)
                }
            }.onFailure { errors.add("Fila de reprodução: ${it.message}") }
        }
        runCatching { TagBackupStorage(context).relocate(receipt, check) }.onFailure { errors.add("Backup: ${it.message}") }
        return errors
    }
}
