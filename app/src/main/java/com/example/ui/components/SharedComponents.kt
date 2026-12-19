package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.model.BibleBook
import com.example.data.model.HighlightColor
import com.example.data.model.ReaderThemeMode
import com.example.data.model.Testament
import com.example.data.model.VerseAnnotationEntity
import com.example.data.model.VerseEntity
import com.example.data.seed.BibleBooksSeed
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.SepiaBg
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.TeluguSerifFontFamily

@Composable
fun MiniAudioPlayerBar(
  audioState: AudioPlaybackState,
  onTogglePlayPause: () -> Unit,
  onNextVerse: () -> Unit,
  onStop: () -> Unit,
  onOpenPlayer: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = audioState.hasActiveSession,
    enter = fadeIn(),
    exit = fadeOut(),
    modifier = modifier,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
      tonalElevation = 6.dp,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .clickable(onClick = onOpenPlayer)
        .testTag("mini_audio_player"),
    ) {
      Column {
        val progress = if (audioState.verses.isNotEmpty()) {
          (audioState.currentVerseIndex + 1).toFloat() / audioState.verses.size.toFloat()
        } else 0f
        LinearProgressIndicator(
          progress = { progress },
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
          color = AntiqueGold,
          trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .fillMaxWidth()
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
          ) {
            Icon(
              imageVector = Icons.Rounded.Headphones,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(18.dp),
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = audioState.chapterTitleTe,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            val verseNum = audioState.currentVerse?.verseNumber ?: 1
            Text(
              text = "వచనము $verseNum / ${audioState.verses.size}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
              maxLines = 1,
            )
          }
          IconButton(
            onClick = onTogglePlayPause,
            modifier = Modifier.testTag("mini_audio_play_pause"),
          ) {
            Icon(
              imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = stringResource(R.string.cd_play_pause),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          IconButton(onClick = onNextVerse) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = stringResource(R.string.cd_next_verse),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          IconButton(onClick = onStop) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.cd_stop_audio),
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookChapterPickerSheet(
  currentBookId: Int,
  currentChapter: Int,
  onSelectChapter: (bookId: Int, chapter: Int) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTestament by remember {
    mutableStateOf(BibleBooksSeed.getBookById(currentBookId).testament)
  }
  var expandedBookId by remember { mutableStateOf<Int?>(currentBookId) }
  var filterOfflineOnly by remember { mutableStateOf(false) }

  val filteredBooks = remember(selectedTestament, filterOfflineOnly) {
    BibleBooksSeed.allBooks.filter { book ->
      book.testament == selectedTestament && (!filterOfflineOnly || book.hasOfflineContent)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 620.dp)
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = "పుస్తకం & అధ్యాయం ఎంచుకోండి",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(12.dp))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        Testament.entries.forEachIndexed { index, testament ->
          SegmentedButton(
            selected = selectedTestament == testament,
            onClick = { selectedTestament = testament },
            shape = SegmentedButtonDefaults.itemShape(index, Testament.entries.size),
          ) {
            Text(
              text = testament.labelTe,
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))
      FilterChip(
        selected = filterOfflineOnly,
        onClick = { filterOfflineOnly = !filterOfflineOnly },
        label = { Text("ఆఫ్‌లైన్ సిద్ధంగా ఉన్నవి మాత్రమే") },
        leadingIcon = if (filterOfflineOnly) {
          { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
        } else null,
      )

      Spacer(modifier = Modifier.height(8.dp))
      LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(filteredBooks, key = { it.id }) { book ->
          val isExpanded = expandedBookId == book.id
          BookRowItem(
            book = book,
            isExpanded = isExpanded,
            currentBookId = currentBookId,
            currentChapter = currentChapter,
            onToggleExpand = {
              expandedBookId = if (isExpanded) null else book.id
            },
            onChapterClick = { ch ->
              onSelectChapter(book.id, ch)
              onDismiss()
            },
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookRowItem(
  book: BibleBook,
  isExpanded: Boolean,
  currentBookId: Int,
  currentChapter: Int,
  onToggleExpand: () -> Unit,
  onChapterClick: (Int) -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isExpanded) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    },
    border = if (book.id == currentBookId) {
      BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    } else null,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(enabled = book.hasOfflineContent, onClick = onToggleExpand),
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = book.nameTe,
            style = MaterialTheme.typography.titleMedium,
            color = if (book.hasOfflineContent) {
              MaterialTheme.colorScheme.onSurface
            } else {
              MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            },
          )
          Text(
            text = "${book.nameEn} • ${book.categoryTe}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        if (book.hasOfflineContent) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
          ) {
            Text(
              text = "${book.availableChapters.size} అధ్యాయాలు సిద్ధం",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        } else {
          Text(
            text = "త్వరలో",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
          )
        }
      }

      AnimatedVisibility(visible = isExpanded && book.hasOfflineContent) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(top = 12.dp),
        ) {
          book.availableChapters.forEach { chapter ->
            val selected = book.id == currentBookId && chapter == currentChapter
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
              border = BorderStroke(
                1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
              ),
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .clickable { onChapterClick(chapter) },
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              ) {
                Text(
                  text = "$chapter",
                  style = MaterialTheme.typography.titleSmall,
                  color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerseActionSheet(
  bookNameTe: String,
  verse: VerseEntity,
  annotation: VerseAnnotationEntity?,
  onToggleBookmark: () -> Unit,
  onSelectHighlight: (HighlightColor) -> Unit,
  onOpenNoteDialog: () -> Unit,
  onListenFromHere: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    ) {
      Text(
        text = "$bookNameTe ${verse.chapter}:${verse.verseNumber}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = verse.textTe,
        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = TeluguSerifFontFamily),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 4,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "హైలైట్ రంగు",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        HighlightColor.entries.forEach { colorOption ->
          val selected = (annotation?.highlightColor ?: HighlightColor.NONE) == colorOption
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(40.dp)
              .clip(CircleShape)
              .background(
                if (colorOption == HighlightColor.NONE) {
                  MaterialTheme.colorScheme.surfaceVariant
                } else {
                  Color(colorOption.hexLight).copy(alpha = 0.95f)
                }
              )
              .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
              )
              .clickable {
                onSelectHighlight(colorOption)
                onDismiss()
              },
          ) {
            if (colorOption == HighlightColor.NONE) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = colorOption.labelTe,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
              )
            } else if (selected) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = colorOption.labelTe,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(18.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(14.dp))

      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        ActionSheetButton(
          icon = if (annotation?.isBookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
          label = if (annotation?.isBookmarked == true) "సేవ్ అయింది" else "బుక్‌మార్క్",
          onClick = {
            onToggleBookmark()
            onDismiss()
          },
        )
        ActionSheetButton(
          icon = Icons.Rounded.EditNote,
          label = "గమనిక",
          onClick = {
            onDismiss()
            onOpenNoteDialog()
          },
        )
        ActionSheetButton(
          icon = Icons.Rounded.VolumeUp,
          label = "వినండి",
          onClick = {
            onDismiss()
            onListenFromHere()
          },
        )
        ActionSheetButton(
          icon = Icons.Rounded.ContentCopy,
          label = "కాపీ",
          onClick = {
            onCopy()
            onDismiss()
          },
        )
        ActionSheetButton(
          icon = Icons.Rounded.Share,
          label = "పంచుకో",
          onClick = {
            onDismiss()
            onShare()
          },
        )
      }
    }
  }
}

@Composable
private fun ActionSheetButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 8.dp),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(44.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurface,
      maxLines = 1,
    )
  }
}

@Composable
fun NoteEditorDialog(
  referenceTe: String,
  initialNote: String,
  onSave: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var noteText by remember(initialNote) { mutableStateOf(initialNote) }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Text(
          text = "వ్యక్తిగత గమనిక",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = referenceTe,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedTextField(
          value = noteText,
          onValueChange = { noteText = it },
          label = { Text("మీ ధ్యానం లేదా ప్రార్థన గమనిక...") },
          minLines = 4,
          maxLines = 7,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
          horizontalArrangement = Arrangement.End,
          modifier = Modifier.fillMaxWidth(),
        ) {
          TextButton(onClick = onDismiss) {
            Text("రద్దు")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(onClick = {
            onSave(noteText)
            onDismiss()
          }) {
            Text("భద్రపరచు")
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderAppearanceSheet(
  fontSizeSp: Float,
  themeMode: ReaderThemeMode,
  onFontSizeChange: (Float) -> Unit,
  onThemeChange: (ReaderThemeMode) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 24.dp)
        .padding(bottom = 32.dp),
    ) {
      Text(
        text = "పఠన అమరికలు (Reading Style)",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = "అక్షర పరిమాణం: ${fontSizeSp.toInt()} sp",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text("అ", fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Slider(
          value = fontSizeSp,
          onValueChange = onFontSizeChange,
          valueRange = 16f..28f,
          steps = 5,
          modifier = Modifier
            .weight(1f)
            .padding(horizontal = 12.dp),
        )
        Text("అ", fontSize = 24.sp, fontWeight = FontWeight.Bold)
      }

      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "పఠన నేపథ్యం",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))

      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        ReaderThemeMode.entries.forEach { mode ->
          val selected = themeMode == mode
          val (bg, fg) = when (mode) {
            ReaderThemeMode.LIGHT -> Color(0xFFFAF6F0) to Color(0xFF1D1B18)
            ReaderThemeMode.SEPIA -> SepiaBg to SepiaInk
            ReaderThemeMode.DARK -> Color(0xFF14181B) to Color(0xFFEFEAE2)
          }
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = bg,
            border = BorderStroke(
              width = if (selected) 2.5.dp else 1.dp,
              color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .clickable { onThemeChange(mode) },
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.padding(vertical = 14.dp),
            ) {
              Text(
                text = "ఆ",
                style = MaterialTheme.typography.headlineSmall,
                color = fg,
              )
              Text(
                text = mode.labelTe,
                style = MaterialTheme.typography.labelMedium,
                color = fg.copy(alpha = 0.85f),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchBibleSheet(
  results: List<VerseEntity>,
  onQueryChange: (String) -> Unit,
  onSelectVerse: (VerseEntity) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var query by remember { mutableStateOf("") }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 380.dp, max = 640.dp)
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Text(
        text = "వాక్యాన్ని వెతకండి",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(10.dp))
      OutlinedTextField(
        value = query,
        onValueChange = {
          query = it
          onQueryChange(it)
        },
        placeholder = { Text("ఉదా: ప్రేమ, కాపరి, శాంతి, విశ్వాసము...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (query.isNotEmpty()) {
            IconButton(onClick = {
              query = ""
              onQueryChange("")
            }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("search_input"),
      )

      Spacer(modifier = Modifier.height(12.dp))

      if (query.isBlank()) {
        val suggestions = listOf("ప్రేమ", "కాపరి", "శాంతి", "విశ్వాసము", "వెలుగు", "బలము")
        Text(
          text = "ప్రసిద్ధ పదాలు",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          suggestions.take(4).forEach { word ->
            FilterChip(
              selected = false,
              onClick = {
                query = word
                onQueryChange(word)
              },
              label = { Text(word) },
            )
          }
        }
      } else if (results.isEmpty()) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        ) {
          Text(
            text = "\"$query\" కు సంబంధించిన వచనాలు దొరకలేదు.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(vertical = 6.dp),
        ) {
          items(results, key = { it.id }) { verse ->
            val book = BibleBooksSeed.getBookById(verse.bookId)
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onSelectVerse(verse)
                  onDismiss()
                },
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "${book.nameTe} ${verse.chapter}:${verse.verseNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = verse.textTe,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguSerifFontFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}
