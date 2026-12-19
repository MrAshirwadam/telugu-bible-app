package com.example.audio

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.VerseEntity
import com.example.data.seed.BibleBooksSeed
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class TtsAvailability {
  INITIALIZING,
  READY_TELUGU,
  TELUGU_VOICE_MISSING,
  UNAVAILABLE,
}

enum class SleepTimerOption(val labelTe: String, val minutes: Int) {
  OFF("ఆఫ్", 0),
  MIN_10("10 నిమి", 10),
  MIN_15("15 నిమి", 15),
  MIN_30("30 నిమి", 30),
  MIN_60("60 నిమి", 60),
  END_OF_CHAPTER("అధ్యాయం చివరి వరకు", -1),
}

data class AudioPlaybackState(
  val availability: TtsAvailability = TtsAvailability.INITIALIZING,
  val isPlaying: Boolean = false,
  val isPaused: Boolean = false,
  val currentBookId: Int = 19,
  val currentChapter: Int = 23,
  val currentVerseIndex: Int = 0,
  val verses: List<VerseEntity> = emptyList(),
  val speechRate: Float = 0.95f,
  val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
  val sleepRemainingSeconds: Int = 0,
  val statusMessageTe: String? = null,
) {
  val hasActiveSession: Boolean
    get() = verses.isNotEmpty() && (isPlaying || isPaused)

  val currentVerse: VerseEntity?
    get() = verses.getOrNull(currentVerseIndex)

  val chapterTitleTe: String
    get() = "${BibleBooksSeed.getBookById(currentBookId).nameTe} $currentChapter"
}

