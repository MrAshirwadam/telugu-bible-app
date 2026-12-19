package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChapterReadEntity
import com.example.data.model.QuizResultEntity
import com.example.data.model.ReadingPlanProgressEntity
import com.example.data.model.VerseAnnotationEntity
import com.example.data.model.VerseEntity

@Database(
  entities = [
    VerseEntity::class,
    VerseAnnotationEntity::class,
    ReadingPlanProgressEntity::class,
    ChapterReadEntity::class,
    QuizResultEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class BibleDatabase : RoomDatabase() {
  abstract fun verseDao(): VerseDao
  abstract fun annotationDao(): AnnotationDao
  abstract fun readingProgressDao(): ReadingProgressDao
  abstract fun quizDao(): QuizDao

  companion object {
    @Volatile private var instance: BibleDatabase? = null

    fun getInstance(context: Context): BibleDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          BibleDatabase::class.java,
          "telugu_bible.db",
        )
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { instance = it }
      }
    }
  }
}
