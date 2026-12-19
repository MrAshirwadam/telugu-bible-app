package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.seed.BibleBooksSeed
import com.example.ui.components.BookChapterPickerSheet
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.SearchBibleSheet
import com.example.ui.screens.ListenScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.RemindersAndSavedScreen
import com.example.ui.screens.TodayScreen
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BibleApp(
  viewModel: BibleViewModel,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val readerPos by viewModel.readerPosition.collectAsStateWithLifecycle()
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val chapterVerses by viewModel.currentChapterVerses.collectAsStateWithLifecycle()
  val chapterAnnotations by viewModel.currentChapterAnnotations.collectAsStateWithLifecycle()
  val allAnnotations by viewModel.allAnnotations.collectAsStateWithLifecycle()
  val completedPlanDays by viewModel.completedPlanDays.collectAsStateWithLifecycle()
  val readChapterKeys by viewModel.readChapterKeys.collectAsStateWithLifecycle()
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()
  val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
  val quizState by viewModel.quizState.collectAsStateWithLifecycle()
  val quizHistory by viewModel.quizHistory.collectAsStateWithLifecycle()

  var showBookPicker by remember { mutableStateOf(false) }
  var showSearchSheet by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(Unit) {
    viewModel.snackbarEvents.collectLatest { message ->
      snackbarHostState.showSnackbar(message)
    }
  }

  // Return to Today screen when user presses system back on secondary tabs
  BackHandler(enabled = currentTab != AppTab.TODAY) {
    viewModel.selectTab(AppTab.TODAY)
  }

  val bestQuizScoreText = remember(quizHistory) {
    val best = quizHistory.maxByOrNull { if (it.totalQuestions > 0) it.score.toFloat() / it.totalQuestions else 0f }
    if (best != null) "అత్యుత్తమం: ${best.score}/${best.totalQuestions}" else "5 ప్రశ్నలు"
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      snackbarHost = { SnackbarHost(snackbarHostState) },
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.statusBars,
      bottomBar = {
        if (!useRail) {
          Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            if (currentTab != AppTab.LISTEN) {
              MiniAudioPlayerBar(
                audioState = audioState,
                onTogglePlayPause = viewModel.audioManager::togglePlayPause,
                onNextVerse = viewModel.audioManager::nextVerse,
                onStop = viewModel.audioManager::stop,
                onOpenPlayer = { viewModel.selectTab(AppTab.LISTEN) },
              )
            }
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 4.dp,
            ) {
              AppTab.entries.forEach { tab ->
                val selected = currentTab == tab
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.selectTab(tab) },
                  icon = {
                    Icon(
                      imageVector = tabIcon(tab, selected),
                      contentDescription = tab.labelTe,
                    )
                  },
                  label = { Text(tab.labelTe, maxLines = 1) },
                  modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                )
              }
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier
              .fillMaxHeight()
              .windowInsetsPadding(WindowInsets.navigationBars),
          ) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(tab) },
                icon = {
                  Icon(
                    imageVector = tabIcon(tab, selected),
                    contentDescription = tab.labelTe,
                  )
                },
                label = { Text(tab.labelTe, maxLines = 1) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          if (useRail && currentTab != AppTab.LISTEN) {
            MiniAudioPlayerBar(
              audioState = audioState,
              onTogglePlayPause = viewModel.audioManager::togglePlayPause,
              onNextVerse = viewModel.audioManager::nextVerse,
              onStop = viewModel.audioManager::stop,
              onOpenPlayer = { viewModel.selectTab(AppTab.LISTEN) },
            )
          }

          Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
              when (tab) {
                AppTab.TODAY -> TodayScreen(
                  todayVerse = viewModel.todayVerse,
                  lastBookId = prefs.lastBookId,
                  lastChapter = prefs.lastChapter,
                  streakDays = prefs.streakDays,
                  readChaptersCount = readChapterKeys.size,
                  savedCount = allAnnotations.size,
                  completedPlanDays = completedPlanDays,
                  bestQuizScoreText = bestQuizScoreText,
                  onReadVerse = { bId, ch, v -> viewModel.openChapter(bId, ch, v) },
                  onListenChapter = { bId, ch ->
                    viewModel.listenToChapter(bId, ch, openListenTab = true)
                  },
                  onShareTodayVerse = {
                    val tv = viewModel.todayVerse
                    val book = BibleBooksSeed.getBookById(tv.bookId)
                    viewModel.shareVerse(context, book.nameTe, tv.chapter, tv.verseNumber, tv.textTe)
                  },
                  onOpenSearch = { showSearchSheet = true },
                  onOpenQuiz = { viewModel.selectTab(AppTab.QUIZ) },
                  onOpenReminders = { viewModel.selectTab(AppTab.MORE) },
                  onTogglePlanDay = viewModel::togglePlanDay,
                )

                AppTab.READ -> ReaderScreen(
                  bookId = readerPos.bookId,
                  chapter = readerPos.chapter,
                  focusVerse = readerPos.focusVerse,
                  verses = chapterVerses,
                  annotations = chapterAnnotations,
                  readChapterKeys = readChapterKeys,
                  fontSizeSp = prefs.fontSizeSp,
                  themeMode = prefs.readerTheme,
                  audioState = audioState,
                  onOpenBookPicker = { showBookPicker = true },
                  onOpenSearch = { showSearchSheet = true },
                  onPrevChapter = viewModel::previousChapter,
                  onNextChapter = viewModel::nextChapter,
                  onMarkChapterRead = viewModel::markCurrentChapterRead,
                  onListenChapter = { startVerse ->
                    viewModel.listenToChapter(readerPos.bookId, readerPos.chapter, startVerse)
                  },
                  onToggleBookmark = viewModel::toggleBookmark,
                  onSetHighlight = viewModel::setHighlight,
                  onSaveNote = viewModel::saveNote,
                  onCopyVerse = { bName, ch, vNum, text ->
                    viewModel.copyVerse(context, bName, ch, vNum, text)
                  },
                  onShareVerse = { bName, ch, vNum, text ->
                    viewModel.shareVerse(context, bName, ch, vNum, text)
                  },
                  onFontSizeChange = viewModel::setFontSize,
                  onThemeChange = viewModel::setReaderTheme,
                  onFocusHandled = viewModel::clearFocusVerse,
                )

                AppTab.LISTEN -> ListenScreen(
                  audioState = audioState,
                  autoAdvanceChapter = prefs.autoAdvanceChapter,
                  onPlayChapter = { bId, ch -> viewModel.listenToChapter(bId, ch) },
                  onTogglePlayPause = viewModel.audioManager::togglePlayPause,
                  onStop = viewModel.audioManager::stop,
                  onPrevVerse = viewModel.audioManager::previousVerse,
                  onNextVerse = viewModel.audioManager::nextVerse,
                  onSeekVerse = viewModel.audioManager::seekToVerseIndex,
                  onSpeedChange = viewModel::setSpeechRate,
                  onSleepTimerChange = viewModel::setSleepTimer,
                  onAutoAdvanceChange = viewModel::setAutoAdvance,
                  onOpenInReader = { bId, ch, v -> viewModel.openChapter(bId, ch, v) },
                  onRefreshTts = viewModel::refreshTtsStatus,
                )

                AppTab.QUIZ -> QuizScreen(
                  quizState = quizState,
                  history = quizHistory,
                  onStartQuiz = viewModel::startQuiz,
                  onSelectOption = viewModel::selectQuizOption,
                  onNextQuestion = viewModel::nextQuizQuestion,
                  onReadReference = { bId, ch -> viewModel.openChapter(bId, ch) },
                )

                AppTab.MORE -> RemindersAndSavedScreen(
                  reminders = prefs.reminders,
                  annotations = allAnnotations,
                  onUpdateReminder = viewModel::updateReminder,
                  onSendTestNotification = viewModel::sendTestNotification,
                  onOpenVerseInReader = { bId, ch, v -> viewModel.openChapter(bId, ch, v) },
                  onShareVerse = { bName, ch, vNum, text ->
                    viewModel.shareVerse(context, bName, ch, vNum, text)
                  },
                  onDeleteAnnotation = viewModel::removeAnnotation,
                )
              }
            }
          }
        }
      }
    }
  }

  if (showBookPicker) {
    BookChapterPickerSheet(
      currentBookId = readerPos.bookId,
      currentChapter = readerPos.chapter,
      onSelectChapter = { bId, ch -> viewModel.openChapter(bId, ch) },
      onDismiss = { showBookPicker = false },
    )
  }

  if (showSearchSheet) {
    SearchBibleSheet(
      results = searchResults,
      onQueryChange = viewModel::search,
      onSelectVerse = { verse -> viewModel.openChapter(verse.bookId, verse.chapter, verse.verseNumber) },
      onDismiss = { showSearchSheet = false },
    )
  }
}

private fun tabIcon(tab: AppTab, selected: Boolean): ImageVector = when (tab) {
  AppTab.TODAY -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
  AppTab.READ -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
  AppTab.LISTEN -> if (selected) Icons.Rounded.Headphones else Icons.Outlined.Headphones
  AppTab.QUIZ -> if (selected) Icons.Rounded.Quiz else Icons.Outlined.Quiz
  AppTab.MORE -> if (selected) Icons.Rounded.NotificationsActive else Icons.Outlined.Notifications
}
