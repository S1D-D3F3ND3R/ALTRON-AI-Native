package com.altron.ai.agent

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Runtime abstraction for Phase 2 on-device inference:
 * - Primary: Google LiteRT-LM (com.google.ai.edge.litertlm:litertlm-android:0.18.0) with Gemma 4 E2B/E4B
 * - Fallback: llama.cpp ARM64 NEON NDK
 *
 * Manages on-demand loading and 2-3 minute idle auto-unload.
 */
interface LocalBrainEngine {
    val engineName: String
    val isModelLoaded: Boolean
    suspend fun loadModel(modelAbsolutePath: String): Boolean
    suspend fun unloadModel()
    fun streamResponse(prompt: String): Flow<String>
}

/**
 * Phase 1 honest deterministic brain.
 * Clearly communicates that Phase 2 LiteRT-LM Gemma 4 weights are not loaded yet
 * instead of pretending a local neural LLM is running.
 */
class Phase1DeterministicBrain : LocalBrainEngine {
    override val engineName: String = "Phase 1 Deterministic Engine (LiteRT-LM Gemma 4 scheduled for Phase 2)"
    override val isModelLoaded: Boolean = false

    override suspend fun loadModel(modelAbsolutePath: String): Boolean = false

    override suspend fun unloadModel() = Unit

    override fun streamResponse(prompt: String): Flow<String> = flow {
        val lower = prompt.lowercase()
        val response = when {
            lower.contains("namaskar") || lower.contains("kasa ahes") || lower.contains("marathi") ->
                "Namaskar! Mi A.L.T.R.O.N. (AL) aahe. Phase 1 madhe mi Fast Path Android commands (timer, alarm, volume, app launch, email draft, Safety Gate) chalvu shakto. Phase 2 madhe offline Gemma 4 brain integrate honar aahe."
            lower.contains("namaste") || lower.contains("kaise ho") || lower.contains("hindi") ->
                "Namaste! Main A.L.T.R.O.N. (AL) hoon. Phase 1 mein aap timer, alarm, volume, app launch, quick note aur Safety Gate test kar sakte hain. Offline Gemma 4 LLM Phase 2 mein load hoga."
            lower.contains("help") || lower.contains("what can you do") ->
                "Phase 1 local commands active right now:
• "Set a timer for 5 minutes"
• "Set media volume to 70%"
• "Open Maps" / "Open WhatsApp"
• "Note: review deployment checklist"
• "Write an email to my manager about deployment"
• "Delete temp files" or "Send WhatsApp to Papa" (triggers Tactical Amber Safety Gate)"
            else ->
                "A.L.T.R.O.N. Phase 1 received your message locally and saved it to on-device SQLite. Deterministic Fast Path intents (timers, alarms, volume, apps, notes, drafts, Safety Gate) are active now; offline Gemma 4 LiteRT-LM reasoning joins in Phase 2."
        }
        emit(response)
    }
}
