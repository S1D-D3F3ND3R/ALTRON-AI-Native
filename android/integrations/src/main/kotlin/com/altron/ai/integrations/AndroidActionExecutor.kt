package com.altron.ai.integrations

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.provider.AlarmClock
import com.altron.ai.domain.VolumeDirection

data class ActionResult(
    val verified: Boolean,
    val message: String
)

/**
 * Executes verified native Android operations via official APIs and Intents.
 * Never claims an action succeeded unless Android actually resolves/executes it.
 */
class AndroidActionExecutor(
    private val context: Context,
    private val router: CommunicationRouter = CommunicationRouter()
) {

    fun setTimer(seconds: Int, label: String): ActionResult {
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchVerifiedIntent(
            intent = intent,
            successMessage = "Timer handoff opened for ${formatSeconds(seconds)}."
        )
    }

    fun setAlarm(hour: Int, minute: Int, label: String): ActionResult {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val formattedTime = String.format("%02d:%02d", hour, minute)
        return launchVerifiedIntent(
            intent = intent,
            successMessage = "Alarm handoff opened for $formattedTime."
        )
    }

    fun adjustMediaVolume(direction: VolumeDirection, percent: Int? = null): ActionResult {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return ActionResult(false, "AudioManager unavailable on this device.")
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        val targetVol = when (direction) {
            VolumeDirection.MUTE -> 0
            VolumeDirection.UP -> (currentVol + 2).coerceAtMost(maxVol)
            VolumeDirection.DOWN -> (currentVol - 2).coerceAtLeast(0)
            VolumeDirection.SET_PERCENT -> ((percent ?: 50) * maxVol / 100).coerceIn(0, maxVol)
        }

        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, AudioManager.FLAG_SHOW_UI)
        val verifiedVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val verifiedPct = if (maxVol > 0) (verifiedVol * 100 / maxVol) else 0
        return ActionResult(true, "Media volume set to $verifiedPct% ($verifiedVol/$maxVol).")
    }

    fun launchInstalledApp(appQuery: String): ActionResult {
        val pm = context.packageManager
        val normalized = appQuery.trim().lowercase()
        val knownPackages = mapOf(
            "whatsapp" to "com.whatsapp",
            "gmail" to "com.google.android.gm",
            "outlook" to "com.microsoft.office.outlook",
            "maps" to "com.google.android.apps.maps",
            "google maps" to "com.google.android.apps.maps",
            "chrome" to "com.android.chrome",
            "youtube" to "com.google.android.youtube",
            "spotify" to "com.spotify.music",
            "camera" to "com.oneplus.camera",
            "settings" to "com.android.settings"
        )

        val targetPkg = knownPackages[normalized]
        val launchIntent = targetPkg?.let { pm.getLaunchIntentForPackage(it) }
            ?: findLaunchIntentByLabel(normalized)

        return if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            ActionResult(true, "Launched $appQuery.")
        } else {
            ActionResult(false, "Could not find an installed app matching "$appQuery".")
        }
    }

    /**
     * Tier 1 Draft Only: opens composer with draft fields populated; NEVER sends automatically.
     */
    fun openEmailDraft(recipientHint: String, subjectHint: String, isProfessional: Boolean): ActionResult {
        val (preferredPkg, label) = router.resolveEmailPackage(isProfessional)
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_SUBJECT, subjectHint)
            putExtra(
                Intent.EXTRA_TEXT,
                "Hi $recipientHint,

Draft prepared locally by A.L.T.R.O.N. regarding: $subjectHint.

Review before sending."
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (context.packageManager.getLaunchIntentForPackage(preferredPkg) != null) {
            intent.setPackage(preferredPkg)
            val result = launchVerifiedIntent(
                intent = intent,
                successMessage = "Opened draft in $label for $recipientHint (not sent — awaiting your review)."
            )
            if (result.verified) return result
            intent.setPackage(null)
        }

        return launchVerifiedIntent(
            intent = intent,
            successMessage = "Opened email draft for $recipientHint using default mail client (not sent)."
        )
    }

    private fun findLaunchIntentByLabel(query: String): Intent? {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(mainIntent, 0)
        val match = apps.firstOrNull { resolveInfo ->
            resolveInfo.loadLabel(pm).toString().lowercase().contains(query)
        } ?: return null
        return pm.getLaunchIntentForPackage(match.activityInfo.packageName)
    }

    private fun launchVerifiedIntent(intent: Intent, successMessage: String): ActionResult {
        val resolved = intent.resolveActivity(context.packageManager)
        return if (resolved != null) {
            context.startActivity(intent)
            ActionResult(true, successMessage)
        } else {
            ActionResult(false, "No Android app available to handle this action.")
        }
    }

    private fun formatSeconds(totalSeconds: Int): String {
        val mins = totalSeconds / 60
        val secs = totalSeconds % 60
        return when {
            mins > 0 && secs > 0 -> "${mins}m ${secs}s"
            mins > 0 -> "${mins}m"
            else -> "${secs}s"
        }
    }
}
