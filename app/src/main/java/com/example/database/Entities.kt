package com.example.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "lesson_plans")
data class LessonPlan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val schoolName: String = "",
    val date: String = "",
    val month: String = "",
    val year: String = "",
    val teacherName: String = "",
    val subjectName: String = "",
    val topic: String = "",
    val objective: String = "",
    val materialsRequired: String = "",
    val activityPlan: String = "",
    val assessmentMethod: String = "",
    val language: String = "English",
    val imageUrl: String = "",
    val videoUrl: String = "",
    val audioUrl: String = ""
)

@Entity(
    tableName = "quiz_questions",
    foreignKeys = [
        ForeignKey(
            entity = LessonPlan::class,
            parentColumns = ["id"],
            childColumns = ["lessonPlanId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["lessonPlanId"])]
)
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonPlanId: Int,
    val questionText: String = "",
    val optionA: String = "",
    val optionB: String = "",
    val optionC: String = "",
    val optionD: String = "",
    val correctOption: String = "A" // "A", "B", "C", "D"
)
