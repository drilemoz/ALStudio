package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class MetadataFormRulesTest {
    private val song = TagPatch("Crying in the Rain", "a-ha", "East of the Sun", "1990", "Pop", "1/12")
    private fun changes(draft: TagPatch, old: TagPatch = song, seed: MetadataFormSeed = MetadataFormRules.seed(listOf(old)), filename: String = "a-ha - Crying in the Rain.m4a") = MetadataFormRules.changes(seed, draft, old, filename)

    @Test fun singlePrefillsAllSixTags() {
        val seed = MetadataFormRules.seed(listOf(song))
        assertEquals(song, seed.values)
        assertTrue(seed.mixed.isEmpty())
    }
    @Test fun absentTagsDoNotUseDisplayFallbacks() {
        val actual = MetadataFormRules.actual("Arquivo", "Artista do álbum", "Álbum", "", "", "", true, true)
        assertEquals(TagPatch(album = "Álbum"), actual)
    }
    @Test fun commonFieldsPrefilledAndMixedFieldsMarked() {
        val seed = MetadataFormRules.seed(listOf(song, song.copy(title = "Take on Me", album = "", track = "2")))
        assertEquals(setOf(MetadataField.TITLE, MetadataField.ALBUM, MetadataField.TRACK), seed.mixed)
        assertEquals(TagPatch(artist = "a-ha", year = "1990", genre = "Pop"), seed.values)
    }
    @Test fun emptySelectionIsSafe() {
        assertEquals(MetadataFormSeed(TagPatch(), emptySet()), MetadataFormRules.seed(emptyList()))
    }
    @Test fun untouchedFormDoesNotRewriteTags() {
        assertEquals(TagPatch(), changes(song))
    }
    @Test fun editingOnlyTitlePreservesOtherTags() {
        assertEquals(TagPatch(title = "Novo título"), changes(song.copy(title = "Novo título")))
    }
    @Test fun emptyFieldsDoNotDeleteTags() {
        assertEquals(TagPatch(), changes(song.copy(title = "", genre = "  ")))
    }
    @Test fun untouchedMixedValuesArePreservedForEverySong() {
        val other = song.copy(title = "Outro", year = "", genre = "Rock")
        val seed = MetadataFormRules.seed(listOf(song, other))
        for (old in listOf(song, other)) assertEquals(TagPatch(), changes(seed.values, old, seed))
    }
    @Test fun explicitMixedFieldAppliesOnlyWhereDifferent() {
        val other = song.copy(genre = "Rock")
        val seed = MetadataFormRules.seed(listOf(song, other))
        val draft = seed.values.copy(genre = "Rock")
        assertEquals(TagPatch(genre = "Rock"), changes(draft, song, seed))
        assertEquals(TagPatch(), changes(draft, other, seed))
    }
    @Test fun filenameOptionIsExplicitAndUsesEachFile() {
        val old = TagPatch()
        val seed = MetadataFormRules.seed(listOf(old))
        assertEquals(TagPatch(), changes(seed.values, old, seed))
        assertEquals(TagPatch(title = "a-ha - Crying in the Rain"), changes(seed.values.copy(fromFilename = true), old, seed))
        assertEquals(TagPatch(title = "Outra"), changes(seed.values.copy(fromFilename = true), old, seed, "Outra.mp3"))
    }
    @Test fun existingInvalidTagDoesNotBlockUnrelatedEdit() {
        val old = song.copy(track = "desconhecida")
        val result = changes(old.copy(album = "Novo"), old)
        assertEquals(TagPatch(album = "Novo"), result)
        result.validate()
    }
    @Test fun cleanIsExplicitAndWorksOnMixedText() {
        val first = song.copy(artist = " a-ha  ")
        val second = song.copy(artist = "Outro   artista")
        val seed = MetadataFormRules.seed(listOf(first, second))
        assertEquals(TagPatch(), changes(seed.values, first, seed))
        assertEquals(TagPatch(artist = "a-ha"), changes(seed.values.copy(clean = true), first, seed))
        assertEquals(TagPatch(artist = "Outro artista"), changes(seed.values.copy(clean = true), second, seed))
    }
}
