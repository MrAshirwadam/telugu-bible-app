package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.ReminderType
import com.example.data.seed.DevotionalAndQuizSeed

object NotificationHelper {
  const val EXTRA_TARGET_TAB = "extra_target_tab"
  const val EXTRA_BOOK_ID = "extra_book_id"
  const val EXTRA_CHAPTER = "extra_chapter"
  const val EXTRA_VERSE = "extra_verse"

  const val TAB_TODAY = "today"
  const val TAB_READER = "reader"
  const val TAB_LISTEN = "listen"
  const val TAB_QUIZ = "quiz"
  const val TAB_REMINDERS = "reminders"

  fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    val channels = listOf(
      NotificationChannel(
        ReminderType.DAILY_VERSE.channelId,
        context.getString(R.string.channel_daily_verse_name),
        NotificationManager.IMPORTANCE_DEFAULT,
      ).apply {
        description = context.getString(R.string.channel_daily_verse_desc)
      },
      NotificationChannel(
        ReminderType.READING_PLAN.channelId,
        context.getString(R.string.channel_reading_reminder_name),
        NotificationManager.IMPORTANCE_DEFAULT,
      ).apply {
        description = context.getString(R.string.channel_reading_reminder_desc)
      },
      NotificationChannel(
        ReminderType.DAILY_QUIZ.channelId,
        context.getString(R.string.channel_quiz_reminder_name),
        NotificationManager.IMPORTANCE_DEFAULT,
      ).apply {
        description = context.getString(R.string.channel_quiz_reminder_desc)
      },
    )
    channels.forEach { manager.createNotificationChannel(it) }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  fun showReminderNotification(context: Context, type: ReminderType): Boolean {
    createNotificationChannels(context)
    if (!hasNotificationPermission(context)) return false

    val todayVerse = DevotionalAndQuizSeed.getTodayVerse()

    val (title, body, intent) = when (type) {
      ReminderType.DAILY_VERSE -> Triple(
        "నేటి వాక్యం • ${todayVerse.referenceTe}",
        todayVerse.textTe,
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
          putExtra(EXTRA_TARGET_TAB, TAB_READER)
          putExtra(EXTRA_BOOK_ID, todayVerse.bookId)
          putExtra(EXTRA_CHAPTER, todayVerse.chapter)
          putExtra(EXTRA_VERSE, todayVerse.verseNumber)
        },
      )
      ReminderType.READING_PLAN -> Triple(
        "బైబిల్ పఠన సమయం",
        "ఈ రోజు మీ తెలుగు బైబిల్ పఠనాన్ని కొనసాగించండి. చదవడానికి లేదా వినడానికి తట్టండి.",
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
          putExtra(EXTRA_TARGET_TAB, TAB_TODAY)
        },
      )
      ReminderType.DAILY_QUIZ -> Triple(
        "నేటి బైబిల్ క్విజ్ సిద్ధంగా ఉంది!",
        "కేవలం 5 తెలుగు ప్రశ్నలతో మీ వాక్య జ్ఞానాన్ని పరీక్షించుకోండి.",
        Intent(context, MainActivity::class.java).apply {
          flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
          putExtra(EXTRA_TARGET_TAB, TAB_QUIZ)
        },
      )
    }

    val pendingIntent = PendingIntent.getActivity(
      context,
      type.id,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(context, type.channelId)
      .setSmallIcon(R.drawable.ic_notification_bible)
      .setContentTitle(title)
      .setContentText(body)
      .setStyle(NotificationCompat.BigTextStyle().bigText(body))
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setContentIntent(pendingIntent)
      .setAutoCancel(true)
      .build()

    NotificationManagerCompat.from(context).notify(type.id, notification)
    return true
  }
}
