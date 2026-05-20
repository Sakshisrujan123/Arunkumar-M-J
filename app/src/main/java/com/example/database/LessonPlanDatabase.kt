package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [LessonPlan::class, QuizQuestion::class], version = 1, exportSchema = false)
abstract class LessonPlanDatabase : RoomDatabase() {
    abstract val lessonPlanDao: LessonPlanDao

    companion object {
        @Volatile
        private var INSTANCE: LessonPlanDatabase? = null

        fun getDatabase(context: Context): LessonPlanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LessonPlanDatabase::class.java,
                    "lesson_plan_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
