package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    data class GeneratedLessonPlan(
        val objective: String,
        val materialsRequired: String,
        val activityPlan: String,
        val assessmentMethod: String,
        val quizQuestions: List<GeneratedQuizQuestion>
    )

    data class GeneratedQuizQuestion(
        val questionText: String,
        val optionA: String,
        val optionB: String,
        val optionC: String,
        val optionD: String,
        val correctOption: String // "A", "B", "C", "D"
    )

    suspend fun generateLessonPlan(
        schoolName: String,
        teacherName: String,
        subjectName: String,
        topic: String,
        language: String,
        board: String,
        grade: String
    ): GeneratedLessonPlan? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is standard placeholder, cannot make calls.")
            return@withContext null
        }

        val prompt = """
            Create a highly professional academic lesson plan based on standard Indian boards (e.g. CBSE, ICSE, State Syllabus).
            School: $schoolName
            Teacher: $teacherName
            Subject: $subjectName
            Topic/Chapter: $topic
            Grade/Class: $grade
            Board: $board
            Language for the content: $language

            Return the response in JSON format. Provide the response strictly in language: $language.
            The JSON object MUST contain exactly these keys:
            - "objective" (String: Clear objectives of what students will learn)
            - "materialsRequired" (String: List of materials required, labs, charts)
            - "activityPlan" (String: Step-by-step activity plan, duration, teacher and student actions)
            - "assessmentMethod" (String: How student comprehension will be assessed)
            - "quiz" (Array of 3 objects representing interactive multiple choice questions)
               Each quiz object must contain:
               - "questionText" (String: The quiz question)
               - "optionA" (String: Choice A)
               - "optionB" (String: Choice B)
               - "optionC" (String: Choice C)
               - "optionD" (String: Choice D)
               - "correctOption" (String: Must be exactly "A", "B", "C", or "D")

            Return ONLY the valid JSON structure. Do not include markdown code block syntax (like ```json).
        """.trimIndent()

        try {
            // Build request JSON
            val requestJson = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                }
                put("contents", contentsArray)

                // Enforce JSON output format
                put("generationConfig", JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("temperature", 0.3)
                })
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                Log.e(TAG, "API error: ${response.code} ${response.message}")
                return@withContext null
            }

            val responseBody = response.body?.string() ?: return@withContext null
            Log.d(TAG, "Raw Response: $responseBody")

            val rootJson = JSONObject(responseBody)
            val candidates = rootJson.optJSONArray("candidates")
            if (candidates == null || candidates.length() == 0) {
                return@withContext null
            }
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            if (parts.length() == 0) {
                return@withContext null
            }
            val text = parts.getJSONObject(0).getString("text")

            val jsonOutput = JSONObject(text.trim())

            val quizArray = jsonOutput.optJSONArray("quiz")
            val quizList = mutableListOf<GeneratedQuizQuestion>()
            if (quizArray != null) {
                for (i in 0 until quizArray.length()) {
                    val qObj = quizArray.getJSONObject(i)
                    quizList.add(
                        GeneratedQuizQuestion(
                            questionText = qObj.optString("questionText", ""),
                            optionA = qObj.optString("optionA", ""),
                            optionB = qObj.optString("optionB", ""),
                            optionC = qObj.optString("optionC", ""),
                            optionD = qObj.optString("optionD", ""),
                            correctOption = qObj.optString("correctOption", "A")
                        )
                    )
                }
            }

            GeneratedLessonPlan(
                objective = jsonOutput.optString("objective", ""),
                materialsRequired = jsonOutput.optString("materialsRequired", ""),
                activityPlan = jsonOutput.optString("activityPlan", ""),
                assessmentMethod = jsonOutput.optString("assessmentMethod", ""),
                quizQuestions = quizList
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error generating plan with Gemini", e)
            null
        }
    }
}
