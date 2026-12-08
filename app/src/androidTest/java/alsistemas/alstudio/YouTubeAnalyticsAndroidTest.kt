package alsistemas.alstudio

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class YouTubeAnalyticsAndroidTest {
    private val start = LocalDate.parse("2026-12-01")
    private val end = LocalDate.parse("2026-12-07")
    private fun json(rows: String) = JSONObject("""{"columnHeaders":[{"name":"day"},{"name":"views"},{"name":"estimatedMinutesWatched"},{"name":"averageViewDuration"},{"name":"averageViewPercentage"},{"name":"subscribersGained"},{"name":"subscribersLost"}],"rows":$rows}""")
    @Test fun missingDaysAndMetricsAreNotZeros() {
        val result = YouTubeAnalyticsClient.parse(json("""[["2026-12-02",100,10,6,110.5,4,0],["2026-12-01",null,0,null,null,0,0]]"""), start, end)
        assertEquals(2, result.rows.size)
        assertEquals(100L, result.rows.first().views!!)
        assertEquals(110.5, result.rows.first().percentage!!, 0.001)
        assertNull(result.rows.last().views)
        assertEquals(0L, result.rows.last().minutes!!)
    }
    @Test fun rejectsDuplicateOrOutOfRangeDays() {
        val duplicate = json("""[["2026-12-02",1,2,3,4,5,6],["2026-12-02",1,2,3,4,5,6]]""")
        val outside = json("""[["2026-11-30",1,2,3,4,5,6]]""")
        assertTrue(runCatching { YouTubeAnalyticsClient.parse(duplicate, start, end) }.isFailure)
        assertTrue(runCatching { YouTubeAnalyticsClient.parse(outside, start, end) }.isFailure)
    }
    private fun periodJson(rows: String, video: Boolean = false): JSONObject {
        val names = (if (video) listOf("video") else emptyList()) + listOf("views", "estimatedMinutesWatched", "averageViewDuration", "averageViewPercentage", "subscribersGained", "subscribersLost")
        return JSONObject().put("columnHeaders", org.json.JSONArray(names.map { JSONObject().put("name", it) })).put("rows", org.json.JSONArray(rows))
    }
    @Test fun summaryUsesOfficialValuesAndPreservesNull() {
        val row = YouTubeAnalyticsClient.parsePeriod(periodJson("[[100,10,6,110.5,null,0]]"), start, end, AnalyticsReportKind.SUMMARY).rows.single()
        assertEquals(100L, row.views!!); assertNull(row.gained); assertEquals(0L,row.lost!!); assertEquals(110.5,row.percentage!!,0.001)
    }
    @Test fun validatesVideoIdsAndDuplicates() {
        val valid = periodJson("""[["abcdefghijk",1,2,3,4,5,6]]""",true)
        assertEquals("abcdefghijk", YouTubeAnalyticsClient.parsePeriod(valid,start,end,AnalyticsReportKind.VIDEOS).rows.single().videoId)
        val repeated = periodJson("""[["abcdefghijk",1,2,3,4,5,6],["abcdefghijk",1,2,3,4,5,6]]""",true)
        assertTrue(runCatching { YouTubeAnalyticsClient.parsePeriod(repeated,start,end,AnalyticsReportKind.VIDEOS) }.isFailure)
    }
}
