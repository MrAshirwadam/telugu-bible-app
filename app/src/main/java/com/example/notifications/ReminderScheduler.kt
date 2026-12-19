package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.model.ReminderConfig
import com.example.data.model.ReminderType
import java.util.Calendar

object ReminderScheduler {
  const val EXTRA_REMINDER_TYPE = "extra_reminder_type"

  fun scheduleReminder(context: Context, config: ReminderConfig) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val pendingIntent = buildPendingIntent(context, config.type)

    if (!config.enabled || config.daysMask == 0) {
      alarmManager.cancel(pendingIntent)
      return
    }

    val triggerAtMillis = computeNextTriggerMillis(config)
    alarmManager.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP,
      triggerAtMillis,
      pendingIntent,
    )
  }

  fun cancelReminder(context: Context, type: ReminderType) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.cancel(buildPendingIntent(context, type))
  }

  fun computeNextTriggerMillis(
    config: ReminderConfig,
    now: Calendar = Calendar.getInstance(),
  ): Long {
    val candidate = (now.clone() as Calendar).apply {
      set(Calendar.HOUR_OF_DAY, config.hour)
      set(Calendar.MINUTE, config.minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    if (candidate.timeInMillis <= now.timeInMillis) {
      candidate.add(Calendar.DAY_OF_YEAR, 1)
    }

    // Walk forward up to 7 days to find an enabled weekday
    for (i in 0 until 7) {
      val calDay = candidate.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat
      val zeroBasedDay = calDay - 1
      if (config.isDayEnabled(zeroBasedDay)) {
        return candidate.timeInMillis
      }
      candidate.add(Calendar.DAY_OF_YEAR, 1)
    }

    return candidate.timeInMillis
  }

  private fun buildPendingIntent(context: Context, type: ReminderType): PendingIntent {
    val intent = Intent(context, ReminderReceiver::class.java).apply {
      putExtra(EXTRA_REMINDER_TYPE, type.name)
    }
    return PendingIntent.getBroadcast(
      context,
      type.id,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
