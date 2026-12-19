package com.example.data

import android.content.Context
import com.example.data.db.BibleDatabase
import com.example.data.model.ChapterReadEntity
import com.example.data.model.HighlightColor
import com.example.data.model.QuizResultEntity
import com.example.data.model.ReadingPlanProgressEntity
import com.example.data.model.VerseAnnotationEntity
import com.example.data.model.VerseEntity
import com.example.data.model.makeChapterKey
import com.example.data.model.makeVerseKey
import com.example.data.prefs.PreferencesManager
import com.example.data.prefs.UserPreferences
import com.example.data.seed.BibleBooksSeed
import com.example.data.seed.NewTestamentSeed
import com.example.data.seed.OldTestamentSeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class BibleRepository(context: Context) {
  private val db = BibleDatabase.getInstance(context)
  private val verseDao = db.verseDao()
  private val annotationDao = db.annotationDao()
  private val readingProgressDao = db.readingProgressDao()
  private val quizDao = db.quizDao()

  val preferencesManager = PreferencesManager(context)
  val preferencesFlow: Flow<UserPreferences> = preferencesManager.preferencesFlow

  val allAnnotations: Flow<List<VerseAnnotationEntity>> = annotationDao.observeAll()
  val planProgressFlow: Flow<List<ReadingPlanProgressEntity>> = readingProgressDao.observePlanProgress()
  val readChaptersFlow: Flow<List<ChapterReadEntity>> = readingProgressDao.observeReadChapters()
  val quizHistoryFlow: Flow<List<QuizResultEntity>> = quizDao.observeHistory()

  suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
    if (verseDao.countVerses() == 0) {
      verseDao.insertAll(OldTestamentSeed.verses + NewTestamentSeed.verses)
    }
  }

  fun observeChapter(bookId: Int, chapter: Int): Flow<List<VerseEntity>> =
    verseDao.observeChapter(bookId, chapter)

  suspend fun getChapterVerses(bookId: Int, chapter: Int): List<VerseEntity> =
    withContext(Dispatchers.IO) {
      ensureSeeded()
      verseDao.getChapterSync(bookId, chapter)
    }

  fun observeAnnotationsForChapter(bookId: Int, chapter: Int): Flow<List<VerseAnnotationEntity>> =
    annotationDao.observeForChapter(bookId, chapter)

  suspend fun searchVerses(query: String): List<VerseEntity> = withContext(Dispatchers.IO) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return@withContext emptyList()
    verseDao.searchVerses(trimmed)
  }

  suspend fun toggleBookmark(verse: VerseEntity) = withContext(Dispatchers.IO) {
    val key = makeVerseKey(verse.bookId, verse.chapter, verse.verseNumber)
    val existing = annotationDao.getByKey(key)
    val bookName = BibleBooksSeed.getBookById(verse.bookId).nameTe
    val newBookmarked = !(existing?.isBookmarked ?: false)
    val updated = (existing ?: VerseAnnotationEntity(
      verseKey = key,
      bookId = verse.bookId,
      chapter = verse.chapter,
      verseNumber = verse.verseNumber,
      textTe = verse.textTe,
      bookNameTe = bookName,
    )).copy(
      isBookmarked = newBookmarked,
      updatedAt = System.currentTimeMillis(),
    )
    if (!updated.isBookmarked && updated.highlightColor == HighlightColor.NONE && updated.noteText.isBlank()) {
      annotationDao.deleteByKey(key)
    } else {
      annotationDao.upsert(updated)
    }
  }

  suspend fun setHighlight(verse: VerseEntity, color: HighlightColor) = withContext(Dispatchers.IO) {
    val key = makeVerseKey(verse.bookId, verse.chapter, verse.verseNumber)
    val existing = annotationDao.getByKey(key)
    val bookName = BibleBooksSeed.getBookById(verse.bookId).nameTe
    val updated = (existing ?: VerseAnnotationEntity(
      verseKey = key,
      bookId = verse.bookId,
      chapter = verse.chapter,
      verseNumber = verse.verseNumber,
      textTe = verse.textTe,
      bookNameTe = bookName,
    )).copy(
      highlightColorName = color.name,
      updatedAt = System.currentTimeMillis(),
    )
    if (!updated.isBookmarked && updated.highlightColor == HighlightColor.NONE && updated.noteText.isBlank()) {
      annotationDao.deleteByKey(key)
    } else {
      annotationDao.upsert(updated)
    }
  }

  suspend fun saveNote(verse: VerseEntity, note: String) = withContext(Dispatchers.IO) {
    val key = makeVerseKey(verse.bookId, verse.chapter, verse.verseNumber)
    val existing = annotationDao.getByKey(key)
    val bookName = BibleBooksSeed.getBookById(verse.bookId).nameTe
    val cleaned = note.trim()
    val updated = (existing ?: VerseAnnotationEntity(
      verseKey = key,
      bookId = verse.bookId,
      chapter = verse.chapter,
      verseNumber = verse.verseNumber,
      textTe = verse.textTe,
      bookNameTe = bookName,
    )).copy(
      noteText = cleaned,
      updatedAt = System.currentTimeMillis(),
    )
    if (!updated.isBookmarked && updated.highlightColor == HighlightColor.NONE && updated.noteText.isBlank()) {
      annotationDao.deleteByKey(key)
    } else {
      annotationDao.upsert(updated)
    }
  }

  suspend fun removeAnnotation(key: String) = withContext(Dispatchers.IO) {
    annotationDao.deleteByKey(key)
  }

  suspend fun setReadingPlanDayCompleted(dayNumber: Int, completed: Boolean) =
    withContext(Dispatchers.IO) {
      readingProgressDao.upsertPlanDay(
        ReadingPlanProgressEntity(
          dayNumber = dayNumber,
          isCompleted = completed,
          completedAt = if (completed) System.currentTimeMillis() else null,
        )
      )
      if (completed) {
        preferencesManager.recordDailyReadStreak()
      }
    }

  suspend fun markChapterRead(bookId: Int, chapter: Int) = withContext(Dispatchers.IO) {
    readingProgressDao.markChapterRead(
      ChapterReadEntity(
        chapterKey = makeChapterKey(bookId, chapter),
        bookId = bookId,
        chapter = chapter,
      )
    )
    preferencesManager.recordDailyReadStreak()
  }

  suspend fun recordQuizResult(categoryName: String, score: Int, total: Int) =
    withContext(Dispatchers.IO) {
      quizDao.insertResult(
        QuizResultEntity(
          categoryName = categoryName,
          score = score,
          totalQuestions = total,
        )
      )
    }
}
