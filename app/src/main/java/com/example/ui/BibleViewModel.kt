package com.example.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.SleepTimerOption
import com.example.audio.TeluguAudioManager
import com.example.data.BibleRepository
import com.example.data.model.DailyVerseItem
import com.example.data.model.HighlightColor
import com.example.data.model.QuizCategory
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizResultEntity
import com.example.data.model.ReaderThemeMode
import com.example.data.model.ReadingPlanProgressEntity
import com.example.data.model.ReminderConfig
import com.example.data.model.ReminderType
import com.example.data.model.VerseAnnotationEntity
import com.example.data.model.VerseEntity
import com.example.data.model.makeChapterKey
import com.example.data.model.makeVerseKey
import com.example.data.prefs.UserPreferences
import com.example.data.seed.BibleBooksSeed
import com.example.data.seed.DevotionalAndQuizSeed
import com.example.notifications.NotificationHelper
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val labelTe: String) {
  TODAY("ఈరోజు"),
  READ("చదవండి"),
  LISTEN("వినండి"),
  QUIZ("క్విజ్"),
  MORE("రిమైండర్"),
}

data class ReaderPosition(
  val bookId: Int = 19,
  val chapter: Int = 23,
  val focusVerse: Int? = null,
)

data class QuizUiState(
  val category: QuizCategory = QuizCategory.DAILY,
  val questions: List<QuizQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val isAnswered: Boolean = false,
  val score: Int = 0,
  val isFinished: Boolean = false,
) {
  val currentQuestion: QuizQuestion?
    get() = questions.getOrNull(currentIndex)
}

@OptIn(ExperimentalCoroutinesApi::class)
class BibleViewModel(application: Application) : AndroidViewModel(application) {
  private val appContext = application.applicationContext
  private val repository = BibleRepository(appContext)

  val audioManager: TeluguAudioManager = TeluguAudioManager(appContext) { finishedBookId, finishedChapter ->
    viewModelScope.launch {
      if (preferences.value.autoAdvanceChapter) {
        val next = BibleBooksSeed.nextAvailableChapter(finishedBookId, finishedChapter)
        if (next != null) {
          val nextVerses = repository.getChapterVerses(next.first, next.second)
          if (nextVerses.isNotEmpty()) {
            audioManager.playChapter(next.first, next.second, nextVerses, 0)
            _readerPosition.value = ReaderPosition(next.first, next.second)
            repository.preferencesManager.setLastRead(next.first, next.second, 1)
          }
        }
      }
    }
  }

  val audioState: StateFlow<AudioPlaybackState> = audioManager.state

  private val _currentTab = MutableStateFlow(AppTab.TODAY)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  private val _readerPosition = MutableStateFlow(ReaderPosition(19, 23))
  val readerPosition: StateFlow<ReaderPosition> = _readerPosition.asStateFlow()

