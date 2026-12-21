package com.example.data.local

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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.util.UUID

@Entity(tableName = "study_blocks")
data class StudyBlockEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val cloudId: String = UUID.randomUUID().toString().replace("-", ""),
  val dayOfWeek: String,
  val timeSlot: String,
  val subjectOrSkill: String,
  val focusType: String, // "College", "Skill", "Exam Prep"
  val isCompleted: Boolean = false,
)

@Entity(tableName = "learning_logs")
data class LearningLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val cloudId: String = UUID.randomUUID().toString().replace("-", ""),
  val dateIso: String,
  val topic: String,
  val minutesSpent: Int,
  val note: String,
  val confidence: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "project_checklist",
  primaryKeys = ["projectId", "stepIndex"],
)
data class ProjectChecklistEntity(
  val projectId: String,
  val stepIndex: Int,
  val isDone: Boolean,
)

@Entity(tableName = "doubt_items")
data class DoubtItemEntity(
  @PrimaryKey(autoGenerate = true) val id: Int = 0,
  val cloudId: String = UUID.randomUUID().toString().replace("-", ""),
  val question: String,
  val answer: String,
  val source: String = "offline_kb", // "ai", "offline_kb", "starter"
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "dynamic_curriculum")
data class DynamicCurriculumEntity(
  @PrimaryKey val id: String,
  val itemType: String, // "topic", "resource", "c23_note"
  val title: String,
  val category: String,
  val summary: String,
  val tenglishNote: String,
  val teluguUnicodeNote: String,
  val extraUrl: String,
  val semesterOrLevel: String,
)

@Entity(tableName = "skill_progress")
data class SkillProgressEntity(
  @PrimaryKey val skillId: String,
  val status: String, // "NOT_STARTED", "LEARNING", "COMPLETED"
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "guide_sessions")
data class GuideSessionEntity(
  @PrimaryKey val sessionId: String,
  val title: String,
  val createdAtMillis: Long = System.currentTimeMillis(),
  val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "guide_messages")
