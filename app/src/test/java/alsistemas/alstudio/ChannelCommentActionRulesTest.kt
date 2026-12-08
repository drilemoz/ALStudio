package alsistemas.alstudio

import org.junit.Assert.*
import org.junit.Test

class ChannelCommentActionRulesTest {
    private val channel = "UC" + "a".repeat(22)
    private val other = "UC" + "b".repeat(22)
    @Test fun rejectsAmbiguousOrWrongOwner() {
        assertTrue(ChannelCommentActionRules.owns(channel, listOf(channel)))
        assertFalse(ChannelCommentActionRules.owns(channel, listOf(other)))
        assertFalse(ChannelCommentActionRules.owns(channel, listOf(channel, other)))
        assertFalse(ChannelCommentActionRules.owns(channel, emptyList()))
    }
    @Test fun checksExactTopLevelComment() {
        assertTrue(ChannelCommentActionRules.target(channel, "abc", channel, "abc", ""))
        assertFalse(ChannelCommentActionRules.target(channel, "abc", other, "abc", ""))
        assertFalse(ChannelCommentActionRules.target(channel, "abc", channel, "other", ""))
        assertFalse(ChannelCommentActionRules.target(channel, "abc", channel, "abc", "parent"))
    }
    @Test fun validatesTextAndEndpoints() {
        assertTrue(ChannelCommentActionRules.replyText("Olá!\nObrigado."))
        assertFalse(ChannelCommentActionRules.replyText("  "))
        assertFalse(ChannelCommentActionRules.replyText("a".repeat(10001)))
        assertFalse(ChannelCommentActionRules.replyText("a\u0000"))
        assertTrue(ChannelCommentActionRules.reject("abc").endsWith("moderationStatus=rejected&banAuthor=false"))
        assertTrue(runCatching { ChannelCommentActionRules.reject("x&banAuthor=true") }.isFailure)
        assertTrue(ChannelCommentActionRules.replies("abc", "a+b&c").contains("pageToken=a%2Bb%26c"))
    }
}
