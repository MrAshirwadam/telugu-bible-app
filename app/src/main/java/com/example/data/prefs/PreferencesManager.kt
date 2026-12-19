package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ReaderThemeMode
import com.example.data.model.ReminderConfig
import com.example.data.model.ReminderType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.bibleDataStore: DataStore<Preferences> by preferencesDataStore(name = "telugu_bible_prefs")

data class UserPreferences(
  val fontSizeSp: Float = 20f,
  val readerTheme: ReaderThemeMode = ReaderThemeMode.LIGHT,
  val lastBookId: Int = 19, // కీర్తనలు (Psalms)
  val lastChapter: Int = 23,
  val lastVerse: Int = 1,
  val ttsSpeed: Float = 0.95f,
  val autoAdvanceChapter: Boolean = true,
  val streakDays: Int = 0,
  val lastReadDateKey: String = "",
  val reminders: Map<ReminderType, ReminderConfig> = defaultReminders(),
) {
  companion object {
    fun defaultReminders(): Map<ReminderType, ReminderConfig> =
      ReminderType.entries.associateWith { type ->
        ReminderConfig(
          type = type,
          enabled = false,
          hour = type.defaultHour,
          minute = type.defaultMinute,
          daysMask = ReminderConfig.ALL_DAYS_MASK,
        )
      }
  }
}

class PreferencesManager(private val context: Context) {
  private val dataStore = context.bibleDataStore

  val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
    val themeName = prefs[KEY_READER_THEME] ?: ReaderThemeMode.LIGHT.name
    val theme = runCatching { ReaderThemeMode.valueOf(themeName) }.getOrDefault(ReaderThemeMode.LIGHT)

    val reminders = ReminderType.entries.associateWith { type ->
      ReminderConfig(
        type = type,
        enabled = prefs[reminderEnabledKey(type)] ?: false,
        hour = prefs[reminderHourKey(type)] ?: type.defaultHour,
        minute = prefs[reminderMinuteKey(type)] ?: type.defaultMinute,
        daysMask = prefs[reminderDaysKey(type)] ?: ReminderConfig.ALL_DAYS_MASK,
      )
    }

    UserPreferences(
      fontSizeSp = prefs[KEY_FONT_SIZE] ?: 20f,
      readerTheme = theme,
      lastBookId = prefs[KEY_LAST_BOOK_ID] ?: 19,
      lastChapter = prefs[KEY_LAST_CHAPTER] ?: 23,
      lastVerse = prefs[KEY_LAST_VERSE] ?: 1,
      ttsSpeed = prefs[KEY_TTS_SPEED] ?: 0.95f,
      autoAdvanceChapter = prefs[KEY_AUTO_ADVANCE] ?: true,
      streakDays = prefs[KEY_STREAK_DAYS] ?: 0,
      lastReadDateKey = prefs[KEY_LAST_READ_DATE] ?: "",
      reminders = reminders,
    )
  }

  suspend fun getSnapshot(): UserPreferences = preferencesFlow.first()

  suspend fun setFontSize(sizeSp: Float) {
    dataStore.edit { it[KEY_FONT_SIZE] = sizeSp.coerceIn(16f, 28f) }
  }

  suspend fun setReaderTheme(mode: ReaderThemeMode) {
    dataStore.edit { it[KEY_READER_THEME] = mode.name }
  }

  suspend fun setLastRead(bookId: Int, chapter: Int, verse: Int = 1) {
    dataStore.edit {
      it[KEY_LAST_BOOK_ID] = bookId
      it[KEY_LAST_CHAPTER] = chapter
      it[KEY_LAST_VERSE] = verse
    }
  }

  suspend fun recordDailyReadStreak() {
    val today = dateKey(Calendar.getInstance())
    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val yesterday = dateKey(yesterdayCal)

    dataStore.edit { prefs ->
      val lastDate = prefs[KEY_LAST_READ_DATE] ?: ""
      val currentStreak = prefs[KEY_STREAK_DAYS] ?: 0
      when {
        lastDate == today -> Unit
        lastDate == yesterday -> {
          prefs[KEY_STREAK_DAYS] = currentStreak + 1
          prefs[KEY_LAST_READ_DATE] = today
        }
        else -> {
          prefs[KEY_STREAK_DAYS] = 1
          prefs[KEY_LAST_READ_DATE] = today
        }
      }
    }
  }

  suspend fun setTtsSpeed(speed: Float) {
    dataStore.edit { it[KEY_TTS_SPEED] = speed.coerceIn(0.65f, 1.5f) }
  }

  suspend fun setAutoAdvanceChapter(enabled: Boolean) {
    dataStore.edit { it[KEY_AUTO_ADVANCE] = enabled }
  }

  suspend fun saveReminderConfig(config: ReminderConfig) {
    dataStore.edit { prefs ->
      prefs[reminderEnabledKey(config.type)] = config.enabled
      prefs[reminderHourKey(config.type)] = config.hour.coerceIn(0, 23)
      prefs[reminderMinuteKey(config.type)] = config.minute.coerceIn(0, 59)
      prefs[reminderDaysKey(config.type)] = config.daysMask
    }
  }

  private fun dateKey(calendar: Calendar): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)

  companion object {
    private val KEY_FONT_SIZE = floatPreferencesKey("font_size_sp")
    private val KEY_READER_THEME = stringPreferencesKey("reader_theme")
    private val KEY_LAST_BOOK_ID = intPreferencesKey("last_book_id")
    private val KEY_LAST_CHAPTER = intPreferencesKey("last_chapter")
    private val KEY_LAST_VERSE = intPreferencesKey("last_verse")
    private val KEY_TTS_SPEED = floatPreferencesKey("tts_speed")
    private val KEY_AUTO_ADVANCE = booleanPreferencesKey("auto_advance_chapter")
    private val KEY_STREAK_DAYS = intPreferencesKey("streak_days")
    private val KEY_LAST_READ_DATE = stringPreferencesKey("last_read_date")

    private fun reminderEnabledKey(type: ReminderType) = booleanPreferencesKey("rem_enabled_${type.name}")
    private fun reminderHourKey(type: ReminderType) = intPreferencesKey("rem_hour_${type.name}")
    private fun reminderMinuteKey(type: ReminderType) = intPreferencesKey("rem_minute_${type.name}")
    private fun reminderDaysKey(type: ReminderType) = intPreferencesKey("rem_days_${type.name}")
  }
}