class TeluguAudioManager(
  context: Context,
  private val onChapterFinished: (bookId: Int, chapter: Int) -> Unit,
) {
  private val appContext = context.applicationContext
  private val mainHandler = Handler(Looper.getMainLooper())
  private var tts: TextToSpeech? = null
  private var activeRunId: Long = 0L
  private var sleepRunnable: Runnable? = null

  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private val teluguLocale = Locale.Builder().setLanguage("te").setRegion("IN").build()

  init {
    initTts()
  }

  private fun initTts() {
    tts = TextToSpeech(appContext) { status ->
      mainHandler.post {
        if (status == TextToSpeech.SUCCESS) {
          val engine = tts ?: return@post
          val result = engine.setLanguage(teluguLocale)
          val availability = when (result) {
            TextToSpeech.LANG_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_AVAILABLE,
            TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> TtsAvailability.READY_TELUGU
            TextToSpeech.LANG_MISSING_DATA,
            TextToSpeech.LANG_NOT_SUPPORTED -> TtsAvailability.TELUGU_VOICE_MISSING
            else -> TtsAvailability.TELUGU_VOICE_MISSING
          }
          engine.setSpeechRate(_state.value.speechRate)
          engine.setPitch(0.98f)
          attachListener(engine)
          _state.update {
            it.copy(
              availability = availability,
              statusMessageTe = if (availability == TtsAvailability.TELUGU_VOICE_MISSING) {
                "ఈ పరికరంలో తెలుగు వాయిస్ ప్యాక్ ఇన్‌స్టాల్ కాలేదు. సెట్టింగ్స్ నుండి తెలుగు భాషను డౌన్‌లోడ్ చేయండి."
              } else {
                null
              },
            )
          }
        } else {
          _state.update {
            it.copy(
              availability = TtsAvailability.UNAVAILABLE,
              statusMessageTe = "ఆడియో వాయిస్ ఇంజిన్ అందుబాటులో లేదు.",
            )
          }
        }
      }
    }
  }

  private fun attachListener(engine: TextToSpeech) {
    engine.setOnUtteranceProgressListener(
      object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit

        override fun onDone(utteranceId: String?) {
          mainHandler.post {
            if (utteranceId != null && utteranceId.startsWith("tb_${activeRunId}_")) {
              val current = _state.value
              if (!current.isPlaying) return@post
              val nextIndex = current.currentVerseIndex + 1
              if (nextIndex < current.verses.size) {
                _state.update { it.copy(currentVerseIndex = nextIndex) }
                speakCurrentVerse()
              } else {
                val finishedBook = current.currentBookId
                val finishedChapter = current.currentChapter
                if (current.sleepTimer == SleepTimerOption.END_OF_CHAPTER) {
                  stop()
                  setSleepTimer(SleepTimerOption.OFF)
                } else {
                  _state.update { it.copy(isPlaying = false, isPaused = false, currentVerseIndex = 0) }
                  onChapterFinished(finishedBook, finishedChapter)
                }
              }
            }
          }
        }

        @Deprecated("Deprecated in Java")
        override fun onError(utteranceId: String?) {
          mainHandler.post {
            _state.update {
              it.copy(
                isPlaying = false,
                isPaused = true,
                statusMessageTe = "ఆడియో చదవడంలో సమస్య వచ్చింది. తెలుగు TTS వాయిస్ సెట్టింగ్స్ తనిఖీ చేయండి.",
              )
            }
          }
        }
      }
    )
  }

  fun playChapter(
    bookId: Int,
    chapter: Int,
    verses: List<VerseEntity>,
    startIndex: Int = 0,
  ) {
    if (verses.isEmpty()) return
    val clampedIndex = startIndex.coerceIn(0, verses.lastIndex)
    _state.update {
      it.copy(
        currentBookId = bookId,
        currentChapter = chapter,
        verses = verses,
        currentVerseIndex = clampedIndex,
        isPlaying = true,
        isPaused = false,
      )
    }
    speakCurrentVerse()
  }

  fun togglePlayPause() {
    val current = _state.value
    when {
      current.isPlaying -> pause()
      current.verses.isNotEmpty() -> {
        _state.update { it.copy(isPlaying = true, isPaused = false) }
        speakCurrentVerse()
      }
    }
  }

  fun pause() {
    activeRunId++
    tts?.stop()
    _state.update { it.copy(isPlaying = false, isPaused = it.verses.isNotEmpty()) }
  }

  fun stop() {
    activeRunId++
    tts?.stop()
    cancelSleepTimerRunnable()
    _state.update {
      it.copy(
        isPlaying = false,
        isPaused = false,
        currentVerseIndex = 0,
        sleepRemainingSeconds = 0,
      )
    }
  }

  fun nextVerse() {
    val current = _state.value
    if (current.verses.isEmpty()) return
    val nextIndex = (current.currentVerseIndex + 1).coerceAtMost(current.verses.lastIndex)
    _state.update { it.copy(currentVerseIndex = nextIndex) }
    if (current.isPlaying) {
      speakCurrentVerse()
    }
  }

  fun previousVerse() {
    val current = _state.value
    if (current.verses.isEmpty()) return
    val prevIndex = (current.currentVerseIndex - 1).coerceAtLeast(0)
    _state.update { it.copy(currentVerseIndex = prevIndex) }
    if (current.isPlaying) {
      speakCurrentVerse()
    }
  }

  fun seekToVerseIndex(index: Int) {
    val current = _state.value
    if (current.verses.isEmpty()) return
    val clamped = index.coerceIn(0, current.verses.lastIndex)
    _state.update { it.copy(currentVerseIndex = clamped) }
    if (current.isPlaying) {
      speakCurrentVerse()
    }
  }

  fun setSpeechRate(rate: Float) {
    val clamped = rate.coerceIn(0.65f, 1.5f)
    tts?.setSpeechRate(clamped)
    _state.update { it.copy(speechRate = clamped) }
    if (_state.value.isPlaying) {
      speakCurrentVerse()
    }
  }

  fun setSleepTimer(option: SleepTimerOption) {
    cancelSleepTimerRunnable()
    if (option.minutes > 0) {
      val totalSeconds = option.minutes * 60
      _state.update { it.copy(sleepTimer = option, sleepRemainingSeconds = totalSeconds) }
      startSleepCountdown()
    } else {
      _state.update { it.copy(sleepTimer = option, sleepRemainingSeconds = 0) }
    }
  }

  private fun startSleepCountdown() {
    val runnable = object : Runnable {
      override fun run() {
        val current = _state.value
        val remaining = current.sleepRemainingSeconds - 1
        if (remaining <= 0) {
          pause()
          _state.update { it.copy(sleepTimer = SleepTimerOption.OFF, sleepRemainingSeconds = 0) }
        } else {
          _state.update { it.copy(sleepRemainingSeconds = remaining) }
          mainHandler.postDelayed(this, 1000L)
        }
      }
    }
    sleepRunnable = runnable
    mainHandler.postDelayed(runnable, 1000L)
  }

  private fun cancelSleepTimerRunnable() {
    sleepRunnable?.let { mainHandler.removeCallbacks(it) }
    sleepRunnable = null
  }

  private fun speakCurrentVerse() {
    val engine = tts
    val current = _state.value
    val verse = current.currentVerse ?: return
    if (engine == null || current.availability == TtsAvailability.UNAVAILABLE) {
      _state.update {
        it.copy(
          isPlaying = false,
          isPaused = true,
          statusMessageTe = "ఆడియో ప్లే చేయడానికి TTS ఇంజిన్ సిద్ధంగా లేదు.",
        )
      }
      return
    }

    activeRunId++
    val utteranceId = "tb_${activeRunId}_${verse.verseNumber}"
    val bookName = BibleBooksSeed.getBookById(current.currentBookId).nameTe
    val spokenText = buildString {
      if (current.currentVerseIndex == 0) {
        append("$bookName, అధ్యాయం ${current.currentChapter}. ")
      }
      if (!verse.headingTe.isNullOrBlank()) {
        append("${verse.headingTe}. ")
      }
      append(verse.textTe)
    }
    engine.setSpeechRate(current.speechRate)
    engine.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
  }

  fun refreshVoiceAvailability() {
    val engine = tts ?: return
    val result = engine.setLanguage(teluguLocale)
    val availability = when (result) {
      TextToSpeech.LANG_AVAILABLE,
      TextToSpeech.LANG_COUNTRY_AVAILABLE,
      TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE -> TtsAvailability.READY_TELUGU
      else -> TtsAvailability.TELUGU_VOICE_MISSING
    }
    _state.update {
      it.copy(
        availability = availability,
        statusMessageTe = if (availability == TtsAvailability.TELUGU_VOICE_MISSING) {
          "ఈ పరికరంలో తెలుగు వాయిస్ ప్యాక్ ఇన్‌స్టాల్ కాలేదు. సెట్టింగ్స్ నుండి తెలుగు భాషను డౌన్‌లోడ్ చేయండి."
        } else {
          null
        },
      )
    }
  }

  fun release() {
    activeRunId++
    cancelSleepTimerRunnable()
    tts?.stop()
    tts?.shutdown()
    tts = null
  }

  companion object {
    fun openTtsSettings(context: Context) {
      val intents = listOf(
        Intent("com.android.settings.TTS_SETTINGS"),
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA),
      )
      for (intent in intents) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
          context.startActivity(intent)
          return
        } catch (_: ActivityNotFoundException) {
          continue
        }
      }
    }
  }
}
