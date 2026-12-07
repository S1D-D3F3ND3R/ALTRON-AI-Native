package com.altron.ai.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.altron.ai.AltronApplication
import com.altron.ai.MainActivity
import com.altron.ai.R

/**
 * Compliant Android Foreground Microphone Service (Spec Section 7 & 9).
 * Shows a persistent privacy notification with an immediate STOP kill-switch action.
 * Phase 3 will mount the ~3 MB sherpa-onnx KWS Zipformer audio loop inside this lifecycle.
 */
class AltronMicrophoneService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val app = application as AltronApplication

        if (intent?.action == ACTION_STOP) {
            app.stateController.killSwitchOff()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val hasMicPermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasMicPermission) {
            app.stateController.killSwitchOff()
            stopSelf()
            return START_NOT_STICKY
        }

        createNotificationChannel()
        val notification = buildNotification()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ServiceCompat.startForeground(
                    this,
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
            app.stateController.enableStandby()
        } catch (_: SecurityException) {
            app.stateController.killSwitchOff()
            stopSelf()
        } catch (_: IllegalStateException) {
            app.stateController.killSwitchOff()
            stopSelf()
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        val app = application as AltronApplication
        app.stateController.killSwitchOff()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "A.L.T.R.O.N. Standby Listener",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active while A.L.T.R.O.N. background standby mode is enabled."
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            100,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            101,
            Intent(this, AltronMicrophoneService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tile_altron)
            .setContentTitle("ALTRON · Standby Active")
            .setContentText("Phase 1 standby ready · Tap STOP to release immediately")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent)
            .addAction(0, "STOP", stopIntent)
            .build()
    }

    companion object {
        const val ACTION_START = "com.altron.ai.action.START_STANDBY"
        const val ACTION_STOP = "com.altron.ai.action.STOP_STANDBY"
        private const val CHANNEL_ID = "altron_standby_channel"
        private const val NOTIFICATION_ID = 7001

        fun start(context: Context) {
            val intent = Intent(context, AltronMicrophoneService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, AltronMicrophoneService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
