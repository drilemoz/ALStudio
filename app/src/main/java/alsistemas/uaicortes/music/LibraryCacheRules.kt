package alsistemas.uaicortes.music

/** Only the standard local/SD provider with known stamps can reuse a metadata row. */
internal data class LibraryStamp(val uri: String, val name: String, val mime: String, val size: Long, val modified: Long) {
    fun reusable(local: Boolean) = local && size > 0 && modified > 0
    fun matches(previous: LibraryStamp, local: Boolean, force: Boolean) = !force && reusable(local) && this == previous
}
internal data class ScanStats(val reused: Int, val read: Int, val elapsedMs: Long, val cacheSaved: Boolean) {
    fun summary() = "${reused + read} músicas · $reused do cache · $read lidas · ${elapsedMs} ms · cache ${if (cacheSaved) "salvo" else "não salvo"}"
}
