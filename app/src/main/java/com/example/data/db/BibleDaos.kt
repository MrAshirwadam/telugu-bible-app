package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ChapterReadEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.ReadingPlanProgressEntity
import com.example.data.model.VerseAnnotationEntity
import com.example.data.model.VerseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VerseDao {
  @Query("SELECT COUNT(*) FROM verses")
  suspend fun countVerses(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(verses: List<VerseEntity>)

  @Query(
    "SELECT * FROM verses WHERE bookId = :bookId AND chapter = :chapter ORDER BY verseNumber ASC"
  )
  fun observeChapter(bookId: Int, chapter: Int): Flow<List<VerseEntity>>

  @Query(
    "SELECT * FROM verses WHERE bookId = :bookId AND chapter = :chapter ORDER BY verseNumber ASC"
  )
  suspend fun getChapterSync(bookId: Int, chapter: Int): List<VerseEntity>

  @Query(
    "SELECT * FROM verses WHERE textTe LIKE '%' || :query || '%' OR headingTe LIKE '%' || :query || '%' ORDER BY bookId ASC, chapter ASC, verseNumber ASC LIMIT 60"
  )
  suspend fun searchVerses(query: String): List<VerseEntity>
}

@Dao
interface AnnotationDao {
  @Query("SELECT * FROM verse_annotations ORDER BY updatedAt DESC")
  fun observeAll(): Flow<List<VerseAnnotationEntity>>

  @Query("SELECT * FROM verse_annotations WHERE bookId = :bookId AND chapter = :chapter")
  fun observeForChapter(bookId: Int, chapter: Int): Flow<List<VerseAnnotationEntity>>

  @Query("SELECT * FROM verse_annotations WHERE verseKey = :key LIMIT 1")
  suspend fun getByKey(key: String): VerseAnnotationEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(annotation: VerseAnnotationEntity)

  @Query("DELETE FROM verse_annotations WHERE verseKey = :key")
  suspend fun deleteByKey(key: String)
}

@Dao
interface ReadingProgressDao {
  @Query("SELECT * FROM reading_plan_progress ORDER BY dayNumber ASC")
  fun observePlanProgress(): Flow<List<ReadingPlanProgressEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPlanDay(entry: ReadingPlanProgressEntity)

  @Query("SELECT * FROM chapter_read_progress ORDER BY readAt DESC")
  fun observeReadChapters(): Flow<List<ChapterReadEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun markChapterRead(entry: ChapterReadEntity)
}

@Dao
interface QuizDao {
  @Query("SELECT * FROM quiz_results ORDER BY takenAt DESC LIMIT 30")
  fun observeHistory(): Flow<List<QuizResultEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertResult(result: QuizResultEntity)
}