data class GuideMessageEntity(
  @PrimaryKey val messageId: String,
  val sessionId: String,
  val role: String, // "user" or "model"
  val text: String,
  val feedback: String = "none", // "none", "like", "dislike"
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Dao
interface StudyBlockDao {
  @Query("SELECT * FROM study_blocks ORDER BY id ASC")
  fun observeAll(): Flow<List<StudyBlockEntity>>

  @Query("SELECT * FROM study_blocks ORDER BY id ASC")
  suspend fun getAllOnce(): List<StudyBlockEntity>

  @Query("SELECT COUNT(*) FROM study_blocks")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(block: StudyBlockEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(blocks: List<StudyBlockEntity>)

  @Query("UPDATE study_blocks SET isCompleted = :completed WHERE id = :id")
  suspend fun setCompleted(id: Int, completed: Boolean)

  @Query("UPDATE study_blocks SET cloudId = :cloudId WHERE id = :id")
  suspend fun updateCloudId(id: Int, cloudId: String)

  @Query("DELETE FROM study_blocks WHERE id = :id")
  suspend fun deleteById(id: Int)

  @Query("DELETE FROM study_blocks")
  suspend fun clearAll()
}

@Dao
interface LearningLogDao {
  @Query("SELECT * FROM learning_logs ORDER BY createdAtMillis DESC")
  fun observeAll(): Flow<List<LearningLogEntity>>

  @Query("SELECT * FROM learning_logs ORDER BY createdAtMillis DESC")
  suspend fun getAllOnce(): List<LearningLogEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(log: LearningLogEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(logs: List<LearningLogEntity>)

  @Query("UPDATE learning_logs SET cloudId = :cloudId WHERE id = :id")
  suspend fun updateCloudId(id: Int, cloudId: String)

  @Query("DELETE FROM learning_logs WHERE id = :id")
  suspend fun deleteById(id: Int)

  @Query("DELETE FROM learning_logs")
  suspend fun clearAll()
}

@Dao
interface ProjectChecklistDao {
  @Query("SELECT * FROM project_checklist")
  fun observeAll(): Flow<List<ProjectChecklistEntity>>

  @Query("SELECT * FROM project_checklist")
  suspend fun getAllOnce(): List<ProjectChecklistEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(entry: ProjectChecklistEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(entries: List<ProjectChecklistEntity>)
}

@Dao
interface DoubtDao {
  @Query("SELECT * FROM doubt_items ORDER BY createdAtMillis DESC")
  fun observeAll(): Flow<List<DoubtItemEntity>>

  @Query("SELECT * FROM doubt_items ORDER BY createdAtMillis DESC")
  suspend fun getAllOnce(): List<DoubtItemEntity>

  @Query("SELECT COUNT(*) FROM doubt_items")
  suspend fun count(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: DoubtItemEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<DoubtItemEntity>)

  @Query("UPDATE doubt_items SET cloudId = :cloudId WHERE id = :id")
  suspend fun updateCloudId(id: Int, cloudId: String)

  @Query("DELETE FROM doubt_items WHERE id = :id")
  suspend fun deleteById(id: Int)

  @Query("DELETE FROM doubt_items")
  suspend fun clearAll()
}

@Dao
interface DynamicCurriculumDao {
  @Query("SELECT * FROM dynamic_curriculum ORDER BY id ASC")
  fun observeAll(): Flow<List<DynamicCurriculumEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(items: List<DynamicCurriculumEntity>)

  @Query("DELETE FROM dynamic_curriculum")
  suspend fun clearAll()
}

@Dao
interface SkillProgressDao {
  @Query("SELECT * FROM skill_progress")
  fun observeAll(): Flow<List<SkillProgressEntity>>

  @Query("SELECT * FROM skill_progress")
  suspend fun getAllOnce(): List<SkillProgressEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(item: SkillProgressEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(items: List<SkillProgressEntity>)
}

@Dao
interface GuideChatDao {
  @Query("SELECT * FROM guide_sessions ORDER BY updatedAtMillis DESC")
  fun observeSessions(): Flow<List<GuideSessionEntity>>

  @Query("SELECT * FROM guide_sessions ORDER BY updatedAtMillis DESC")
  suspend fun getAllSessionsOnce(): List<GuideSessionEntity>

  @Query("SELECT * FROM guide_messages WHERE sessionId = :sessionId ORDER BY createdAtMillis ASC")
  fun observeMessagesForSession(sessionId: String): Flow<List<GuideMessageEntity>>

  @Query("SELECT * FROM guide_messages WHERE sessionId = :sessionId ORDER BY createdAtMillis ASC")
  suspend fun getMessagesForSessionOnce(sessionId: String): List<GuideMessageEntity>

  @Query("SELECT * FROM guide_messages ORDER BY createdAtMillis ASC")
  suspend fun getAllMessagesOnce(): List<GuideMessageEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSession(session: GuideSessionEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSessions(sessions: List<GuideSessionEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessage(message: GuideMessageEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMessages(messages: List<GuideMessageEntity>)

  @Query("UPDATE guide_messages SET feedback = :feedback WHERE messageId = :messageId")
  suspend fun updateMessageFeedback(messageId: String, feedback: String)

  @Query("UPDATE guide_messages SET text = :text WHERE messageId = :messageId")
  suspend fun updateMessageText(messageId: String, text: String)

  @Query("DELETE FROM guide_messages WHERE messageId = :messageId")
  suspend fun deleteMessageById(messageId: String)

  @Query("DELETE FROM guide_messages WHERE sessionId = :sessionId")
  suspend fun deleteMessagesForSession(sessionId: String)

  @Query("DELETE FROM guide_sessions WHERE sessionId = :sessionId")
  suspend fun deleteSessionById(sessionId: String)
}

@Database(
  entities =
    [
      StudyBlockEntity::class,
      LearningLogEntity::class,
      ProjectChecklistEntity::class,
      DoubtItemEntity::class,
      DynamicCurriculumEntity::class,
      SkillProgressEntity::class,
      GuideSessionEntity::class,
      GuideMessageEntity::class,
    ],
  version = 3,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun studyBlockDao(): StudyBlockDao

  abstract fun learningLogDao(): LearningLogDao

  abstract fun projectChecklistDao(): ProjectChecklistDao

  abstract fun doubtDao(): DoubtDao

  abstract fun dynamicCurriculumDao(): DynamicCurriculumDao

  abstract fun skillProgressDao(): SkillProgressDao

  abstract fun guideChatDao(): GuideChatDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    val MIGRATION_1_2 =
      object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL("ALTER TABLE study_blocks ADD COLUMN cloudId TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE learning_logs ADD COLUMN cloudId TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE doubt_items ADD COLUMN cloudId TEXT NOT NULL DEFAULT ''")
          db.execSQL("ALTER TABLE doubt_items ADD COLUMN source TEXT NOT NULL DEFAULT 'offline_kb'")
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS dynamic_curriculum (
              id TEXT NOT NULL PRIMARY KEY,
              itemType TEXT NOT NULL,
              title TEXT NOT NULL,
              category TEXT NOT NULL,
              summary TEXT NOT NULL,
              tenglishNote TEXT NOT NULL,
              teluguUnicodeNote TEXT NOT NULL,
              extraUrl TEXT NOT NULL,
              semesterOrLevel TEXT NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    val MIGRATION_2_3 =
      object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS skill_progress (
              skillId TEXT NOT NULL PRIMARY KEY,
              status TEXT NOT NULL,
              updatedAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS guide_sessions (
              sessionId TEXT NOT NULL PRIMARY KEY,
              title TEXT NOT NULL,
              createdAtMillis INTEGER NOT NULL,
              updatedAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
          )
          db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS guide_messages (
              messageId TEXT NOT NULL PRIMARY KEY,
              sessionId TEXT NOT NULL,
              role TEXT NOT NULL,
              text TEXT NOT NULL,
              feedback TEXT NOT NULL DEFAULT 'none',
              createdAtMillis INTEGER NOT NULL
            )
            """.trimIndent()
          )
        }
      }

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "diploma_mitra.db",
              )
              .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
