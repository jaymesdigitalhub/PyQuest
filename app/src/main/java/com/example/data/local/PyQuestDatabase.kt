package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        LessonProgressEntity::class,
        PracticeAnswerEntity::class,
        AssessmentHistoryEntity::class,
        AchievementEntity::class,
        GameProgressEntity::class,
        StreakDayEntity::class,
        DailyQuestStateEntity::class,
        XpLedgerEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PyQuestDatabase : RoomDatabase() {
    abstract fun dao(): PyQuestDao

    companion object {
        @Volatile
        private var INSTANCE: PyQuestDatabase? = null

        fun getInstance(context: Context): PyQuestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PyQuestDatabase::class.java,
                    "pyquest_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
