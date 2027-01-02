package com.example.util

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import com.example.data.model.AppLanguage
import java.util.Locale

class AudioTtsHelper(
    context: Context,
    private val onSpeakingChange: (Boolean) -> Unit = {}
) : TextToSpeech.OnInitListener {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = runCatching { TextToSpeech(appContext, this) }.getOrNull()
    private var ready = false
    private var notifiedFallback = false
    private var lastText: String = ""
    private var lastLang: AppLanguage = AppLanguage.EN

    private fun postSpeaking(speaking: Boolean) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            onSpeakingChange(speaking)
        } else {
            mainHandler.post { onSpeakingChange(speaking) }
        }
    }

    override fun onInit(status: Int) {
        ready = (status == TextToSpeech.SUCCESS)
        if (ready) {
            runCatching {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = postSpeaking(true)
                    override fun onDone(utteranceId: String?) = postSpeaking(false)
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = postSpeaking(false)
                })
            }
        }
    }

    fun speak(text: String, lang: AppLanguage) {
        val engine = tts ?: run {
            Toast.makeText(appContext, "Audio reader unavailable on this device.", Toast.LENGTH_SHORT).show()
            postSpeaking(false)
            return
        }
        if (!ready || text.isBlank()) {
            if (!ready) {
                Toast.makeText(appContext, "Preparing voice reader, please tap again.", Toast.LENGTH_SHORT).show()
            }
            return
        }
        runCatching {
            lastText = text
            lastLang = lang
            val locale = Locale.forLanguageTag(lang.localeTag)
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                val fallbackRes = engine.setLanguage(Locale.forLanguageTag("en-IN"))
                if (fallbackRes == TextToSpeech.LANG_MISSING_DATA || fallbackRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.language = Locale.getDefault()
                }
                if (!notifiedFallback) {
                    notifiedFallback = true
                    Toast.makeText(
                        appContext,
                        "${lang.englishName} offline voice missing — using default voice.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            postSpeaking(true)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dsk_tts_${System.currentTimeMillis()}")
        }.onFailure {
            postSpeaking(false)
            Toast.makeText(appContext, "Unable to start audio playback.", Toast.LENGTH_SHORT).show()
        }
    }

    fun replay() {
        if (lastText.isNotBlank()) speak(lastText, lastLang)
    }

    fun stop() {
        runCatching { tts?.stop() }
        postSpeaking(false)
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        ready = false
        mainHandler.removeCallbacksAndMessages(null)
        postSpeaking(false)
    }
}
