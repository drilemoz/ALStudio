package alsistemas.uaicortes.music

import org.junit.Assert.*
import org.junit.Test

class PlaybackRulesTest {
    private val a="content://provider/a"
    private val b="content://provider/b"
    @Test fun localSourcesOnly() { assertTrue(PlaybackRules.isLocalId(a)); assertFalse(PlaybackRules.isLocalId("https://host/a")); assertFalse(PlaybackRules.isLocalId("content:///a")); assertFalse(PlaybackRules.isLocalId("file:///a")) }
    @Test fun filteredQueueOrder() { assertEquals(listOf(a,b),PlaybackRules.queueIds(listOf(a,b),b)) }
    @Test fun deduplicateQueue() { assertEquals(listOf(a,b),PlaybackRules.queueIds(listOf(a,b,a),a)) }
    @Test fun missingSelectedUsesSingle() { assertEquals(listOf(b),PlaybackRules.queueIds(listOf(a),b)) }
    @Test fun rejectsInvalidSelection() { assertEquals(emptyList<String>(),PlaybackRules.queueIds(listOf(a),"https://host/a")) }
    @Test fun appendNoDuplicates() { assertEquals(listOf(b),PlaybackRules.appendIds(listOf(a),listOf(a,b,b))) }
    @Test fun queueThousand() { val ids=(0 until 1000).map { "content://provider/$it" }; assertEquals(ids,PlaybackRules.queueIds(ids,ids[715])); assertEquals(715,PlaybackRules.queueIds(ids,ids[715]).indexOf(ids[715])) }
    @Test fun timeLabels() { assertEquals("0:00",PlaybackRules.time(-1)); assertEquals("3:05",PlaybackRules.time(185000)); assertEquals("1:01:01",PlaybackRules.time(3661000)) }
    @Test fun seekBounds() { assertEquals(0L,PlaybackRules.seek(-1,200)); assertEquals(200L,PlaybackRules.seek(201,200)); assertEquals(0L,PlaybackRules.seek(200,0)); assertEquals(100L,PlaybackRules.seek(100,200)) }
    @Test fun repeatCycle() { assertEquals(2,PlaybackRules.nextRepeat(0)); assertEquals(1,PlaybackRules.nextRepeat(2)); assertEquals(0,PlaybackRules.nextRepeat(1)) }
}
