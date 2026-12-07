package com.altron.ai.voice

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WakeWordConfigTest {

    @Test
    fun `bare short trigger al is rejected in always-on standby but allowed in active session`() {
        assertFalse(WakeWordConfig.isValidTrigger("al", activeConversationOpen = false))
        assertTrue(WakeWordConfig.isValidTrigger("al", activeConversationOpen = true))
        assertTrue(WakeWordConfig.isValidTrigger("hey al", activeConversationOpen = false))
        assertTrue(WakeWordConfig.isValidTrigger("arey altron", activeConversationOpen = false))
        assertTrue(WakeWordConfig.isValidTrigger("oye altron", activeConversationOpen = false))
    }
}
