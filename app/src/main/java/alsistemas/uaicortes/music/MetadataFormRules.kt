package alsistemas.uaicortes.music

/** The form displays existing values, but only explicitly changed fields become a patch. */
internal enum class MetadataField(val label: String) {
    TITLE("Título"), ARTIST("Artista"), ALBUM("Álbum"), YEAR("Ano"), GENRE("Gênero"), TRACK("Faixa");

    fun read(tags: TagPatch): String = when (this) {
        TITLE -> tags.title; ARTIST -> tags.artist; ALBUM -> tags.album
        YEAR -> tags.year; GENRE -> tags.genre; TRACK -> tags.track
    }
}

internal data class MetadataFormSeed(val values: TagPatch, val mixed: Set<MetadataField>)

internal object MetadataFormRules {
    private fun collect(value: (MetadataField) -> String) = TagPatch(
        title = value(MetadataField.TITLE), artist = value(MetadataField.ARTIST),
        album = value(MetadataField.ALBUM), year = value(MetadataField.YEAR),
        genre = value(MetadataField.GENRE), track = value(MetadataField.TRACK)
    )

    fun seed(items: List<TagPatch>): MetadataFormSeed {
        val mixed = MetadataField.entries.filterTo(mutableSetOf()) { field ->
            items.map(field::read).distinct().size > 1
        }
        return MetadataFormSeed(collect { field ->
            if (field in mixed) "" else items.firstOrNull()?.let(field::read).orEmpty()
        }, mixed)
    }

    fun actual(title: String, artist: String, album: String, year: String, genre: String, track: String,
               titleMissing: Boolean, artistMissing: Boolean) = TagPatch(
        title = if (titleMissing) "" else title, artist = if (artistMissing) "" else artist,
        album = album, year = year, genre = genre, track = track
    )

    fun changes(seed: MetadataFormSeed, draft: TagPatch, old: TagPatch, filename: String): TagPatch {
        fun tidy(value: String, field: MetadataField): String =
            if (draft.clean && field != MetadataField.YEAR && field != MetadataField.TRACK)
                value.replace(Regex("[\\p{Cntrl}]+"), " ").replace(Regex("\\s+"), " ").trim()
            else value.trim()

        return collect { field ->
            val previous = field.read(old)
            val entered = field.read(draft)
            val candidate = when {
                field == MetadataField.TITLE && draft.fromFilename -> tidy(filename.substringBeforeLast('.'), field)
                entered != field.read(seed.values) && entered.isNotBlank() -> tidy(entered, field)
                draft.clean && field != MetadataField.YEAR && field != MetadataField.TRACK -> tidy(previous, field)
                else -> ""
            }
            candidate.takeIf { it.isNotBlank() && it != previous }.orEmpty()
        }
    }
}
