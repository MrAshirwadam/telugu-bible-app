package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.audio.SleepTimerOption
import com.example.audio.TeluguAudioManager
import com.example.audio.TtsAvailability
import com.example.data.seed.BibleBooksSeed
import com.example.ui.theme.AntiqueGoldSoft
import com.example.ui.theme.SanctuaryTealDeep
import com.example.ui.theme.TeluguSerifFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListenScreen(
  audioState: AudioPlaybackState,
  autoAdvanceChapter: Boolean,
  onPlayChapter: (bookId: Int, chapter: Int) -> Unit,
  onTogglePlayPause: () -> Unit,
  onStop: () -> Unit,
  onPrevVerse: () -> Unit,
  onNextVerse: () -> Unit,
  onSeekVerse: (Int) -> Unit,
  onSpeedChange: (Float) -> Unit,
  onSleepTimerChange: (SleepTimerOption) -> Unit,
  onAutoAdvanceChange: (Boolean) -> Unit,
  onOpenInReader: (bookId: Int, chapter: Int, verse: Int?) -> Unit,
  onRefreshTts: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val availableChapters = BibleBooksSeed.availableChapterPairs

  val activeBookId = if (audioState.verses.isNotEmpty()) audioState.currentBookId else 19
  val activeChapter = if (audioState.verses.isNotEmpty()) audioState.currentChapter else 23
  val activeBook = BibleBooksSeed.getBookById(activeBookId)

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize(),
  ) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      // Title
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "తెలుగు ఆడియో బైబిల్",
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "ప్రశాంతంగా తెలుగు వాక్యాన్ని వినండి",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = { onOpenInReader(activeBookId, activeChapter, audioState.currentVerse?.verseNumber) },
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.MenuBook,
              contentDescription = "Open chapter in reader",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // TTS Voice Status Notice (if Telugu pack missing or unavailable)
      if (audioState.availability == TtsAvailability.TELUGU_VOICE_MISSING ||
        audioState.availability == TtsAvailability.UNAVAILABLE
      ) {
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "తెలుగు వాయిస్ ప్యాక్ స్థితి",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = audioState.statusMessageTe
                  ?: "ఉత్తమ తెలుగు ఉచ్చారణ కోసం Android TTS సెట్టింగ్స్ నుండి తెలుగు (India) వాయిస్‌ను ఇన్‌స్టాల్ చేయండి.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { TeluguAudioManager.openTtsSettings(context) },
                ) {
                  Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("TTS సెట్టింగ్స్")
                }
                OutlinedButton(onClick = onRefreshTts) {
                  Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("మళ్ళీ తనిఖీ")
                }
              }
            }
          }
        }
      }

      // Main Audio Player Card
      item {
        Surface(
          shape = RoundedCornerShape(26.dp),
          color = SanctuaryTealDeep,
          tonalElevation = 6.dp,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("audio_player_card"),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  colors = listOf(Color(0xFF1E4D5C), Color(0xFF102A33))
                )
              )
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            ) {
              // Artwork with subtle animated equalizer badge
              Box(contentAlignment = Alignment.BottomCenter) {
                Image(
                  painter = painterResource(id = R.drawable.img_audio_cover),
                  contentDescription = stringResource(R.string.cd_audio_cover),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(168.dp)
                    .clip(RoundedCornerShape(22.dp)),
                )
                if (audioState.isPlaying) {
                  AnimatedWaveformBadge(
                    modifier = Modifier.padding(bottom = 10.dp),
                  )
                }
              }

              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = "${activeBook.nameTe} $activeChapter",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                textAlign = TextAlign.Center,
              )
              Text(
                text = activeBook.nameEn,
                style = MaterialTheme.typography.bodySmall,
                color = AntiqueGoldSoft,
              )

              Spacer(modifier = Modifier.height(14.dp))
              // Active Verse Preview
              Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.09f),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Text(
                  text = audioState.currentVerse?.let {
                    "${it.verseNumber}. ${it.textTe}"
                  } ?: "వినుట ప్రారంభించడానికి క్రింద ప్లే బటన్‌ను నొక్కండి.",
                  style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = TeluguSerifFontFamily,
                    lineHeight = 24.sp,
                  ),
                  color = Color.White.copy(alpha = 0.94f),
                  textAlign = TextAlign.Center,
                  maxLines = 4,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.padding(14.dp),
                )
              }

              // Progress Slider
              if (audioState.verses.size > 1) {
                Spacer(modifier = Modifier.height(12.dp))
                Slider(
                  value = audioState.currentVerseIndex.toFloat(),
                  onValueChange = { onSeekVerse(it.toInt()) },
                  valueRange = 0f..audioState.verses.lastIndex.toFloat(),
                  colors = SliderDefaults.colors(
                    thumbColor = AntiqueGoldSoft,
                    activeTrackColor = AntiqueGoldSoft,
                    inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                  ),
                  modifier = Modifier.fillMaxWidth(),
                )
                Row(
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Text(
                    text = "వచనము ${audioState.currentVerse?.verseNumber ?: 1}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                  )
                  Text(
                    text = "${audioState.currentVerseIndex + 1} / ${audioState.verses.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))
              // Transport Controls
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                IconButton(
                  onClick = onPrevVerse,
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f)),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.cd_previous_verse),
                    tint = Color.White,
                  )
                }

                Button(
                  onClick = {
                    if (audioState.verses.isEmpty()) {
                      onPlayChapter(activeBookId, activeChapter)
                    } else {
                      onTogglePlayPause()
                    }
                  },
                  shape = CircleShape,
                  colors = ButtonDefaults.buttonColors(
                    containerColor = AntiqueGoldSoft,
                    contentColor = SanctuaryTealDeep,
                  ),
                  contentPadding = PaddingValues(0.dp),
                  modifier = Modifier
                    .size(64.dp)
                    .testTag("audio_play_pause_button"),
                ) {
                  Icon(
                    imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play_pause),
                    modifier = Modifier.size(34.dp),
                  )
                }

                IconButton(
                  onClick = onNextVerse,
                  modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f)),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.cd_next_verse),
                    tint = Color.White,
                  )
                }

                if (audioState.hasActiveSession) {
                  IconButton(
                    onClick = onStop,
                    modifier = Modifier
                      .size(48.dp)
                      .clip(CircleShape)
                      .background(Color.White.copy(alpha = 0.12f)),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Stop,
                      contentDescription = stringResource(R.string.cd_stop_audio),
                      tint = Color.White,
                    )
                  }
                }
              }

              if (audioState.sleepRemainingSeconds > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                val min = audioState.sleepRemainingSeconds / 60
                val sec = audioState.sleepRemainingSeconds % 60
                Text(
                  text = "స్లీప్ టైమర్: %02d:%02d".format(min, sec),
                  style = MaterialTheme.typography.labelMedium,
                  color = AntiqueGoldSoft,
                )
              }
            }
          }
        }
      }

      // Playback Settings: Speed, Sleep Timer, Auto-advance
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Text(
              text = "వాయిస్ వేగం (Speed)",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              listOf(0.75f to "0.75×", 0.95f to "1.0×", 1.15f to "1.15×", 1.35f to "1.35×").forEach { (rate, label) ->
                FilterChip(
                  selected = kotlin.math.abs(audioState.speechRate - rate) < 0.08f,
                  onClick = { onSpeedChange(rate) },
                  label = { Text(label) },
                )
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.Bedtime,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "స్లీప్ టైమర్",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              SleepTimerOption.entries.forEach { option ->
                FilterChip(
                  selected = audioState.sleepTimer == option,
                  onClick = { onSleepTimerChange(option) },
                  label = { Text(option.labelTe) },
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "తదుపరి అధ్యాయం ఆటో-ప్లే",
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "ఒక అధ్యాయం పూర్తయ్యాక తదుపరి అధ్యాయాన్ని స్వయంచాలకంగా చదువును",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = autoAdvanceChapter,
                onCheckedChange = onAutoAdvanceChange,
              )
            }
          }
        }
      }

      // Library of Audio-ready Telugu Bible Chapters
      item {
        Text(
          text = "వినడానికి సిద్ధంగా ఉన్న అధ్యాయాలు",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      items(availableChapters, key = { "${it.first}_${it.second}" }) { (bookId, chapter) ->
        val book = BibleBooksSeed.getBookById(bookId)
        val isCurrent = audioState.hasActiveSession &&
          audioState.currentBookId == bookId &&
          audioState.currentChapter == chapter
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = if (isCurrent) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
          } else {
            MaterialTheme.colorScheme.surface
          },
          border = BorderStroke(
            1.dp,
            if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlayChapter(bookId, chapter) },
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                  if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                ),
            ) {
              Icon(
                imageVector = if (isCurrent && audioState.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                contentDescription = "Play ${book.nameTe} $chapter",
                tint = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${book.nameTe} $chapter",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "${book.nameEn} $chapter • ${book.categoryTe}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AnimatedWaveformBadge(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "wave")
  val h1 by transition.animateFloat(
    initialValue = 0.35f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
    label = "h1",
  )
  val h2 by transition.animateFloat(
    initialValue = 0.85f,
    targetValue = 0.3f,
    animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
    label = "h2",
  )
  val h3 by transition.animateFloat(
    initialValue = 0.4f,
    targetValue = 0.95f,
    animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
    label = "h3",
  )
  Surface(
    shape = RoundedCornerShape(999.dp),
    color = Color(0xCC0D242C),
    modifier = modifier,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
      listOf(h1, h2, h3, h2).forEach { fraction ->
        Box(
          modifier = Modifier
            .width(3.dp)
            .height((14f * fraction).dp)
            .clip(RoundedCornerShape(999.dp))
            .background(AntiqueGoldSoft),
        )
      }
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = "వినిపిస్తోంది",
        style = MaterialTheme.typography.labelSmall,
        color = Color.White,
      )
    }
  }
}
