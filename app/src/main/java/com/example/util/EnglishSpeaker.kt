package com.example.util

import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class EnglishSpeaker(context: Context) {
  private var tts: TextToSpeech? = null
  var isReady by mutableStateOf(false)
    private set
  var englishReady by mutableStateOf(false)
    private set
  var teluguReady by mutableStateOf(false)
    private set
  var voiceStatusMessage by mutableStateOf("Checking device voice packs...")
    private set

  private val localeEnIn: Locale = Locale.Builder().setLanguage("en").setRegion("IN").build()
  private val localeTeIn: Locale = Locale.Builder().setLanguage("te").setRegion("IN").build()
  private var activeEnglishLocale: Locale = Locale.US

  init {
    runCatching {
      tts =
        TextToSpeech(context.applicationContext) { status ->
          val engine = tts
          if (status == TextToSpeech.SUCCESS && engine != null) {
            val enInStatus = engine.isLanguageAvailable(localeEnIn)
            val enUsStatus = engine.isLanguageAvailable(Locale.US)
            val enBaseStatus = engine.isLanguageAvailable(Locale.ENGLISH)

            activeEnglishLocale =
              when {
                enInStatus >= TextToSpeech.LANG_AVAILABLE -> localeEnIn
                enUsStatus >= TextToSpeech.LANG_AVAILABLE -> Locale.US
                else -> Locale.ENGLISH
              }

            val enRes = engine.setLanguage(activeEnglishLocale)
            englishReady =
              enRes != TextToSpeech.LANG_MISSING_DATA &&
                enRes != TextToSpeech.LANG_NOT_SUPPORTED &&
                enBaseStatus >= TextToSpeech.LANG_AVAILABLE

            val teStatus = engine.isLanguageAvailable(localeTeIn)
            teluguReady =
              teStatus != TextToSpeech.LANG_MISSING_DATA &&
                teStatus != TextToSpeech.LANG_NOT_SUPPORTED

            isReady = englishReady
            engine.setSpeechRate(0.88f)

            voiceStatusMessage =
              when {
                englishReady && teluguReady ->
                  "Audio ready: English (${activeEnglishLocale.country.ifEmpty { "EN" }}) + తెలుగు"
                englishReady ->
                  "English audio ready (${activeEnglishLocale.country.ifEmpty { "EN" }}); Telugu voice pack not installed"
                else ->
                  "Voice data missing on this device — tap 'Install Voices' or read phonetic hint aloud"
              }
          } else {
            isReady = false
            englishReady = false
            teluguReady = false
            voiceStatusMessage = "Text-to-Speech unavailable on this device"
          }
        }
    }
  }

  fun speak(text: String): Boolean = speakEnglish(text)

  fun speakEnglish(text: String): Boolean {
    val engine = tts ?: return false
    if (!englishReady || text.isBlank()) return false
    engine.language = activeEnglishLocale
    engine.setSpeechRate(0.88f)
    val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "diploma_mitra_en")
    return result == TextToSpeech.SUCCESS
  }

  fun speakTelugu(text: String): Boolean {
    val engine = tts ?: return false
    if (!teluguReady || text.isBlank()) return false
    engine.language = localeTeIn
    engine.setSpeechRate(0.92f)
    val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "diploma_mitra_te")
    return result == TextToSpeech.SUCCESS
  }

  fun openInstallVoiceData(context: Context): Boolean {
    return runCatching {
      val intent =
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  fun release() {
    runCatching {
      tts?.stop()
      tts?.shutdown()
      tts = null
      isReady = false
      englishReady = false
      teluguReady = false
    }
  }
}

@Composable
fun rememberEnglishSpeaker(): EnglishSpeaker {
  val context = LocalContext.current
  val speaker = remember(context.applicationContext) { EnglishSpeaker(context) }
  DisposableEffect(speaker) { onDispose { speaker.release() } }
  return speaker
}
