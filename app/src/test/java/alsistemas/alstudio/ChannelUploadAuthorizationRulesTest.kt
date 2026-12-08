package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ChannelUploadAuthorizationRulesTest {
    private val rules = ChannelUploadAuthorizationRules
    private val channel = "UC" + "a".repeat(22)
    @Test fun requiresLinkedSelectedYouTubeChannel() {
        assertTrue(rules.eligible(channel, true, true))
        assertFalse(rules.eligible(null, true, true))
        assertFalse(rules.eligible("bad", true, true))
        assertFalse(rules.eligible(channel, false, true))
        assertFalse(rules.eligible(channel, true, false))
    }
    @Test fun requiresBothGrantedScopesAndValidToken() {
        assertTrue(rules.granted(rules.scopes, "token"))
        assertFalse(rules.granted(listOf(rules.UPLOAD_SCOPE), "token"))
        assertFalse(rules.granted(listOf(rules.READ_SCOPE), "token"))
        assertFalse(rules.granted(rules.scopes, null))
        assertFalse(rules.granted(rules.scopes, ""))
        assertFalse(rules.granted(rules.scopes, "a\nb"))
    }
}
