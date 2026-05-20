package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.LessonPlan
import com.example.database.QuizQuestion
import com.example.viewmodel.LessonPlanViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizPlayScreen(
    viewModel: LessonPlanViewModel,
    planId: Int,
    onNavigateBack: () -> Unit
) {
    var plan by remember { mutableStateOf<LessonPlan?>(null) }
    var quizQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }

    LaunchedEffect(planId) {
        viewModel.getLessonPlanFlow(planId).collectLatest { lp ->
            if (lp != null) {
                plan = lp
            }
        }
    }

    LaunchedEffect(planId) {
        viewModel.getQuizQuestionsFlow(planId).collectLatest { list ->
            quizQuestions = list
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Revision Quiz", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
            ) {
                if (plan == null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (quizQuestions.isEmpty()) {
                    NoQuizQuestionsView(plan = plan!!, onBack = onNavigateBack)
                } else {
                    ActiveQuizPlay(
                        plan = plan!!,
                        questions = quizQuestions,
                        onBack = onNavigateBack
                    )
                }
            }
        }
    }
}

@Composable
fun NoQuizQuestionsView(plan: LessonPlan, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.HelpOutline,
                    contentDescription = null,
                    modifier = Modifier.size(72.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("No revision quizzes found!", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This chapter lesson plan on '${plan.topic}' doesn't contain any interactive quiz questions yet. Create some inside the lesson's editor 'Interactive Materials' sheet.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onBack, shape = RoundedCornerShape(12.dp)) {
                    Text("Return to Planner")
                }
            }
        }
    }
}

@Composable
fun ActiveQuizPlay(
    plan: LessonPlan,
    questions: List<QuizQuestion>,
    onBack: () -> Unit
) {
    var curIdx by remember { mutableStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }
    var score by remember { mutableStateOf(0) }

    var quizFinished by remember { mutableStateOf(false) }

    val currentQuestion = questions.getOrNull(curIdx)

    if (quizFinished || currentQuestion == null) {
        QuizFinishedPanel(
            plan = plan,
            totalQ = questions.size,
            correctClicks = score,
            onRetake = {
                curIdx = 0
                selectedOption = null
                submitted = false
                score = 0
                quizFinished = false
            },
            onBack = onBack
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header stats indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${curIdx + 1} of ${questions.size}",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Score",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Score: $score",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Simple horizontal progress bar
            val progressPercent = (curIdx + 1).toFloat() / questions.size.toFloat()
            LinearProgressIndicator(
                progress = progressPercent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )

            // Question Card Frame
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = currentQuestion.questionText,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val options = listOf(
                        "A" to currentQuestion.optionA,
                        "B" to currentQuestion.optionB,
                        "C" to currentQuestion.optionC,
                        "D" to currentQuestion.optionD
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        options.forEach { (label, value) ->
                            if (value.trim().isNotEmpty()) {
                                // Determine choice card background color dynamically
                                val cardBg = when {
                                    submitted && label == currentQuestion.correctOption -> Color(0xFFE6F4EA) // Success Green tint
                                    submitted && label == selectedOption && label != currentQuestion.correctOption -> Color(0xFFFCE8E6) // Failure red tint
                                    label == selectedOption -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }

                                val cardBorderColor = when {
                                    submitted && label == currentQuestion.correctOption -> Color(0xFF34A853)
                                    submitted && label == selectedOption && label != currentQuestion.correctOption -> Color(0xFFEA4335)
                                    label == selectedOption -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(cardBg)
                                        .border(1.dp, cardBorderColor, RoundedCornerShape(12.dp))
                                        .clickable(enabled = !submitted) {
                                            selectedOption = label
                                        }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = if (label == selectedOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                shape = CircleShape
                                            )
                                            .size(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            label,
                                            fontWeight = FontWeight.Bold,
                                            color = if (label == selectedOption) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = value,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (submitted && label == currentQuestion.correctOption) Color(0xFF137333) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Reveal instant feedback text
                    if (submitted) {
                        val correct = selectedOption == currentQuestion.correctOption
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (correct) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (correct) Color(0xFF34A853) else Color(0xFFEA4335)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (correct) "Outstanding! Correct!" else "Nice Try! Correct: Choice ${currentQuestion.correctOption}",
                                fontWeight = FontWeight.Bold,
                                color = if (correct) Color(0xFF137333) else Color(0xFFC5221F),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            // Submission Footer Actions
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!submitted) {
                    Button(
                        onClick = {
                            if (selectedOption != null) {
                                submitted = true
                                if (selectedOption == currentQuestion.correctOption) {
                                    score++
                                }
                            }
                        },
                        enabled = selectedOption != null,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Draft Choice Answer", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            if (curIdx + 1 < questions.size) {
                                curIdx++
                                selectedOption = null
                                submitted = false
                            } else {
                                quizFinished = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (curIdx + 1 < questions.size) "Move to Next Question" else "Analyze Final Accomplishments",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuizFinishedPanel(
    plan: LessonPlan,
    totalQ: Int,
    correctClicks: Int,
    onRetake: () -> Unit,
    onBack: () -> Unit
) {
    val finalPercent = if (totalQ > 0) ((correctClicks.toFloat() / totalQ.toFloat()) * 100).toInt() else 0

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Perfect Work, Pupil!",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "${plan.subjectName} • ${plan.topic}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Percentage Bubble
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                        .size(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$finalPercent%",
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Accuracy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "You scored $correctClicks correct out of $totalQ revision questions.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetake,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Retake Quiz")
                    }

                    Button(
                        onClick = onBack,
                        modifier = Modifier.weight(1.2f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Finish Play")
                    }
                }
            }
        }
    }
}
