package com.altron.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.altron.ai.core.LanguageMode
import com.altron.ai.feature.screens.AltronMainScreen
import com.altron.ai.feature.theme.AltronTheme
import com.altron.ai.service.AltronMicrophoneService

class MainActivity : ComponentActivity() {

    private lateinit var altronApp: AltronApplication
    private var pendingEnableStandby = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val micGranted = grants[Manifest.permission.RECORD_AUDIO] == true
        if (micGranted && pendingEnableStandby) {
            pendingEnableStandby = false
            AltronMicrophoneService.start(this)
        }
    }

    private val voiceInputLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        altronApp.stateController.returnToRestingState()
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            altronApp.orchestrator.submitUserInput(spoken)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        altronApp = application as AltronApplication

        if (intent?.getBooleanExtra(EXTRA_ENABLE_STANDBY, false) == true) {
            handleBackgroundToggle(true)
        }

        setContent {
            AltronTheme {
                AltronMainScreen(
                    orchestrator = altronApp.orchestrator,
                    onToggleBackgroundService = { enable -> handleBackgroundToggle(enable) },
                    onTriggerOneShotVoice = { launchOneShotVoiceCapture() }
                )
            }
        }
    }

    private fun handleBackgroundToggle(enable: Boolean) {
        if (!enable) {
            AltronMicrophoneService.stop(this)
            altronApp.stateController.killSwitchOff()
            return
        }

        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            needed += Manifest.permission.RECORD_AUDIO
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }

        if (needed.isNotEmpty()) {
            pendingEnableStandby = true
            permissionLauncher.launch(needed.toTypedArray())
        } else {
            AltronMicrophoneService.start(this)
        }
    }

    private fun launchOneShotVoiceCapture() {
        altronApp.orchestrator.interruptSpeech(resumeListening = false)
        altronApp.stateController.startListening()

        val localeTag = when (altronApp.stateController.activeLanguage.value) {
            LanguageMode.MARATHI -> "mr-IN"
            LanguageMode.HINDI -> "hi-IN"
            else -> "en-IN"
        }

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to A.L.T.R.O.N. (AL)")
        }

        runCatching {
            voiceInputLauncher.launch(intent)
        }.onFailure {
            altronApp.stateController.returnToRestingState()
        }
    }

    companion object {
        const val EXTRA_ENABLE_STANDBY = "extra_enable_standby"
    }
}
