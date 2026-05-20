package com.example.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonPlanDao {
    @Query("SELECT * FROM lesson_plans ORDER BY id DESC")
    fun getAllLessonPlans(): Flow<List<LessonPlan>>

    @Query("SELECT * FROM lesson_plans WHERE id = :id")
    fun getLessonPlanByIdFlow(id: Int): Flow<LessonPlan?>

    @Query("SELECT * FROM lesson_plans WHERE id = :id")
    suspend fun getLessonPlanById(id: Int): LessonPlan?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonPlan(lessonPlan: LessonPlan): Long

    @Update
    suspend fun updateLessonPlan(lessonPlan: LessonPlan)

    @Delete
    suspend fun deleteLessonPlan(lessonPlan: LessonPlan)

    // Quiz Questions queries
    @Query("SELECT * FROM quiz_questions WHERE lessonPlanId = :lessonPlanId ORDER BY id ASC")
    fun getQuizQuestionsForPlan(lessonPlanId: Int): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions WHERE lessonPlanId = :lessonPlanId ORDER BY id ASC")
    suspend fun getQuizQuestionsList(lessonPlanId: Int): List<QuizQuestion>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(question: QuizQuestion)

    @Update
    suspend fun updateQuizQuestion(question: QuizQuestion)

    @Delete
    suspend fun deleteQuizQuestion(question: QuizQuestion)

    @Query("DELETE FROM quiz_questions WHERE lessonPlanId = :lessonPlanId")
    suspend fun deleteQuizQuestionsForPlan(lessonPlanId: Int)
}
