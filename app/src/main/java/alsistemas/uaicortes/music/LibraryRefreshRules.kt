package alsistemas.uaicortes.music

internal enum class LibraryRefreshMode(val label: String) {
    MANUAL("Manual"), STARTUP("Ao iniciar"), DAILY("Uma vez por dia");
    companion object { fun from(value: String?) = entries.firstOrNull { it.name == value } ?: MANUAL }
}
internal fun shouldScanLibrary(mode: LibraryRefreshMode, hasIndex: Boolean, lastScanDay: String?, today: String, active: Boolean): Boolean =
    !active && (!hasIndex || mode == LibraryRefreshMode.STARTUP || (mode == LibraryRefreshMode.DAILY && lastScanDay != today))

// ExternalStorageProvider document IDs are volume:path, not arbitrary URI prefixes.
internal fun documentWithinRoot(root: String, document: String): Boolean =
    root.isNotBlank() && document != root && document.startsWith(if (root.endsWith(':')) root else "$root/")
