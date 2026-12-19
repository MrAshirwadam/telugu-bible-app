package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.HighlightColor
import com.example.data.model.ReminderConfig
import com.example.data.model.ReminderType
import com.example.data.model.VerseAnnotationEntity
import com.example.notifications.NotificationHelper
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.TeluguSerifFontFamily
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersAndSavedScreen(
  reminders: Map<ReminderType, ReminderConfig>,
  annotations: List<VerseAnnotationEntity>,
  onUpdateReminder: (ReminderConfig) -> Unit,
  onSendTestNotification: (ReminderType) -> Unit,
  onOpenVerseInReader: (bookId: Int, chapter: Int, verse: Int) -> Unit,
  onShareVerse: (bookNameTe: String, chapter: Int, verseNumber: Int, textTe: String) -> Unit,
  onDeleteAnnotation: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedSection by remember { mutableIntStateOf(0) } // 0 = Reminders, 1 = Saved
  var editingTimeFor by remember { mutableStateOf<ReminderConfig?>(null) }
  var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
  var pendingEnableConfig by remember { mutableStateOf<ReminderConfig?>(null) }
  var pendingTestType by remember { mutableStateOf<ReminderType?>(null) }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    hasPermission = granted
    if (granted) {
      pendingEnableConfig?.let { onUpdateReminder(it.copy(enabled = true)) }
      pendingTestType?.let { onSendTestNotification(it) }
    }
    pendingEnableConfig = null
    pendingTestType = null
  }

  fun requestEnableReminder(config: ReminderConfig) {
    if (config.enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
      pendingEnableConfig = config
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      onUpdateReminder(config)
    }
  }

  fun requestTestNotification(type: ReminderType) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
      pendingTestType = type
      permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      onSendTestNotification(type)
    }
  }

  Box(
    contentAlignment = Alignment.TopCenter,
    modifier = modifier.fillMaxSize(),
  ) {
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 720.dp),
    ) {
      item {
        Text(
          text = "రిమైండర్లు & సేవ్ చేసినవి",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "రోజువారీ నోటిఫికేషన్లు, బుక్‌మార్క్‌లు మరియు మీ గమనికలు",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      item {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          val tabs = listOf("రిమైండర్లు", "సేవ్ చేసినవి (${annotations.size})")
          tabs.forEachIndexed { idx, label ->
            SegmentedButton(
              selected = selectedSection == idx,
              onClick = { selectedSection = idx },
              shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
            ) {
              Text(label, maxLines = 1)
            }
          }
        }
      }

      if (selectedSection == 0) {
        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          item {
            Surface(
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
              border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.35f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.NotificationsNone,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "నోటిఫికేషన్ అనుమతి అవసరం",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                  Text(
                    text = "ప్రతి రోజు తెలుగు వాక్యాన్ని పొందడానికి అనుమతి ఇవ్వండి.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                  )
                }
                Button(
                  onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                  modifier = Modifier.testTag("grant_notifications_button"),
                ) {
                  Text("అనుమతించు")
                }
              }
            }
          }
        }

        items(ReminderType.entries, key = { it.name }) { type ->
          val config = reminders[type] ?: ReminderConfig(
            type = type,
            enabled = false,
            hour = type.defaultHour,
            minute = type.defaultMinute,
          )
          ReminderCard(
            config = config,
            onToggle = { enabled ->
              requestEnableReminder(config.copy(enabled = enabled))
            },
            onEditTime = { editingTimeFor = config },
            onToggleDay = { dayIndex ->
              val updatedMask = config.daysMask xor (1 shl dayIndex)
              onUpdateReminder(config.copy(daysMask = updatedMask))
            },
            onTestNow = { requestTestNotification(type) },
          )
        }
      } else {
        if (annotations.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Bookmark,
                  contentDescription = null,
                  tint = AntiqueGold,
                  modifier = Modifier.size(44.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = "ఇంకా సేవ్ చేసిన వచనాలు లేవు",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "చదువుతున్నప్పుడు ఏ వచనాన్నైనా తట్టి బుక్‌మార్క్ చేయండి, హైలైట్ చేయండి లేదా గమనిక రాయండి.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        } else {
          items(annotations, key = { it.verseKey }) { item ->
            SavedAnnotationCard(
              annotation = item,
              onOpen = { onOpenVerseInReader(item.bookId, item.chapter, item.verseNumber) },
              onShare = { onShareVerse(item.bookNameTe, item.chapter, item.verseNumber, item.textTe) },
              onDelete = { onDeleteAnnotation(item.verseKey) },
            )
          }
        }
      }
    }
  }

  editingTimeFor?.let { config ->
    val timeState = rememberTimePickerState(
      initialHour = config.hour,
      initialMinute = config.minute,
      is24Hour = false,
    )
    AlertDialog(
      onDismissRequest = { editingTimeFor = null },
      title = { Text("${config.type.titleTe} – సమయం") },
      text = {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier.fillMaxWidth(),
        ) {
          TimePicker(state = timeState)
        }
      },
      confirmButton = {
        Button(onClick = {
          val updated = config.copy(hour = timeState.hour, minute = timeState.minute, enabled = true)
          requestEnableReminder(updated)
          editingTimeFor = null
        }) {
          Text("సెట్ చేయి")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingTimeFor = null }) {
          Text("రద్దు")
        }
      },
    )
  }
}

