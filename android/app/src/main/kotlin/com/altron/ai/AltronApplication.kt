package com.altron.ai

import android.app.Application
import com.altron.ai.agent.AltronOrchestrator
import com.altron.ai.agent.Phase1DeterministicBrain
import com.altron.ai.core.AgentStateController
import com.altron.ai.core.DeviceHardwareProfile
import com.altron.ai.data.LocalConversationRepository
import com.altron.ai.integrations.AndroidActionExecutor
import com.altron.ai.voice.AndroidSpeechController

/**
 * Lightweight, zero-overhead singleton container for A.L.T.R.O.N. (AL).
 * Keeps state shared cleanly across MainActivity, Quick Settings Tile, and Foreground Service.
 */
class AltronApplication : Application() {

    lateinit var stateController: AgentStateController
        private set

    lateinit var orchestrator: AltronOrchestrator
        private set

    override fun onCreate() {
        super.onCreate()
        stateController = AgentStateController()
        val repository = LocalConversationRepository(this)
        val actionExecutor = AndroidActionExecutor(this)
        val speechController = AndroidSpeechController(this)
        val hardwareProfile = DeviceHardwareProfile.detect(this)

        orchestrator = AltronOrchestrator(
            stateController = stateController,
            repository = repository,
            actionExecutor = actionExecutor,
            speechController = speechController,
            hardwareProfile = hardwareProfile,
            brainEngine = Phase1DeterministicBrain()
        )
    }
}