  val preferences: StateFlow<UserPreferences> = repository.preferencesFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = UserPreferences(),
  )

  val todayVerse: DailyVerseItem = DevotionalAndQuizSeed.getTodayVerse()

  val currentChapterVerses: StateFlow<List<VerseEntity>> = _readerPosition
    .flatMapLatest { pos -> repository.observeChapter(pos.bookId, pos.chapter) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val currentChapterAnnotations: StateFlow<Map<String, VerseAnnotationEntity>> = _readerPosition
    .flatMapLatest { pos -> repository.observeAnnotationsForChapter(pos.bookId, pos.chapter) }
    .map { list -> list.associateBy { it.verseKey } }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyMap(),
    )

  val allAnnotations: StateFlow<List<VerseAnnotationEntity>> = repository.allAnnotations.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  val completedPlanDays: StateFlow<Set<Int>> = repository.planProgressFlow
    .map { list -> list.filter(ReadingPlanProgressEntity::isCompleted).map { it.dayNumber }.toSet() }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  val readChapterKeys: StateFlow<Set<String>> = repository.readChaptersFlow
    .map { list -> list.map { it.chapterKey }.toSet() }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptySet(),
    )

  val quizHistory: StateFlow<List<QuizResultEntity>> = repository.quizHistoryFlow.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = emptyList(),
  )

  private val _searchResults = MutableStateFlow<List<VerseEntity>>(emptyList())
  val searchResults: StateFlow<List<VerseEntity>> = _searchResults.asStateFlow()

  private val _quizState = MutableStateFlow(QuizUiState())
  val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

  private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

  init {
    NotificationHelper.createNotificationChannels(appContext)
    viewModelScope.launch {
      repository.ensureSeeded()
      val snapshot = repository.preferencesManager.getSnapshot()
      _readerPosition.value = ReaderPosition(snapshot.lastBookId, snapshot.lastChapter)
      audioManager.setSpeechRate(snapshot.ttsSpeed)
      // Pre-load last read verses into audio state without auto-playing
      val initialVerses = repository.getChapterVerses(snapshot.lastBookId, snapshot.lastChapter)
      if (initialVerses.isNotEmpty() && audioState.value.verses.isEmpty()) {
        // Keep paused/idle until user presses play
      }
      // Restore enabled reminder schedules
      snapshot.reminders.values.forEach { config ->
        if (config.enabled) {
          ReminderScheduler.scheduleReminder(appContext, config)
        }
      }
    }
  }

  fun selectTab(tab: AppTab) {
    _currentTab.value = tab
  }

  fun handleDeepLink(targetTab: String?, bookId: Int?, chapter: Int?, verse: Int?) {
    when (targetTab) {
      NotificationHelper.TAB_READER -> {
        if (bookId != null && chapter != null) {
          openChapter(bookId, chapter, verse)
        } else {
          _currentTab.value = AppTab.READ
        }
      }
      NotificationHelper.TAB_LISTEN -> _currentTab.value = AppTab.LISTEN
      NotificationHelper.TAB_QUIZ -> {
        _currentTab.value = AppTab.QUIZ
        if (_quizState.value.questions.isEmpty()) startQuiz(QuizCategory.DAILY)
      }
      NotificationHelper.TAB_REMINDERS -> _currentTab.value = AppTab.MORE
      NotificationHelper.TAB_TODAY -> _currentTab.value = AppTab.TODAY
    }
  }

  fun openChapter(bookId: Int, chapter: Int, focusVerse: Int? = null) {
    val book = BibleBooksSeed.getBookById(bookId)
    val safeChapter = if (chapter in book.availableChapters) {
      chapter
    } else {
      book.availableChapters.firstOrNull() ?: 23
    }
    val safeBookId = if (book.hasOfflineContent) book.id else 19
    _readerPosition.value = ReaderPosition(safeBookId, safeChapter, focusVerse)
    _currentTab.value = AppTab.READ
    viewModelScope.launch {
      repository.preferencesManager.setLastRead(safeBookId, safeChapter, focusVerse ?: 1)
    }
  }

  fun clearFocusVerse() {
    _readerPosition.update { it.copy(focusVerse = null) }
  }

  fun nextChapter() {
    val pos = _readerPosition.value
    val next = BibleBooksSeed.nextAvailableChapter(pos.bookId, pos.chapter)
    if (next != null) {
      openChapter(next.first, next.second)
    } else {
      emitSnackbar("ఇది చివరి ఆఫ్‌లైన్ అధ్యాయము.")
    }
  }

  fun previousChapter() {
    val pos = _readerPosition.value
    val prev = BibleBooksSeed.prevAvailableChapter(pos.bookId, pos.chapter)
    if (prev != null) {
      openChapter(prev.first, prev.second)
    } else {
      emitSnackbar("ఇది మొదటి ఆఫ్‌లైన్ అధ్యాయము.")
    }
  }

  fun markCurrentChapterRead() {
    val pos = _readerPosition.value
    val key = makeChapterKey(pos.bookId, pos.chapter)
    viewModelScope.launch {
      repository.markChapterRead(pos.bookId, pos.chapter)
      if (!readChapterKeys.value.contains(key)) {
        emitSnackbar("అధ్యాయం చదివినట్టు నమోదు చేయబడింది!")
      } else {
        emitSnackbar("మీ దైనందిన పఠన వరుస కొనసాగుతోంది.")
      }
    }
  }

  fun togglePlanDay(dayNumber: Int, completed: Boolean) {
    viewModelScope.launch {
      repository.setReadingPlanDayCompleted(dayNumber, completed)
      if (completed) emitSnackbar("రోజు $dayNumber పూర్తి చేశారు! దేవునికి స్తోత్రము.")
    }
  }

  fun toggleBookmark(verse: VerseEntity) {
    viewModelScope.launch {
      repository.toggleBookmark(verse)
      emitSnackbar("బుక్‌మార్క్ నవీకరించబడింది.")
    }
  }

  fun setHighlight(verse: VerseEntity, color: HighlightColor) {
    viewModelScope.launch {
      repository.setHighlight(verse, color)
      val msg = if (color == HighlightColor.NONE) "హైలైట్ తొలగించబడింది." else "వాక్యం హైలైట్ చేయబడింది."
      emitSnackbar(msg)
    }
  }

  fun saveNote(verse: VerseEntity, note: String) {
    viewModelScope.launch {
      repository.saveNote(verse, note)
      emitSnackbar("మీ గమనిక భద్రపరచబడింది.")
    }
  }

  fun removeAnnotation(verseKey: String) {
    viewModelScope.launch {
      repository.removeAnnotation(verseKey)
      emitSnackbar("సేవ్ చేసిన అంశం తొలగించబడింది.")
    }
  }

  fun copyVerse(context: Context, bookNameTe: String, chapter: Int, verseNumber: Int, textTe: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipText = "\"$textTe\"\n— $bookNameTe $chapter:$verseNumber (తెలుగు బైబిల్)"
    clipboard.setPrimaryClip(ClipData.newPlainText("Telugu Bible Verse", clipText))
    emitSnackbar("వాక్యం కాపీ చేయబడింది.")
  }

  fun shareVerse(context: Context, bookNameTe: String, chapter: Int, verseNumber: Int, textTe: String) {
    val shareText = "\"$textTe\"\n\n— $bookNameTe $chapter:$verseNumber\nతెలుగు బైబిల్ (సత్య వాక్యం)"
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, shareText)
    }
    context.startActivity(Intent.createChooser(intent, "వాక్యాన్ని పంచుకోండి"))
  }

  fun search(query: String) {
    viewModelScope.launch {
      _searchResults.value = repository.searchVerses(query)
    }
  }

  fun setFontSize(sizeSp: Float) {
    viewModelScope.launch { repository.preferencesManager.setFontSize(sizeSp) }
  }

  fun setReaderTheme(mode: ReaderThemeMode) {
    viewModelScope.launch { repository.preferencesManager.setReaderTheme(mode) }
  }

  // Audio controls
  fun listenToChapter(bookId: Int, chapter: Int, startVerseNumber: Int? = null, openListenTab: Boolean = false) {
    viewModelScope.launch {
      val verses = repository.getChapterVerses(bookId, chapter)
      if (verses.isEmpty()) {
        emitSnackbar("ఈ అధ్యాయం ఆడియోకు అందుబాటులో లేదు.")
        return@launch
      }
      val startIndex = if (startVerseNumber != null) {
        verses.indexOfFirst { it.verseNumber == startVerseNumber }.coerceAtLeast(0)
      } else {
        0
      }
      audioManager.playChapter(bookId, chapter, verses, startIndex)
      repository.preferencesManager.setLastRead(bookId, chapter, verses[startIndex].verseNumber)
      if (openListenTab) {
        _currentTab.value = AppTab.LISTEN
      }
    }
  }

  fun setSpeechRate(rate: Float) {
    audioManager.setSpeechRate(rate)
    viewModelScope.launch { repository.preferencesManager.setTtsSpeed(rate) }
  }

  fun setAutoAdvance(enabled: Boolean) {
    viewModelScope.launch { repository.preferencesManager.setAutoAdvanceChapter(enabled) }
  }

  fun setSleepTimer(option: SleepTimerOption) {
    audioManager.setSleepTimer(option)
    val msg = if (option == SleepTimerOption.OFF) {
      "స్లీప్ టైమర్ ఆఫ్ చేయబడింది."
    } else {
      "స్లీప్ టైమర్: ${option.labelTe}"
    }
    emitSnackbar(msg)
  }

  fun refreshTtsStatus() {
    audioManager.refreshVoiceAvailability()
  }

  // Quiz actions
  fun startQuiz(category: QuizCategory = _quizState.value.category) {
    val questions = DevotionalAndQuizSeed.getQuestionsForCategory(category)
    _quizState.value = QuizUiState(
      category = category,
      questions = questions,
      currentIndex = 0,
      selectedOptionIndex = null,
      isAnswered = false,
      score = 0,
      isFinished = false,
    )
  }

  fun selectQuizOption(optionIndex: Int) {
    val state = _quizState.value
    if (state.isAnswered) return
    val question = state.currentQuestion ?: return
    val isCorrect = optionIndex == question.correctIndex
    _quizState.update {
      it.copy(
        selectedOptionIndex = optionIndex,
        isAnswered = true,
        score = if (isCorrect) it.score + 1 else it.score,
      )
    }
  }

  fun nextQuizQuestion() {
    val state = _quizState.value
    if (!state.isAnswered) return
    val nextIdx = state.currentIndex + 1
    if (nextIdx >= state.questions.size) {
      _quizState.update { it.copy(isFinished = true) }
      viewModelScope.launch {
        repository.recordQuizResult(state.category.labelTe, state.score, state.questions.size)
      }
    } else {
      _quizState.update {
        it.copy(
          currentIndex = nextIdx,
          selectedOptionIndex = null,
          isAnswered = false,
        )
      }
    }
  }

  // Reminder actions
  fun updateReminder(config: ReminderConfig) {
    viewModelScope.launch {
      repository.preferencesManager.saveReminderConfig(config)
      if (config.enabled) {
        ReminderScheduler.scheduleReminder(appContext, config)
        emitSnackbar("${config.type.titleTe} సెట్ చేయబడింది.")
      } else {
        ReminderScheduler.cancelReminder(appContext, config.type)
        emitSnackbar("${config.type.titleTe} ఆపివేయబడింది.")
      }
    }
  }

  fun sendTestNotification(type: ReminderType) {
    val shown = NotificationHelper.showReminderNotification(appContext, type)
    if (shown) {
      emitSnackbar("పరీక్ష నోటిఫికేషన్ పంపబడింది!")
    } else {
      emitSnackbar("నోటిఫికేషన్ అనుమతి ఇవ్వబడిందో తనిఖీ చేయండి.")
    }
  }

  fun isVerseBookmarked(bookId: Int, chapter: Int, verseNumber: Int): Boolean {
    val key = makeVerseKey(bookId, chapter, verseNumber)
    return allAnnotations.value.any { it.verseKey == key && it.isBookmarked }
  }

  private fun emitSnackbar(message: String) {
    _snackbarEvents.tryEmit(message)
  }

  override fun onCleared() {
    super.onCleared()
    audioManager.release()
  }
}
