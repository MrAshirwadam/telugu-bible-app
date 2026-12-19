package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.model.HighlightColor
import com.example.data.model.ReaderThemeMode
import com.example.data.model.VerseAnnotationEntity
import com.example.data.model.VerseEntity
import com.example.data.model.makeChapterKey
import com.example.data.model.makeVerseKey
import com.example.data.seed.BibleBooksSeed
import com.example.ui.components.NoteEditorDialog
import com.example.ui.components.ReaderAppearanceSheet
import com.example.ui.components.VerseActionSheet
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.SepiaAccent
import com.example.ui.theme.SepiaBg
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SepiaMuted
import com.example.ui.theme.TeluguSerifFontFamily

@Composable
fun ReaderScreen(
  bookId: Int,
  chapter: Int,
  focusVerse: Int?,
  verses: List<VerseEntity>,
  annotations: Map<String, VerseAnnotationEntity>,
  readChapterKeys: Set<String>,
  fontSizeSp: Float,
  themeMode: ReaderThemeMode,
  audioState: AudioPlaybackState,
  onOpenBookPicker: () -> Unit,
  onOpenSearch: () -> Unit,
  onPrevChapter: () -> Unit,
  onNextChapter: () -> Unit,
  onMarkChapterRead: () -> Unit,
  onListenChapter: (Int?) -> Unit,
  onToggleBookmark: (VerseEntity) -> Unit,
  onSetHighlight: (VerseEntity, HighlightColor) -> Unit,
  onSaveNote: (VerseEntity, String) -> Unit,
  onCopyVerse: (String, Int, Int, String) -> Unit,
  onShareVerse: (String, Int, Int, String) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onThemeChange: (ReaderThemeMode) -> Unit,
  onFocusHandled: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val book = BibleBooksSeed.getBookById(bookId)
  val isChapterRead = readChapterKeys.contains(makeChapterKey(bookId, chapter))
  val listState = rememberLazyListState()

  var showAppearanceSheet by remember { mutableStateOf(false) }
  var selectedVerseForAction by remember { mutableStateOf<VerseEntity?>(null) }
  var verseForNoteDialog by remember { mutableStateOf<VerseEntity?>(null) }

  // Reader colors derived from ReaderThemeMode
  val readerBg: Color
  val readerText: Color
  val readerMuted: Color
  val readerAccent: Color
  val readerBarBg: Color
  val isDarkReader: Boolean

  when (themeMode) {
    ReaderThemeMode.LIGHT -> {
      readerBg = MaterialTheme.colorScheme.background
      readerText = MaterialTheme.colorScheme.onBackground
      readerMuted = MaterialTheme.colorScheme.onSurfaceVariant
      readerAccent = MaterialTheme.colorScheme.primary
      readerBarBg = MaterialTheme.colorScheme.surface
      isDarkReader = false
    }
    ReaderThemeMode.SEPIA -> {
      readerBg = SepiaBg
      readerText = SepiaInk
      readerMuted = SepiaMuted
      readerAccent = SepiaAccent
      readerBarBg = Color(0xFFEAE0CA)
      isDarkReader = false
    }
    ReaderThemeMode.DARK -> {
      readerBg = Color(0xFF101417)
      readerText = Color(0xFFEDE7DC)
      readerMuted = Color(0xFFA7A095)
      readerAccent = Color(0xFF83C9DA)
      readerBarBg = Color(0xFF181E23)
      isDarkReader = true
    }
  }

  // Scroll to deep-linked / searched verse
  LaunchedEffect(focusVerse, verses) {
    if (focusVerse != null && verses.isNotEmpty()) {
      val idx = verses.indexOfFirst { it.verseNumber == focusVerse }
      if (idx >= 0) {
        listState.animateScrollToItem(idx)
      }
      onFocusHandled()
    }
  }

  // Auto-scroll when audio speaks this chapter
  val activeAudioVerseNumber = if (
    audioState.isPlaying &&
    audioState.currentBookId == bookId &&
    audioState.currentChapter == chapter
  ) {
    audioState.currentVerse?.verseNumber
  } else null

  LaunchedEffect(activeAudioVerseNumber) {
    if (activeAudioVerseNumber != null && verses.isNotEmpty()) {
      val idx = verses.indexOfFirst { it.verseNumber == activeAudioVerseNumber }
      if (idx >= 0) {
        listState.animateScrollToItem(idx)
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(readerBg),
  ) {
    // Top Reader Bar
    Surface(
      color = readerBarBg,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 4.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = readerAccent.copy(alpha = 0.12f),
          modifier = Modifier
            .clickable(onClick = onOpenBookPicker)
            .testTag("reader_book_picker_button"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Text(
              text = "${book.nameTe} $chapter",
              style = MaterialTheme.typography.titleSmall,
              color = readerAccent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = "Choose book and chapter",
              tint = readerAccent,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(
          onClick = { onListenChapter(null) },
          modifier = Modifier.testTag("reader_listen_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Headphones,
            contentDescription = "Listen to this chapter in Telugu",
            tint = readerAccent,
          )
        }
        IconButton(
          onClick = { showAppearanceSheet = true },
          modifier = Modifier.testTag("reader_appearance_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.FormatSize,
            contentDescription = stringResource(R.string.cd_reader_settings),
            tint = readerText,
          )
        }
        IconButton(onClick = onOpenSearch) {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = stringResource(R.string.cd_search),
            tint = readerText,
          )
        }
      }
    }

    // Main Reading Body
    Box(
      contentAlignment = Alignment.TopCenter,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
    ) {
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 110.dp),
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
      ) {
        // Chapter title block
        item {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 20.dp),
          ) {
            Text(
              text = book.nameTe,
              style = MaterialTheme.typography.headlineMedium,
              color = readerAccent,
            )
            Text(
              text = "అధ్యాయం $chapter • ${book.nameEn} $chapter",
              style = MaterialTheme.typography.bodySmall,
              color = readerMuted,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
              modifier = Modifier
                .width(56.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(AntiqueGold),
            )
          }
        }

        items(verses, key = { it.id }) { verse ->
          val key = makeVerseKey(verse.bookId, verse.chapter, verse.verseNumber)
          val annotation = annotations[key]
          val isAudioActive = activeAudioVerseNumber == verse.verseNumber
          val highlightColor = annotation?.highlightColor ?: HighlightColor.NONE

          val bgColor by animateColorAsState(
            targetValue = when {
              isAudioActive -> AntiqueGold.copy(alpha = 0.24f)
              highlightColor != HighlightColor.NONE -> {
                Color(if (isDarkReader) highlightColor.hexDark else highlightColor.hexLight)
              }
              else -> Color.Transparent
            },
            label = "verse_bg",
          )

          Column(modifier = Modifier.fillMaxWidth()) {
            if (!verse.headingTe.isNullOrBlank()) {
              Text(
                text = verse.headingTe,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = TeluguSerifFontFamily,
                  fontWeight = FontWeight.Bold,
                ),
                color = readerAccent,
                modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
              )
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bgColor,
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .clickable { selectedVerseForAction = verse },
            ) {
              Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(
                  text = buildAnnotatedString {
                    withStyle(
                      SpanStyle(
                        color = readerAccent,
                        fontSize = (fontSizeSp * 0.72f).sp,
                        fontWeight = FontWeight.Bold,
                      )
                    ) {
                      append("${verse.verseNumber}  ")
                    }
                    withStyle(
                      SpanStyle(
                        color = readerText,
                        fontSize = fontSizeSp.sp,
                        fontFamily = TeluguSerifFontFamily,
                      )
                    ) {
                      append(verse.textTe)
                    }
                  },
                  lineHeight = (fontSizeSp * 1.72f).sp,
                )

                if (annotation != null && (annotation.isBookmarked || annotation.noteText.isNotBlank())) {
                  Spacer(modifier = Modifier.height(6.dp))
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    if (annotation.isBookmarked) {
                      Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = "Bookmarked",
                        tint = AntiqueGold,
                        modifier = Modifier.size(16.dp),
                      )
                    }
                    if (annotation.noteText.isNotBlank()) {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                          .clip(RoundedCornerShape(8.dp))
                          .background(readerAccent.copy(alpha = 0.1f))
                          .padding(horizontal = 8.dp, vertical = 3.dp),
                      ) {
                        Icon(
                          imageVector = Icons.Rounded.EditNote,
                          contentDescription = "Has note",
                          tint = readerAccent,
                          modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          text = annotation.noteText,
                          style = MaterialTheme.typography.labelSmall,
                          color = readerText.copy(alpha = 0.85f),
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }
            }
          }
        }

        // End of chapter actions
        item {
          Spacer(modifier = Modifier.height(22.dp))
          HorizontalDivider(color = readerMuted.copy(alpha = 0.25f))
          Spacer(modifier = Modifier.height(18.dp))

          Button(
            onClick = onMarkChapterRead,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isChapterRead) AntiqueGold else readerAccent,
              contentColor = if (isChapterRead) Color(0xFF281904) else Color.White,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("mark_chapter_read_button"),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isChapterRead) "చదివిన అధ్యాయం ✓" else "ఈ అధ్యాయం పూర్తి చేశాను")
          }

          Spacer(modifier = Modifier.height(14.dp))
          Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Surface(
              shape = CircleShape,
              color = readerBarBg,
              border = BorderStroke(1.dp, readerMuted.copy(alpha = 0.25f)),
              modifier = Modifier.clickable(onClick = onPrevChapter),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_previous_chapter), tint = readerText, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("మునుపటి", style = MaterialTheme.typography.labelLarge, color = readerText)
              }
            }
            Surface(
              shape = CircleShape,
              color = readerBarBg,
              border = BorderStroke(1.dp, readerMuted.copy(alpha = 0.25f)),
              modifier = Modifier.clickable(onClick = onNextChapter),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Text("తదుపరి", style = MaterialTheme.typography.labelLarge, color = readerText)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = stringResource(R.string.cd_next_chapter), tint = readerText, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }

  // Sheets & Dialogs
  if (showAppearanceSheet) {
    ReaderAppearanceSheet(
      fontSizeSp = fontSizeSp,
      themeMode = themeMode,
      onFontSizeChange = onFontSizeChange,
      onThemeChange = onThemeChange,
      onDismiss = { showAppearanceSheet = false },
    )
  }

  selectedVerseForAction?.let { verse ->
    val key = makeVerseKey(verse.bookId, verse.chapter, verse.verseNumber)
    VerseActionSheet(
      bookNameTe = book.nameTe,
      verse = verse,
      annotation = annotations[key],
      onToggleBookmark = { onToggleBookmark(verse) },
      onSelectHighlight = { color -> onSetHighlight(verse, color) },
      onOpenNoteDialog = { verseForNoteDialog = verse },
      onListenFromHere = { onListenChapter(verse.verseNumber) },
      onCopy = { onCopyVerse(book.nameTe, verse.chapter, verse.verseNumber, verse.textTe) },
      onShare = { onShareVerse(book.nameTe, verse.chapter, verse.verseNumber, verse.textTe) },
      onDismiss = { selectedVerseForAction = null },
    )
  }

  verseForNoteDialog?.let { verse ->
    val key = makeVerseKey(verse.bookId, verse.chapter, verse.verseNumber)
    NoteEditorDialog(
      referenceTe = "${book.nameTe} ${verse.chapter}:${verse.verseNumber}",
      initialNote = annotations[key]?.noteText.orEmpty(),
      onSave = { note -> onSaveNote(verse, note) },
      onDismiss = { verseForNoteDialog = null },
    )
  }
}
