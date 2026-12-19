package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class Testament(val labelTe: String, val labelEn: String) {
  OLD("పాత నిబంధన", "Old Testament"),
  NEW("కొత్త నిబంధన", "New Testament"),
}

enum class ReaderThemeMode(val labelTe: String, val labelEn: String) {
  LIGHT("వెలుగు", "Light"),
  SEPIA("సెపియా", "Sepia"),
  DARK("రాత్రి", "Night"),
}

enum class HighlightColor(val labelTe: String, val hexLight: Long, val hexDark: Long) {
  NONE("తొలగించు", 0x00000000, 0x00000000),
  GOLD("బంగారం", 0x55E9C46A, 0x55D4A94A),
  SAGE("శాంతి", 0x558AB17D, 0x555E8C61),
  SKY("ఆకాశం", 0x557EA8BE, 0x554E7E97),
  ROSE("గులాబీ", 0x55E09F96, 0x559E5D55),
}

enum class QuizCategory(val labelTe: String, val labelEn: String) {
  DAILY("నేటి ఛాలెంజ్", "Daily Challenge"),
  ALL("అన్ని అంశాలు", "All Topics"),
  OLD_TESTAMENT("పాత నిబంధన", "Old Testament"),
  GOSPELS("సువార్తలు", "Gospels"),
  EPISTLES_PSALMS("కీర్తనలు & పత్రికలు", "Psalms & Epistles"),
}

enum class ReminderType(
  val id: Int,
  val channelId: String,
  val titleTe: String,
  val subtitleTe: String,
  val defaultHour: Int,
  val defaultMinute: Int,
) {
  DAILY_VERSE(
    id = 1001,
    channelId = "telugu_bible_daily_verse",
    titleTe = "ఉదయపు వాక్యం",
    subtitleTe = "ప్రతి రోజు ఉదయం ఒక పరిశుద్ధ వాక్య సందేశం",
    defaultHour = 6,
    defaultMinute = 30,
  ),
  READING_PLAN(
    id = 1002,
    channelId = "telugu_bible_reading_reminder",
    titleTe = "బైబిల్ పఠన రిమైండర్",
    subtitleTe = "మీ రోజువారీ బైబిల్ పఠనాన్ని గుర్తు చేస్తుంది",
    defaultHour = 20,
    defaultMinute = 0,
  ),
  DAILY_QUIZ(
    id = 1003,
    channelId = "telugu_bible_quiz_reminder",
    titleTe = "బైబిల్ క్విజ్ రిమైండర్",
    subtitleTe = "రోజుకు 5 ప్రశ్నలతో మీ వాక్య జ్ఞానాన్ని పెంచుకోండి",
    defaultHour = 19,
    defaultMinute = 0,
  ),
}

data class ReminderConfig(
  val type: ReminderType,
  val enabled: Boolean,
  val hour: Int,
  val minute: Int,
  /** Bitmask where bit 0 = Sunday, bit 1 = Monday, ..., bit 6 = Saturday. */
  val daysMask: Int = ALL_DAYS_MASK,
) {
  fun isDayEnabled(dayIndexSunZero: Int): Boolean = (daysMask and (1 shl dayIndexSunZero)) != 0

  companion object {
    const val ALL_DAYS_MASK = 0b1111111
  }
}

data class BibleBook(
  val id: Int,
  val nameTe: String,
  val nameEn: String,
  val abbreviationTe: String,
  val testament: Testament,
  val totalChapters: Int,
  val availableChapters: List<Int> = emptyList(),
  val categoryTe: String,
) {
  val hasOfflineContent: Boolean
    get() = availableChapters.isNotEmpty()
}

@Entity(
  tableName = "verses",
  indices = [Index(value = ["bookId", "chapter", "verseNumber"], unique = true)],
)
data class VerseEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val bookId: Int,
  val chapter: Int,
  val verseNumber: Int,
  val textTe: String,
  val headingTe: String? = null,
)

@Entity(tableName = "verse_annotations")
data class VerseAnnotationEntity(
  @PrimaryKey val verseKey: String, // "bookId:chapter:verseNumber"
  val bookId: Int,
  val chapter: Int,
  val verseNumber: Int,
  val textTe: String,
  val bookNameTe: String,
  val isBookmarked: Boolean = false,
  val highlightColorName: String = HighlightColor.NONE.name,
  val noteText: String = "",
  val updatedAt: Long = System.currentTimeMillis(),
) {
  val highlightColor: HighlightColor
    get() = runCatching { HighlightColor.valueOf(highlightColorName) }.getOrDefault(HighlightColor.NONE)
}

@Entity(tableName = "reading_plan_progress")
data class ReadingPlanProgressEntity(
  @PrimaryKey val dayNumber: Int,
  val isCompleted: Boolean,
  val completedAt: Long? = null,
)

@Entity(tableName = "chapter_read_progress")
data class ChapterReadEntity(
  @PrimaryKey val chapterKey: String, // "bookId:chapter"
  val bookId: Int,
  val chapter: Int,
  val readAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val categoryName: String,
  val score: Int,
  val totalQuestions: Int,
  val takenAt: Long = System.currentTimeMillis(),
)

data class DailyVerseItem(
  val id: Int,
  val bookId: Int,
  val chapter: Int,
  val verseNumber: Int,
  val referenceTe: String,
  val referenceEn: String,
  val textTe: String,
  val reflectionTe: String,
)

data class ReadingPlanDay(
  val dayNumber: Int,
  val titleTe: String,
  val descriptionTe: String,
  val bookId: Int,
  val chapter: Int,
  val referenceTe: String,
  val estimatedMinutes: Int,
)

data class QuizQuestion(
  val id: Int,
  val category: QuizCategory,
  val questionTe: String,
  val optionsTe: List<String>,
  val correctIndex: Int,
  val referenceTe: String,
  val explanationTe: String,
  val bookId: Int,
  val chapter: Int,
)

fun makeVerseKey(bookId: Int, chapter: Int, verseNumber: Int): String = "$bookId:$chapter:$verseNumber"

fun makeChapterKey(bookId: Int, chapter: Int): String = "$bookId:$chapter"
