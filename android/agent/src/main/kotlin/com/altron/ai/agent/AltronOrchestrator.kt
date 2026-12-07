package com.altron.ai.agent

import com.altron.ai.core.AgentStateController
import com.altron.ai.core.DeviceHardwareProfile
import com.altron.ai.core.ExecutionPath
import com.altron.ai.core.PermissionTier
import com.altron.ai.core.SafetyGateDecision
import com.altron.ai.core.SafetyGateRequest
import com.altron.ai.domain.AuditLogEntry
import com.altron.ai.domain.ChatMessage
import com.altron.ai.domain.ConversationRepository
import com.altron.ai.domain.FastPathIntentParser
import com.altron.ai.domain.MessageRole
import com.altron.ai.domain.ParsedCommand
import com.altron.ai.integrations.AndroidActionExecutor
import com.altron.ai.voice.AndroidSpeechController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Coordinates the 6-stage runtime pipeline:
 * Input -> Fast Path vs Agent Path -> Zero-Trust Permission Gate -> Verified Execution -> Speech -> Local Commit.
 */
class AltronOrchestrator(
    val stateController: AgentStateController,
    val repository: ConversationRepository,
    private val actionExecutor: AndroidActionExecutor,
    private val speechController: AndroidSpeechController,
    val hardwareProfile: DeviceHardwareProfile,
    private val brainEngine: LocalBrainEngine = Phase1DeterministicBrain()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _voiceRepliesEnabled = MutableStateFlow(true)
    val voiceRepliesEnabled: StateFlow<Boolean> = _voiceRepliesEnabled.asStateFlow()

    private var pendingCommand: ParsedCommand? = null

    fun setVoiceRepliesEnabled(enabled: Boolean) {
        _voiceRepliesEnabled.value = enabled
        if (!enabled) {
            speechController.stopImmediately()
            stateController.interruptSpeech(resumeListening = false)
        }
    }

    fun interruptSpeech(resumeListening: Boolean = false) {
        speechController.stopImmediately()
        stateController.interruptSpeech(resumeListening)
    }

    fun submitUserInput(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return

        scope.launch {
            val startTime = System.currentTimeMillis()
            repository.saveMessage(
                ChatMessage(
                    role = MessageRole.USER,
                    content = text,
                    executionPath = ExecutionPath.FAST_PATH
                )
            )

            stateController.startThinking()
            val parsed = FastPathIntentParser.parse(text)

            // Hard Tier 2 Zero-Trust Gate — NEVER auto-execute high-impact or external actions
            if (parsed.tier == PermissionTier.TIER_2_HIGH_IMPACT) {
                pendingCommand = parsed
                val gateRequest = buildSafetyGateRequest(parsed)
                stateController.enterSafetyGate(gateRequest)
                return@launch
            }

            val (replyText, path, auditAction) = executeSafeOrReversibleCommand(parsed)
            val elapsed = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)

            if (auditAction != null) {
                repository.saveAuditLog(
                    AuditLogEntry(
                        actionName = auditAction,
                        summary = replyText,
                        tier = parsed.tier,
                        status = "EXECUTED"
                    )
                )
            }

            commitAndSpeakReply(replyText, path, elapsed)
        }
    }

    fun handleSafetyGateDecision(decision: SafetyGateDecision) {
        scope.launch {
            val gate = stateController.resolveSafetyGate() ?: return@launch
            val cmd = pendingCommand
            pendingCommand = null

            val reply = when (decision) {
                SafetyGateDecision.DENIED -> {
                    repository.saveAuditLog(
                        AuditLogEntry(
                            actionName = gate.actionName,
                            summary = "Denied by user: ${gate.summary}",
                            tier = PermissionTier.TIER_2_HIGH_IMPACT,
                            status = "DENIED"
                        )
                    )
                    "Action blocked at Tactical Safety Gate: ${gate.summary}. Nothing was modified."
                }

                SafetyGateDecision.APPROVED -> {
                    repository.saveAuditLog(
                        AuditLogEntry(
                            actionName = gate.actionName,
                            summary = "Approved by user: ${gate.summary}",
                            tier = PermissionTier.TIER_2_HIGH_IMPACT,
                            status = "APPROVED_PHASE1_DRY_RUN"
                        )
                    )
                    when (cmd) {
                        is ParsedCommand.SendExternalMessage ->
                            "Approved at Safety Gate. Phase 1 does not auto-send external messages without Phase 5 Accessibility/App handoff — no external message was transmitted."
                        is ParsedCommand.DeleteFiles ->
                            "Approved at Safety Gate. Phase 1 protects local storage from unverified file deletion — scoped Storage Access Framework deletion lands in Phase 5."
                        else ->
                            "Approved at Safety Gate."
                    }
                }
            }

            commitAndSpeakReply(reply, ExecutionPath.AGENT_PATH, 12L)
        }
    }

    fun clearHistory() {
        scope.launch {
            repository.clearConversationHistory()
        }
    }

    private suspend fun executeSafeOrReversibleCommand(
        command: ParsedCommand
    ): Triple<String, ExecutionPath, String?> {
        return when (command) {
            is ParsedCommand.SetTimer -> {
                val res = actionExecutor.setTimer(command.seconds, command.label)
                Triple(res.message, ExecutionPath.FAST_PATH, "set_timer")
            }

            is ParsedCommand.SetAlarm -> {
                val res = actionExecutor.setAlarm(command.hour, command.minute, command.label)
                Triple(res.message, ExecutionPath.FAST_PATH, "set_alarm")
            }

            is ParsedCommand.AdjustVolume -> {
                val res = actionExecutor.adjustMediaVolume(command.direction, command.percent)
                Triple(res.message, ExecutionPath.FAST_PATH, "adjust_volume")
            }

            is ParsedCommand.LaunchApp -> {
                val res = actionExecutor.launchInstalledApp(command.appQuery)
                Triple(res.message, ExecutionPath.FAST_PATH, "launch_app")
            }

            is ParsedCommand.QuickNote -> {
                repository.saveQuickNote(command.noteText)
                Triple("Saved local note: \"${command.noteText}\".", ExecutionPath.FAST_PATH, "save_quick_note")
            }

            is ParsedCommand.DraftEmail -> {
                val res = actionExecutor.openEmailDraft(
                    recipientHint = command.recipientHint,
                    subjectHint = command.subjectHint,
                    isProfessional = command.isProfessional
                )
                Triple(res.message, ExecutionPath.AGENT_PATH, "draft_email")
            }

            is ParsedCommand.HardwareStatusQuery -> {
                val summary = buildString {
                    appendLine("Device: ${hardwareProfile.manufacturer} ${hardwareProfile.model} (${hardwareProfile.soc})")
                    appendLine("Memory: ${String.format("%.1f", hardwareProfile.availableRamGb)} GB free / ${String.format("%.1f", hardwareProfile.totalRamGb)} GB total · ${hardwareProfile.cpuCores} CPU cores")
                    appendLine("Target Brain: ${hardwareProfile.recommendedLlmTier}")
                    append("Active Runtime: ${brainEngine.engineName}")
                }
                Triple(summary, ExecutionPath.FAST_PATH, null)
            }

            is ParsedCommand.GeneralConversation -> {
                delay(180)
                val collected = StringBuilder()
                brainEngine.streamResponse(command.raw).collect { chunk ->
                    collected.append(chunk)
                }
                Triple(collected.toString(), ExecutionPath.AGENT_PATH, null)
            }

            is ParsedCommand.DeleteFiles,
            is ParsedCommand.SendExternalMessage -> {
                Triple("Blocked by Safety Gate.", ExecutionPath.AGENT_PATH, null)
            }
        }
    }

    private fun buildSafetyGateRequest(command: ParsedCommand): SafetyGateRequest {
        return when (command) {
            is ParsedCommand.DeleteFiles -> SafetyGateRequest(
                actionName = "delete_local_files",
                summary = "Delete ${command.targetDescription}?",
                targetAppOrResource = "Android Local Storage",
                parameters = mapOf(
                    "operation" to "DELETE",
                    "target" to command.targetDescription,
                    "reversible" to "No"
                )
            )

            is ParsedCommand.SendExternalMessage -> SafetyGateRequest(
                actionName = "send_external_message",
                summary = "Send ${command.channel} message to ${command.recipient}?",
                targetAppOrResource = command.channel,
                parameters = mapOf(
                    "channel" to command.channel,
                    "recipient" to command.recipient,
                    "message" to command.body
                )
            )

            else -> SafetyGateRequest(
                actionName = "high_impact_action",
                summary = "Approve high-impact system operation?",
                targetAppOrResource = "Android OS",
                parameters = emptyMap()
            )
        }
    }

    private suspend fun commitAndSpeakReply(
        replyText: String,
        path: ExecutionPath,
        latencyMs: Long
    ) {
        repository.saveMessage(
            ChatMessage(
                role = MessageRole.ASSISTANT,
                content = replyText,
                executionPath = path,
                latencyMs = latencyMs
            )
        )

        if (_voiceRepliesEnabled.value) {
            speechController.speak(
                text = replyText,
                languageMode = stateController.activeLanguage.value,
                onStart = { stateController.startSpeaking() },
                onComplete = { stateController.returnToRestingState() }
            )
        } else {
            stateController.returnToRestingState()
        }
    }
}
