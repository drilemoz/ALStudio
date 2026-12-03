package alsistemas.uaicortes.music

/** Only verified local-storage receipts may become undo candidates. */
object UndoRules {
    const val LOCAL = "com.android.externalstorage.documents"
    fun validEntryId(id: String) = id.matches(Regex("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}-[0-9]{1,10}"))
    fun validHash(hash: String) = hash.matches(Regex("[a-f0-9]{64}"))
    fun reversible(mode: String) = mode in listOf("Copiar", "Mover", "Renomear")
    fun parentId(document: String): String = document.substringBeforeLast('/', document.substringBefore(':') + ":")
    /** Relative folders inside the original SAF tree. Reject paths outside the grant. */
    fun relativeFolders(root: String, parent: String): List<String> {
        require(root.contains(':') && parent.contains(':')) { "Pasta original inválida" }
        if (root == parent) return emptyList()
        val prefix = if (root.endsWith(':')) root else "$root/"
        require(parent.startsWith(prefix)) { "Pasta original fora da permissão concedida" }
        return parent.removePrefix(prefix).split('/').also { require(it.all(OrganizationRules::isSafeComponent)) { "Caminho original incompatível" } }
    }
    fun matches(size: Long, modified: Long, hash: String, expectedSize: Long, expectedModified: Long, expectedHash: String) =
        size == expectedSize && expectedSize >= 0L && modified > 0L && modified == expectedModified && validHash(expectedHash) && hash == expectedHash
}
