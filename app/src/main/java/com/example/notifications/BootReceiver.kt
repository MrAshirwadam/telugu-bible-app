package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.prefs.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
    val pendingResult = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val prefs = PreferencesManager(context).getSnapshot()
        prefs.reminders.values.forEach { config ->
          if (config.enabled) {
            ReminderScheduler.scheduleReminder(context, config)
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
