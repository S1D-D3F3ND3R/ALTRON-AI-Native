package com.altron.ai.voice

/**
 * Mirrors shared-schemas/identity.yaml and shared-schemas/keywords_raw.txt.
 * Enforces the documented distinction between always-on triggers and active-session short triggers.
 */
object WakeWordConfig {
    val alwaysOnTriggers: List<String> = listOf(
        "altron",
        "hey altron",
        "hey al",
        "yo al",
        "arey altron",
        "oye altron"
    )

    val activeSessionTriggers: List<String> = listOf(
        "al",
        "altron"
    )

    fun isValidTrigger(phrase: String, activeConversationOpen: Boolean): Boolean {
        val normalized = phrase.trim().lowercase()
        return if (activeConversationOpen) {
            normalized in alwaysOnTriggers || normalized in activeSessionTriggers
        } else {
            normalized in alwaysOnTriggers
        }
    }
}
