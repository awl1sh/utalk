package com.utalk.apps.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val courseId: String,
    val completed: Boolean = false,
    val scorePercent: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocabulary")
data class VocabularyEntity(
    @PrimaryKey val wordId: String,
    val sourceText: String,
    val translatedText: String,
    val languageCode: String,
    val example: String = "",
    val savedAt: Long = System.currentTimeMillis(),
    val mastered: Boolean = false
)

@Dao
interface LearningDao {
    @Query("SELECT * FROM lesson_progress ORDER BY updatedAt DESC")
    fun observeLessonProgress(): Flow<List<LessonProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLessonProgress(progress: LessonProgressEntity)

    @Query("SELECT * FROM vocabulary WHERE languageCode = :languageCode ORDER BY savedAt DESC")
    fun observeVocabulary(languageCode: String): Flow<List<VocabularyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVocabulary(word: VocabularyEntity)

    @Query("DELETE FROM vocabulary WHERE wordId = :wordId")
    suspend fun deleteVocabulary(wordId: String)

    @Query("UPDATE vocabulary SET mastered = :mastered WHERE wordId = :wordId")
    suspend fun setMastered(wordId: String, mastered: Boolean)
}

@Database(
    entities = [LessonProgressEntity::class, VocabularyEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UtalkDatabase : RoomDatabase() {
    abstract fun learningDao(): LearningDao

    companion object {
        @Volatile private var INSTANCE: UtalkDatabase? = null

        fun getInstance(context: Context): UtalkDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UtalkDatabase::class.java,
                    "utalk-learning.db"
                ).build().also { INSTANCE = it }
            }
    }
}
