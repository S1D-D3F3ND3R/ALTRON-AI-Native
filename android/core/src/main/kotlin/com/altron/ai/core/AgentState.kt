package com.altron.ai.core

/**
 * Six authoritative visual and runtime states of A.L.T.R.O.N. (AL).
 * Every OpticalCore visual form maps 1:1 to this enum.
 */
enum class AgentState(val label: String, val accentHex: Long) {
    OFF("OFF", AltronThemeTokens.STATE_OFF),
    STANDBY("STANDBY", AltronThemeTokens.STATE_STANDBY),
    LISTENING("LISTENING", AltronThemeTokens.STATE_LISTENING),
    THINKING("THINKING", AltronThemeTokens.STATE_THINKING),
    SPEAKING("SPEAKING", AltronThemeTokens.STATE_SPEAKING),
    SAFETY_GATE("SAFETY GATE", AltronThemeTokens.STATE_SAFETY_GATE)
}

enum class LanguageMode(val code: String, val displayLabel: String) {
    AUTO("MR · HI · EN", "Auto Trilingual"),
    MARATHI("MR", "Marathi"),
    HINDI("HI", "Hindi"),
    ENGLISH("EN", "English")
}

enum class ExecutionPath(val tag: String) {
    FAST_PATH("FAST PATH"),
    AGENT_PATH("AGENT PATH"),
    SYSTEM("SYSTEM")
}

enum class PermissionTier(val level: Int, val title: String) {
    TIER_0_READ_ONLY(0, "Tier 0 · Read-Only & Safe"),
    TIER_1_REVERSIBLE(1, "Tier 1 · Reversible State Change"),
    TIER_2_HIGH_IMPACT(2, "Tier 2 · High-Impact & External")
}
