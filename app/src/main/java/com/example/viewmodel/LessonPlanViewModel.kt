package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.database.*
import com.example.utils.AudioRecorder
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface AiState {
    object Idle : AiState
    object Loading : AiState
    data class Success(val message: String) : AiState
    data class Error(val error: String) : AiState
}

class LessonPlanViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LessonPlanDatabase.getDatabase(application)
    private val repository = LessonPlanRepository(db.lessonPlanDao)

    val allLessonPlans: StateFlow<List<LessonPlan>> = repository.allLessonPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _aiState = MutableStateFlow<AiState>(AiState.Idle)
    val aiState: StateFlow<AiState> = _aiState.asStateFlow()

    // Recording operations
    private val audioRecorder = AudioRecorder(application)
    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _activePlayingPath = MutableStateFlow<String?>(null)
    val activePlayingPath: StateFlow<String?> = _activePlayingPath.asStateFlow()

    fun getLessonPlanFlow(id: Int): Flow<LessonPlan?> = repository.getLessonPlanByIdFlow(id)

    fun getQuizQuestionsFlow(lessonPlanId: Int): Flow<List<QuizQuestion>> =
        repository.getQuizQuestionsForPlan(lessonPlanId)

    // Trigger AI generation using Gemini client
    fun generateLessonWithAi(
        schoolName: String,
        teacherName: String,
        subjectName: String,
        topic: String,
        language: String,
        board: String,
        grade: String,
        onGenerated: (Int) -> Unit
    ) {
        _aiState.value = AiState.Loading
        viewModelScope.launch {
            try {
                val result = GeminiClient.generateLessonPlan(
                    schoolName = schoolName,
                    teacherName = teacherName,
                    subjectName = subjectName,
                    topic = topic,
                    language = language,
                    board = board,
                    grade = grade
                )

                if (result != null) {
                    // Save plan to DB
                    val newPlan = LessonPlan(
                        schoolName = schoolName,
                        teacherName = teacherName,
                        subjectName = subjectName,
                        topic = topic,
                        objective = result.objective,
                        materialsRequired = result.materialsRequired,
                        activityPlan = result.activityPlan,
                        assessmentMethod = result.assessmentMethod,
                        language = language,
                        imageUrl = "",
                        videoUrl = "",
                        audioUrl = ""
                    )
                    val insertedId = repository.insertLessonPlan(newPlan).toInt()

                    // Save nested generated quiz questions
                    result.quizQuestions.forEach { gq ->
                        repository.insertQuizQuestion(
                            QuizQuestion(
                                lessonPlanId = insertedId,
                                questionText = gq.questionText,
                                optionA = gq.optionA,
                                optionB = gq.optionB,
                                optionC = gq.optionC,
                                optionD = gq.optionD,
                                correctOption = gq.correctOption
                            )
                        )
                    }

                    _aiState.value = AiState.Success("Lesson plan in $language successfully structured!")
                    onGenerated(insertedId)
                } else {
                    _aiState.value = AiState.Error("AI generation failed or API Key is missing. Try building it manually!")
                }
            } catch (e: Exception) {
                _aiState.value = AiState.Error(e.message ?: "Unknown error during generating plan")
            }
        }
    }

    fun clearAiState() {
        _aiState.value = AiState.Idle
    }

    // Manual Updates
    fun insertLessonPlan(lessonPlan: LessonPlan, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val id = repository.insertLessonPlan(lessonPlan).toInt()
            onComplete(id)
        }
    }

    fun updateLessonPlan(lessonPlan: LessonPlan) {
        viewModelScope.launch {
            repository.updateLessonPlan(lessonPlan)
        }
    }

    fun deleteLessonPlan(lessonPlan: LessonPlan) {
        viewModelScope.launch {
            repository.deleteLessonPlan(lessonPlan)
        }
    }

    // Quiz functions
    fun addQuizQuestion(question: QuizQuestion) {
        viewModelScope.launch {
            repository.insertQuizQuestion(question)
        }
    }

    fun updateQuizQuestion(question: QuizQuestion) {
        viewModelScope.launch {
            repository.updateQuizQuestion(question)
        }
    }

    fun deleteQuizQuestion(question: QuizQuestion) {
        viewModelScope.launch {
            repository.deleteQuizQuestion(question)
        }
    }

    // Audio tape deck tape operations
    fun startRecordingAudio(onSuccess: (String) -> Unit) {
        val path = audioRecorder.startRecording()
        if (path != null) {
            _isRecording.value = true
            onSuccess(path)
        }
    }

    fun stopRecordingAudio(onComplete: (String?) -> Unit) {
        val path = audioRecorder.stopRecording()
        _isRecording.value = false
        onComplete(path)
    }

    fun playAudio(path: String) {
        _activePlayingPath.value = path
        audioRecorder.playAudio(path) {
            _activePlayingPath.value = null
        }
    }

    fun stopAudioPlayback() {
        audioRecorder.stopPlayback()
        _activePlayingPath.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioRecorder.stopPlayback()
        audioRecorder.stopRecording()
    }
}
