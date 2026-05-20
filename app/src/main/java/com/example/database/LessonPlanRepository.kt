package com.example.database

import kotlinx.coroutines.flow.Flow

class LessonPlanRepository(private val lessonPlanDao: LessonPlanDao) {
    val allLessonPlans: Flow<List<LessonPlan>> = lessonPlanDao.getAllLessonPlans()

    fun getLessonPlanByIdFlow(id: Int): Flow<LessonPlan?> {
        return lessonPlanDao.getLessonPlanByIdFlow(id)
    }

    suspend fun getLessonPlanById(id: Int): LessonPlan? {
        return lessonPlanDao.getLessonPlanById(id)
    }

    suspend fun insertLessonPlan(lessonPlan: LessonPlan): Long {
        return lessonPlanDao.insertLessonPlan(lessonPlan)
    }

    suspend fun updateLessonPlan(lessonPlan: LessonPlan) {
        return lessonPlanDao.updateLessonPlan(lessonPlan)
    }

    suspend fun deleteLessonPlan(lessonPlan: LessonPlan) {
        return lessonPlanDao.deleteLessonPlan(lessonPlan)
    }

    fun getQuizQuestionsForPlan(lessonPlanId: Int): Flow<List<QuizQuestion>> {
        return lessonPlanDao.getQuizQuestionsForPlan(lessonPlanId)
    }

    suspend fun getQuizQuestionsList(lessonPlanId: Int): List<QuizQuestion> {
        return lessonPlanDao.getQuizQuestionsList(lessonPlanId)
    }

    suspend fun insertQuizQuestion(question: QuizQuestion) {
        lessonPlanDao.insertQuizQuestion(question)
    }

    suspend fun updateQuizQuestion(question: QuizQuestion) {
        lessonPlanDao.updateQuizQuestion(question)
    }

    suspend fun deleteQuizQuestion(question: QuizQuestion) {
        lessonPlanDao.deleteQuizQuestion(question)
    }

    suspend fun deleteQuizQuestionsForPlan(lessonPlanId: Int) {
        lessonPlanDao.deleteQuizQuestionsForPlan(lessonPlanId)
    }
}
