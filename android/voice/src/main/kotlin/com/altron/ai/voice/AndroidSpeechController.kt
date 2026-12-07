package com.altron.ai.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.altron.ai.core.LanguageMode
import com.altron.ai.domain.SpokenTextNormalizer
import java.util.Locale
import java.util.UUID

/**
 * Phase 1 Local Voice Output Adapter using Android's on-device TextToSpeech engine
 * configured for Indian locales (en-IN / hi-IN / mr-IN) with immediate barge-in stop().
 *
 * Phase 3 will replace/augment this with sherpa-onnx-2.0.3.aar (KWS Zipformer, Silero VAD,
 * IndicConformer STT, and distilled VITS/Piper Indian baritone TTS).
 */
class AndroidSpeechController(context: Context) {

    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            isReady = (status == TextToSpeech.SUCCESS)
            if (isReady) {
                tts?.language = Locale.Builder().setLanguage("en").setRegion("IN").build()
                tts?.setPitch(0.92f) // Warm crisp baritone profile hint
                tts?.setSpeechRate(1.0f)
            }
        }
    }

    fun speak(
        text: String,
        languageMode: LanguageMode,
        onStart: () -> Unit,
        onComplete: () -> Unit
    ) {
        if (!isReady) {
            onComplete()
            return
        }
        val locale = when (languageMode) {
            LanguageMode.MARATHI -> Locale.Builder().setLanguage("mr").setRegion("IN").build()
            LanguageMode.HINDI -> Locale.Builder().setLanguage("hi").setRegion("IN").build()
            else -> Locale.Builder().setLanguage("en").setRegion("IN").build()
        }
        tts?.language = locale
        val normalized = SpokenTextNormalizer.normalizeForSpeech(text, languageMode)
        val utteranceId = UUID.randomUUID().toString()

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                onStart()
            }

            override fun onDone(id: String?) {
                onComplete()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                onComplete()
            }
        })

        tts?.speak(normalized, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stopImmediately() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
