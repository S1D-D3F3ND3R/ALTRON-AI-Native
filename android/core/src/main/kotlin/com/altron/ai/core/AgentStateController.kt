package com.altron.ai.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single source of truth for A.L.T.R.O.N.'s runtime state machine.
 * Drives both the OpticalCore UI and the Android Foreground Microphone Service.
 */
class AgentStateController {

    private val _state = MutableStateFlow(AgentState.OFF)
    val state: StateFlow<AgentState> = _state.asStateFlow()

    private val _backgroundListeningEnabled = MutableStateFlow(false)
    val backgroundListeningEnabled: StateFlow<Boolean> = _backgroundListeningEnabled.asStateFlow()

    private val _audioLevel = MutableStateFlow(0f)
    val audioLevel: StateFlow<Float> = _audioLevel.asStateFlow()

    private val _activeLanguage = MutableStateFlow(LanguageMode.AUTO)
    val activeLanguage: StateFlow<LanguageMode> = _activeLanguage.asStateFlow()

    private val _pendingSafetyGate = MutableStateFlow<SafetyGateRequest?>(null)
    val pendingSafetyGate: StateFlow<SafetyGateRequest?> = _pendingSafetyGate.asStateFlow()

    private var stateBeforeSafetyGate: AgentState = AgentState.STANDBY

    fun enableStandby() {
        _backgroundListeningEnabled.value = true
        if (_pendingSafetyGate.value == null) {
            _state.value = AgentState.STANDBY
        }
        _audioLevel.value = 0f
    }

    fun killSwitchOff() {
        _backgroundListeningEnabled.value = false
        _pendingSafetyGate.value = null
        _audioLevel.value = 0f
        _state.value = AgentState.OFF
    }

    fun startListening() {
        if (_pendingSafetyGate.value != null) return
        _state.value = AgentState.LISTENING
    }

    fun startThinking() {
        if (_pendingSafetyGate.value != null) return
        _audioLevel.value = 0f
        _state.value = AgentState.THINKING
    }

    fun startSpeaking() {
        if (_pendingSafetyGate.value != null) return
        _state.value = AgentState.SPEAKING
    }

    /**
     * Barge-in: interrupts active speech immediately and transitions into listening or standby.
     */
    fun interruptSpeech(resumeListening: Boolean = false) {
        if (_state.value == AgentState.SPEAKING) {
            _audioLevel.value = 0f
            _state.value = if (resumeListening) {
                AgentState.LISTENING
            } else {
                restingState()
            }
        }
    }

    fun enterSafetyGate(request: SafetyGateRequest) {
        stateBeforeSafetyGate = restingState()
        _pendingSafetyGate.value = request
        _audioLevel.value = 0f
        _state.value = AgentState.SAFETY_GATE
    }

    fun resolveSafetyGate(): SafetyGateRequest? {
        val current = _pendingSafetyGate.value
        _pendingSafetyGate.value = null
        _state.value = stateBeforeSafetyGate
        return current
    }

    fun returnToRestingState() {
        if (_pendingSafetyGate.value != null) return
        _audioLevel.value = 0f
        _state.value = restingState()
    }

    fun updateAudioLevel(normalizedLevel: Float) {
        _audioLevel.value = normalizedLevel.coerceIn(0f, 1f)
    }

    fun setLanguageMode(mode: LanguageMode) {
        _activeLanguage.value = mode
    }

    private fun restingState(): AgentState {
        return if (_backgroundListeningEnabled.value) AgentState.STANDBY else AgentState.OFF
    }
}
