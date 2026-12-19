package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.notifications.NotificationHelper
import com.example.ui.BibleApp
import com.example.ui.BibleViewModel
import com.example.ui.theme.TeluguBibleTheme

class MainActivity : ComponentActivity() {
  private val bibleViewModel: BibleViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    handleIncomingIntent(intent)

    setContent {
      TeluguBibleTheme {
        BibleApp(viewModel = bibleViewModel)
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleIncomingIntent(intent)
  }

  private fun handleIncomingIntent(intent: Intent?) {
    intent ?: return
    val targetTab = intent.getStringExtra(NotificationHelper.EXTRA_TARGET_TAB) ?: return
    val bookId = intent.getIntExtra(NotificationHelper.EXTRA_BOOK_ID, -1).takeIf { it > 0 }
    val chapter = intent.getIntExtra(NotificationHelper.EXTRA_CHAPTER, -1).takeIf { it > 0 }
    val verse = intent.getIntExtra(NotificationHelper.EXTRA_VERSE, -1).takeIf { it > 0 }
    bibleViewModel.handleDeepLink(targetTab, bookId, chapter, verse)
  }
}
