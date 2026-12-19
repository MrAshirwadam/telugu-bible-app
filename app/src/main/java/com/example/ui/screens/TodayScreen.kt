package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyVerseItem
import com.example.data.model.ReadingPlanDay
import com.example.data.seed.BibleBooksSeed
import com.example.data.seed.DevotionalAndQuizSeed
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AntiqueGoldSoft
import com.example.ui.theme.SanctuaryTealDeep
import com.example.ui.theme.TeluguSerifFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayScreen(
  todayVerse: DailyVerseItem,
  lastBookId: Int,
  lastChapter: Int,
  streakDays: Int,
  readChaptersCount: Int,
  savedCount: Int,
  completedPlanDays: Set<Int>,
  bestQuizScoreText: String,
  onReadVerse: (bookId: Int, chapter: Int, verse: Int?) -> Unit,
  onListenChapter: (bookId: Int, chapter: Int) -> Unit,
  onShareTodayVerse: () -> Unit,
  onOpenSearch: () -> Unit,
  onOpenQuiz: () -> Unit,
  onOpenReminders: () -> Unit,
  onTogglePlanDay: (dayNumber: Int, completed: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val lastBook = BibleBooksSeed.getBookById(lastBookId)
  val todayDateLabel = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
  val planDays = DevotionalAndQuizSeed.readingPlanDays
  val completedCount = completedPlanDays.size
  val planFraction = completedCount.toFloat() / planDays.size.toFloat()

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize(),
  ) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      // Header bar
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.app_title_te),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = todayDateLabel,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onOpenSearch,
            modifier = Modifier.testTag("today_search_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = stringResource(R.string.cd_search),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = onOpenReminders,
            modifier = Modifier.testTag("today_reminders_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = "Daily reminders",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }

      // Hero Verse of the Day card
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          tonalElevation = 4.dp,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_verse_hero_card"),
        ) {
          Box(modifier = Modifier.fillMaxWidth()) {
            Image(
              painter = painterResource(id = R.drawable.img_daily_hero),
              contentDescription = stringResource(R.string.cd_daily_hero),
              contentScale = ContentScale.Crop,
              modifier = Modifier.matchParentSize(),
            )
            Box(
              modifier = Modifier
                .matchParentSize()
                .background(
                  Brush.verticalGradient(
                    colors = listOf(
                      SanctuaryTealDeep.copy(alpha = 0.58f),
                      SanctuaryTealDeep.copy(alpha = 0.86f),
                    )
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(999.dp),
                color = AntiqueGoldSoft.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, AntiqueGoldSoft.copy(alpha = 0.6f)),
              ) {
                Text(
                  text = "నేటి వాక్యం • VERSE OF THE DAY",
                  style = MaterialTheme.typography.labelSmall,
                  color = Color(0xFFFFF3D4),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
              }

              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = "“${todayVerse.textTe}”",
                style = MaterialTheme.typography.headlineSmall.copy(
                  fontFamily = TeluguSerifFontFamily,
                  lineHeight = 33.sp,
                  fontWeight = FontWeight.SemiBold,
                ),
                color = Color.White,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "${todayVerse.referenceTe}  •  ${todayVerse.referenceEn}",
                style = MaterialTheme.typography.labelLarge,
                color = AntiqueGoldSoft,
              )
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = todayVerse.reflectionTe,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                color = Color.White.copy(alpha = 0.88f),
              )

              Spacer(modifier = Modifier.height(18.dp))
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Button(
                  onClick = { onReadVerse(todayVerse.bookId, todayVerse.chapter, todayVerse.verseNumber) },
                  colors = ButtonDefaults.buttonColors(
                    containerColor = AntiqueGoldSoft,
                    contentColor = SanctuaryTealDeep,
                  ),
                  contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                  modifier = Modifier.testTag("hero_read_button"),
                ) {
                  Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("చదవండి")
                }
                Surface(
                  shape = CircleShape,
                  color = Color.White.copy(alpha = 0.16f),
                  border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                  modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onListenChapter(todayVerse.bookId, todayVerse.chapter) }
                    .testTag("hero_listen_button"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                  ) {
                    Icon(Icons.Rounded.Headphones, contentDescription = "Listen", tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("వినండి", style = MaterialTheme.typography.labelLarge, color = Color.White)
                  }
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(
                  onClick = onShareTodayVerse,
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f)),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.cd_share_verse),
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
          }
        }
      }

      // Stats Row
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          StatTile(
            icon = Icons.Rounded.LocalFireDepartment,
            value = "$streakDays",
            label = "రోజుల వరుస",
            accent = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            value = "$readChaptersCount",
            label = "చదివిన అధ్యాయాలు",
            accent = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          StatTile(
            icon = Icons.Rounded.Bookmark,
            value = "$savedCount",
            label = "సేవ్ చేసినవి",
            accent = AntiqueGold,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Continue Reading + Daily Quiz Split
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            modifier = Modifier
              .weight(1f)
              .clickable { onReadVerse(lastBookId, lastChapter, null) }
              .testTag("continue_reading_card"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "పఠనం కొనసాగించండి",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
              )
              Text(
                text = "${lastBook.nameTe} $lastChapter",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }

          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.28f)),
            modifier = Modifier
              .weight(1f)
              .clickable(onClick = onOpenQuiz)
              .testTag("today_quiz_card"),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Icon(
                imageVector = Icons.Rounded.Quiz,
                contentDescription = null,
                tint = AntiqueGold,
              )
              Spacer(modifier = Modifier.height(10.dp))
              Text(
                text = "నేటి బైబిల్ క్విజ్",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
              )
              Text(
                text = bestQuizScoreText,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
              )
            }
          }
        }
      }

      // Quick Audio Listening Shelf
      item {
        Column {
          Text(
            text = "తెలుగు ఆడియో బైబిల్ – వెంటనే వినండి",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(10.dp))
          val quickAudio = listOf(
            Triple(19, 23, "యెహోవా నా కాపరి"),
            Triple(19, 91, "దేవుని రక్షణ నీడ"),
            Triple(43, 14, "శాంతి వాగ్దానము"),
            Triple(46, 13, "ప్రేమ గీతము"),
            Triple(45, 8, "అత్యధిక విజయము"),
          )
          LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(quickAudio) { (bId, ch, subtitle) ->
              val book = BibleBooksSeed.getBookById(bId)
              Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                  .width(172.dp)
                  .clickable { onListenChapter(bId, ch) },
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(12.dp),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .size(40.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.PlayArrow,
                      contentDescription = "Listen ${book.nameTe} $ch",
                      tint = MaterialTheme.colorScheme.onPrimary,
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = "${book.nameTe} $ch",
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                    )
                    Text(
                      text = subtitle,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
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

      // 14-day Reading Plan
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "14 రోజుల ఆత్మీయ ప్రయాణం",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "$completedCount / ${planDays.size} రోజులు పూర్తయ్యాయి",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = "${(planFraction * 100).toInt()}%",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
              progress = { planFraction },
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
              color = AntiqueGold,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
          }
        }
      }

      items(planDays, key = { it.dayNumber }) { day ->
        ReadingPlanRow(
          day = day,
          isCompleted = completedPlanDays.contains(day.dayNumber),
          onToggleComplete = { onTogglePlanDay(day.dayNumber, !completedPlanDays.contains(day.dayNumber)) },
          onOpenChapter = { onReadVerse(day.bookId, day.chapter, null) },
        )
      }
    }
  }
}

@Composable
private fun StatTile(
  icon: ImageVector,
  value: String,
  label: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = accent,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ReadingPlanRow(
  day: ReadingPlanDay,
  isCompleted: Boolean,
  onToggleComplete: () -> Unit,
  onOpenChapter: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (isCompleted) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onOpenChapter),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
    ) {
      IconButton(onClick = onToggleComplete) {
        Icon(
          imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
          contentDescription = "Mark day ${day.dayNumber} complete",
          tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "రోజు ${day.dayNumber} • ${day.referenceTe}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = day.titleTe,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "${day.descriptionTe} • ${day.estimatedMinutes} నిమి",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
  }
}
