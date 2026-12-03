package alsistemas.uaicortes

import org.junit.Assert.*
import org.junit.Test

class GeminiBatchPolicyTest {
    @Test fun requiresTwoToEightNonEmptyLines() {
        assertEquals(listOf("Cena A", "Cena B"), GeminiBatchPolicy.prompts(" Cena A \n\n Cena B\n"))
        assertThrows(IllegalArgumentException::class.java) { GeminiBatchPolicy.prompts("único") }
        assertThrows(IllegalArgumentException::class.java) {
            GeminiBatchPolicy.prompts((1..9).joinToString("\n") { "Cena $it" })
        }
    }
    @Test fun rejectsOversizedAndUnsupportedModels() {
        assertThrows(IllegalArgumentException::class.java) {
            GeminiBatchPolicy.prompts("x".repeat(1001) + "\n" + "mais um")
        }
        assertEquals("gemini-2.5-flash", GeminiBatchPolicy.model(" gemini-2.5-flash "))
        assertThrows(IllegalArgumentException::class.java) {
            GeminiBatchPolicy.model("gemini-2.5-flash-tts")
        }
        assertThrows(IllegalArgumentException::class.java) {
            GeminiBatchPolicy.model("../../other")
        }
    }
    @Test fun remoteIdPreventsArbitraryUrlsAndPaths() {
        assertEquals("batches/123-AB_cd", GeminiBatchPolicy.jobName(" batches/123-AB_cd "))
        assertThrows(IllegalArgumentException::class.java) {
            GeminiBatchPolicy.jobName("https://attacker.example/")
        }
        assertThrows(IllegalArgumentException::class.java) { GeminiBatchPolicy.jobName("batches/../../") }
    }
    @Test fun readsOperationsAndContinuationToken() {
        val page = org.json.JSONObject("""{"operations":[{"name":"batches/abc"}],"nextPageToken":"a+b="}""")
        assertEquals(listOf("batches/abc") to "a+b=", GeminiBatchClient.parseJobPage(page))
        assertEquals(emptyList<String>() to "", GeminiBatchClient.parseJobPage(org.json.JSONObject()))
    }
    @Test fun restStatesMatchStoredStates() {
        for (state in listOf("SUCCEEDED", "FAILED", "EXPIRED", "RUNNING", "PENDING", "CANCELLED")) {
            assertEquals(GeminiBatchPolicy.status("JOB_STATE_$state"), GeminiBatchPolicy.status("BATCH_STATE_$state"))
        }
    }
    @Test fun stateNeverPromisesReadyForUnknownResult() {
        assertEquals("Envio incerto: revisar", GeminiBatchPolicy.status("REVIEW"))
        assertEquals("Concluído", GeminiBatchPolicy.status("JOB_STATE_SUCCEEDED"))
        assertEquals("Aguardando consulta", GeminiBatchPolicy.status("unknown"))
    }
}
