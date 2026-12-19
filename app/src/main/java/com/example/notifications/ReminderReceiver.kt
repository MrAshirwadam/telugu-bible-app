package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.model.ReminderType
import com.example.data.prefs.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val typeName = intent.getStringExtra(ReminderScheduler.EXTRA_REMINDER_TYPE) ?: return
    val type = runCatching { ReminderType.valueOf(typeName) }.getOrNull() ?: return

    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val prefs = PreferencesManager(context).getSnapshot()
        val config = prefs.reminders[type] ?: return@launch
        if (config.enabled) {
          NotificationHelper.showReminderNotification(context, type)
          ReminderScheduler.scheduleReminder(context, config)
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
