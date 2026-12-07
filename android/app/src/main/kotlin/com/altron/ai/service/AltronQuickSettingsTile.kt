package com.altron.ai.service

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import androidx.core.content.ContextCompat
import com.altron.ai.AltronApplication
import com.altron.ai.MainActivity

/**
 * Android Quick Settings Tile (ALTRON: ON / OFF).
 * Provides one-tap control over the background standby service and instant kill switch.
 */
class AltronQuickSettingsTile : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        syncTileUi()
    }

    override fun onClick() {
        super.onClick()
        val app = application as AltronApplication
        val currentlyOn = app.stateController.backgroundListeningEnabled.value

        if (currentlyOn) {
            AltronMicrophoneService.stop(this)
            app.stateController.killSwitchOff()
            syncTileUi()
            return
        }

        val hasMic = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasMic) {
            openMainAppForPermission()
            return
        }

        try {
            AltronMicrophoneService.start(this)
            app.stateController.enableStandby()
        } catch (_: Exception) {
            // Android 14/15 foreground microphone fallback: launch MainActivity cleanly
            openMainAppForPermission()
        }
        syncTileUi()
    }

    private fun openMainAppForPermission() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(MainActivity.EXTRA_ENABLE_STANDBY, true)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pi = PendingIntent.getActivity(
                this,
                201,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            startActivityAndCollapse(pi)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }

    private fun syncTileUi() {
        val tile = qsTile ?: return
        val app = application as AltronApplication
        val isOn = app.stateController.backgroundListeningEnabled.value
        tile.state = if (isOn) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = if (isOn) "ALTRON: ON" else "ALTRON: OFF"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.subtitle = if (isOn) "Standby" else "Mic Released"
        }
        tile.updateTile()
    }
}
