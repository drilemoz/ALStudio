package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class DuplicateQualityRulesTest {
    private fun audio(codec: String = "audio/mpeg", rate: Int? = 320000, hz: Int? = 44100, channels: Int? = 2) = AudioProfile(codec, rate, hz, channels)
    private fun row(id: String, profile: AudioProfile? = audio(), tags: Int = 6, cover: Boolean? = true, album: String = "Album", year: String = "2000", duration: Long = 180000, size: Long = 1000) = DuplicateQualityEntry(id,album,year,duration,size,tags,cover,profile)
    private fun prefer(vararg rows: DuplicateQualityEntry, kind: DuplicateKind = DuplicateKind.POSSIBLE) = DuplicateQualityRules.preference(kind,rows.toList())?.id
    @Test fun sameCodecHigherReportedBitrate() { assertEquals("a",prefer(row("a"),row("b",audio(rate=128000)))) }
    @Test fun differentLossyCodecsNotComparable() { assertNull(prefer(row("a"),row("b",audio("audio/mp4a-latm",128000)))) }
    @Test fun losslessIsConditionalPreference() { assertEquals("b",prefer(row("a"),row("b",audio("audio/flac",null)))) }
    @Test fun multipleLosslessNotRankedByBitrate() { assertNull(prefer(row("a",audio("audio/flac",900000)),row("b",audio("audio/flac",800000)))) }
    @Test fun bitrateUnknownNoGuess() { assertNull(prefer(row("a"),row("b",audio(rate=null)))) }
    @Test fun unknownCodecNoGuess() { assertNull(prefer(row("a",audio("audio/unknown")),row("b",audio("audio/flac")))) }
    @Test fun missingProfileNoGuess() { assertNull(prefer(row("a"),row("b",null))) }
    @Test fun differingChannelsOrSampleRateNoGuess() { assertNull(prefer(row("a"),row("b",audio(channels=1)))); assertNull(prefer(row("a"),row("b",audio(hz=48000)))) }
    @Test fun differingEditionsNoGuess() { assertNull(prefer(row("a"),row("b",audio(rate=128000),album="Outro"))); assertNull(prefer(row("a"),row("b",audio(rate=128000),year="2001"))) }
    @Test fun durationGuard() { assertNull(prefer(row("a"),row("b",audio(rate=128000),duration=181001))); assertNull(prefer(row("a"),row("b",duration=0))) }
    @Test fun fileSizeDoesNotRank() { assertNull(prefer(row("a",size=99999),row("b",size=1))) }
    @Test fun identicalPayloadPrefersTagsNotBitrate() { assertEquals("b",prefer(row("a",tags=2),row("b",audio(rate=128000),tags=6),kind=DuplicateKind.MP3)) }
    @Test fun coverBreaksMetadataTieOnlyWhenKnown() { assertEquals("a",prefer(row("a"),row("b",cover=false),kind=DuplicateKind.EXACT)); assertNull(prefer(row("a"),row("b",cover=null),kind=DuplicateKind.EXACT)) }
    @Test fun tiesAndRepeatedIdsNoWinner() { assertNull(prefer(row("a"),row("b"),kind=DuplicateKind.EXACT)); assertNull(prefer(row("a"),row("a"))) }
    @Test fun tagsCountNonblankFields() { assertEquals(3,DuplicateQualityRules.tagCount("a","b"," ","", "c", "")) }
    @Test fun fiveThousandCandidates() { val rows=(0 until 5000).map { row("$it",audio(rate=128000+it)) }; assertEquals("4999",DuplicateQualityRules.preference(DuplicateKind.POSSIBLE,rows)?.id) }
}