@Composable
private fun ReminderCard(
  config: ReminderConfig,
  onToggle: (Boolean) -> Unit,
  onEditTime: () -> Unit,
  onToggleDay: (Int) -> Unit,
  onTestNow: () -> Unit,
) {
  val dayLabels = listOf("ఆ", "సో", "మం", "బు", "గు", "శు", "శ")
  val timeFormatted = formatHourMinute(config.hour, config.minute)

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      if (config.enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
              if (config.enabled) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceVariant
            ),
        ) {
          Icon(
            imageVector = if (config.enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
            contentDescription = null,
            tint = if (config.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = config.type.titleTe,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = config.type.subtitleTe,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
          )
        }
        Switch(
          checked = config.enabled,
          onCheckedChange = onToggle,
          modifier = Modifier.testTag("reminder_switch_${config.type.name.lowercase()}"),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onEditTime),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Schedule,
              contentDescription = "Change time",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = timeFormatted,
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }

        OutlinedButton(
          onClick = onTestNow,
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
          modifier = Modifier.testTag("test_notification_${config.type.name.lowercase()}"),
        ) {
          Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("పరీక్షించు")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
      Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
      ) {
        dayLabels.forEachIndexed { idx, label ->
          val enabled = config.isDayEnabled(idx)
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(36.dp)
              .clip(CircleShape)
              .background(
                if (enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
              )
              .clickable { onToggleDay(idx) },
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SavedAnnotationCard(
  annotation: VerseAnnotationEntity,
  onOpen: () -> Unit,
  onShare: () -> Unit,
  onDelete: () -> Unit,
) {
  val accentColor = when (annotation.highlightColor) {
    HighlightColor.NONE -> MaterialTheme.colorScheme.primary
    else -> Color(annotation.highlightColor.hexLight).copy(alpha = 1f)
  }
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onOpen),
  ) {
    Row(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .width(5.dp)
          .height(110.dp)
          .background(accentColor),
      )
      Column(
        modifier = Modifier
          .weight(1f)
          .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "${annotation.bookNameTe} ${annotation.chapter}:${annotation.verseNumber}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onShare) {
            Icon(Icons.Rounded.Share, contentDescription = "Share saved verse", modifier = Modifier.size(18.dp))
          }
          IconButton(onClick = onDelete) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove saved item", modifier = Modifier.size(18.dp))
          }
        }
        Text(
          text = annotation.textTe,
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = TeluguSerifFontFamily),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
        )
        if (annotation.noteText.isNotBlank()) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.EditNote,
              contentDescription = null,
              tint = AntiqueGold,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = annotation.noteText,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }
}

private fun formatHourMinute(hour24: Int, minute: Int): String {
  val isPm = hour24 >= 12
  val hour12 = when {
    hour24 == 0 -> 12
    hour24 > 12 -> hour24 - 12
    else -> hour24
  }
  val period = if (isPm) "PM" else "AM"
  return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
}
