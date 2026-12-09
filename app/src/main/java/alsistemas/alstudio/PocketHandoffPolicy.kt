package alsistemas.alstudio

/** New IDs are suggestions only: discovery cannot prove which WAV was imported. */
internal object PocketHandoffPolicy {
    fun newVoices(before: List<String>?, after: List<String>): Set<String> =
        if (before == null) emptySet() else after.toSet() - before.toSet()
}
