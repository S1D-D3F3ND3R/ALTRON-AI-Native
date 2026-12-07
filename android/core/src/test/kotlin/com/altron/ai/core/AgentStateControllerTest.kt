package com.altron.ai.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AgentStateControllerTest {

    @Test
    fun `full six state lifecycle and safety gate lock behave deterministically`() {
        val controller = AgentStateController()
        assertEquals(AgentState.OFF, controller.state.value)

        controller.enableStandby()
        assertEquals(AgentState.STANDBY, controller.state.value)

        controller.startListening()
        assertEquals(AgentState.LISTENING, controller.state.value)

        controller.startThinking()
        assertEquals(AgentState.THINKING, controller.state.value)

        val request = SafetyGateRequest(
            actionName = "send_whatsapp_message",
            summary = "Send WhatsApp message to Papa",
            targetAppOrResource = "WhatsApp",
            parameters = mapOf("recipient" to "Papa", "message" to "Reached safely")
        )
        controller.enterSafetyGate(request)
        assertEquals(AgentState.SAFETY_GATE, controller.state.value)

        // Ensure normal transitions cannot bypass an active Safety Gate
        controller.startThinking()
        assertEquals(AgentState.SAFETY_GATE, controller.state.value)

        val resolved = controller.resolveSafetyGate()
        assertEquals(request.id, resolved?.id)
        assertNull(controller.pendingSafetyGate.value)
        assertEquals(AgentState.STANDBY, controller.state.value)

        controller.startSpeaking()
        assertEquals(AgentState.SPEAKING, controller.state.value)

        // Barge-in test
        controller.interruptSpeech(resumeListening = true)
        assertEquals(AgentState.LISTENING, controller.state.value)

        // Hard kill switch
        controller.killSwitchOff()
        assertEquals(AgentState.OFF, controller.state.value)
    }
}
