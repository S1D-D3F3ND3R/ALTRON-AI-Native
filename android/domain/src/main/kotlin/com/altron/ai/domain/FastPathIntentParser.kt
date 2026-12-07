package com.altron.ai.domain

import com.altron.ai.core.PermissionTier

/**
 * Deterministic sub-500ms Tier 1 Fast Path intent parser.
 * Also detects Tier 2 high-impact/external commands so they are intercepted
 * by the Tactical Amber Safety Gate before touching any external system.
 */
sealed class ParsedCommand(val tier: PermissionTier) {
    data class SetTimer(val seconds: Int, val label: String) : ParsedCommand(PermissionTier.TIER_0_READ_ONLY)
    data class SetAlarm(val hour: Int, val minute: Int, val label: String) : ParsedCommand(PermissionTier.TIER_1_REVERSIBLE)
    data class AdjustVolume(val direction: VolumeDirection, val percent: Int? = null) : ParsedCommand(PermissionTier.TIER_0_READ_ONLY)
    data class LaunchApp(val appQuery: String) : ParsedCommand(PermissionTier.TIER_1_REVERSIBLE)
    data class QuickNote(val noteText: String) : ParsedCommand(PermissionTier.TIER_1_REVERSIBLE)
    data class DraftEmail(val recipientHint: String, val subjectHint: String, val isProfessional: Boolean) : ParsedCommand(PermissionTier.TIER_1_REVERSIBLE)
    data class SendExternalMessage(val channel: String, val recipient: String, val body: String) : ParsedCommand(PermissionTier.TIER_2_HIGH_IMPACT)
    data class DeleteFiles(val targetDescription: String) : ParsedCommand(PermissionTier.TIER_2_HIGH_IMPACT)
    data class HardwareStatusQuery(val raw: String) : ParsedCommand(PermissionTier.TIER_0_READ_ONLY)
    data class GeneralConversation(val raw: String) : ParsedCommand(PermissionTier.TIER_0_READ_ONLY)
}

enum class VolumeDirection { UP, DOWN, MUTE, SET_PERCENT }

object FastPathIntentParser {

    private val timerRegex = Regex("(?i)(?:set\s+(?:a\s+)?)?timer\s+(?:for\s+)?(\d+)\s*(sec|second|seconds|min|minute|minutes|hr|hour|hours)")
    private val alarmRegex = Regex("(?i)(?:set\s+(?:an\s+)?)?alarm\s+(?:for\s+|at\s+)?(\d{1,2})(?::(\d{2}))?\s*(am|pm)?")
    private val volumePercentRegex = Regex("(?i)(?:set\s+)?(?:media\s+)?volume\s+(?:to\s+)?(\d{1,3})\s*%?")
    private val launchAppRegex = Regex("(?i)^(?:open|launch|start)\s+([a-zA-Z0-9 ._-]+)$")
    private val noteRegex = Regex("(?i)^(?:note|take a note|remember note|save note)\s*[:\-]?\s*(.+)$")
    private val deleteRegex = Regex("(?i)(?:delete|remove|wipe|erase)\s+(.+)")
    private val sendWhatsappRegex = Regex("(?i)(?:send|bhej|pathav)\s+(?:a\s+)?(?:whatsapp|sms|message)\s+(?:to\s+)?([a-zA-Z0-9 _]+?)(?:\s+(?:saying|that|:)\s+(.+))?$")
    private val emailDraftRegex = Regex("(?i)(?:write|draft|prepare)\s+(?:an?\s+)?email\s+(?:to|for)\s+([a-zA-Z0-9 _]+?)(?:\s+about\s+(.+))?$")
    private val sendEmailRegex = Regex("(?i)^send\s+(?:an?\s+)?email\s+(?:to|for)\s+([a-zA-Z0-9 ._@]+)(?:\s+about\s+(.+))?$")

    fun parse(input: String): ParsedCommand {
        val text = input.trim()
        val lower = text.lowercase()

        // Tier 2 high-impact detections FIRST — never bypass Safety Gate
        deleteRegex.find(text)?.let { match ->
            return ParsedCommand.DeleteFiles(match.groupValues[1].trim())
        }

        sendWhatsappRegex.find(text)?.let { match ->
            val recipient = match.groupValues[1].trim()
            val body = match.groupValues[2].trim().ifEmpty { "(message body to confirm)" }
            return ParsedCommand.SendExternalMessage("WhatsApp / SMS", recipient, body)
        }

        sendEmailRegex.find(text)?.let { match ->
            val recipient = match.groupValues[1].trim()
            val subject = match.groupValues[2].trim().ifEmpty { "Quick update" }
            return ParsedCommand.SendExternalMessage("Email", recipient, subject)
        }

        // Tier 0 / Tier 1 Fast Path deterministic intents
        timerRegex.find(text)?.let { match ->
            val qty = match.groupValues[1].toIntOrNull() ?: 1
            val unit = match.groupValues[2].lowercase()
            val seconds = when {
                unit.startsWith("hr") || unit.startsWith("hour") -> qty * 3600
                unit.startsWith("min") -> qty * 60
                else -> qty
            }
            return ParsedCommand.SetTimer(seconds, "ALTRON Timer")
        }

        alarmRegex.find(text)?.let { match ->
            var hour = match.groupValues[1].toIntOrNull() ?: 7
            val minute = match.groupValues[2].toIntOrNull() ?: 0
            val amPm = match.groupValues[3].lowercase()
            if (amPm == "pm" && hour in 1..11) hour += 12
            if (amPm == "am" && hour == 12) hour = 0
            return ParsedCommand.SetAlarm(hour.coerceIn(0, 23), minute.coerceIn(0, 59), "ALTRON Alarm")
        }

        if (lower.contains("mute volume") || lower == "mute") {
            return ParsedCommand.AdjustVolume(VolumeDirection.MUTE)
        }
        if (lower.contains("volume up") || lower.contains("increase volume")) {
            return ParsedCommand.AdjustVolume(VolumeDirection.UP)
        }
        if (lower.contains("volume down") || lower.contains("decrease volume") || lower.contains("lower volume")) {
            return ParsedCommand.AdjustVolume(VolumeDirection.DOWN)
        }
        volumePercentRegex.find(text)?.let { match ->
            val pct = (match.groupValues[1].toIntOrNull() ?: 50).coerceIn(0, 100)
            return ParsedCommand.AdjustVolume(VolumeDirection.SET_PERCENT, pct)
        }

        emailDraftRegex.find(text)?.let { match ->
            val recipient = match.groupValues[1].trim()
            val topic = match.groupValues[2].trim().ifEmpty { "Follow-up" }
            val isPro = recipient.lowercase().let {
                it.contains("manager") || it.contains("boss") || it.contains("colleague") || it.contains("client") || it.contains("team")
            }
            return ParsedCommand.DraftEmail(recipient, topic, isPro)
        }

        noteRegex.find(text)?.let { match ->
            return ParsedCommand.QuickNote(match.groupValues[1].trim())
        }

        launchAppRegex.find(text)?.let { match ->
            return ParsedCommand.LaunchApp(match.groupValues[1].trim())
        }

        if (lower.contains("hardware") || lower.contains("device status") || lower.contains("ram") || lower.contains("model status")) {
            return ParsedCommand.HardwareStatusQuery(text)
        }

        return ParsedCommand.GeneralConversation(text)
    }
}
