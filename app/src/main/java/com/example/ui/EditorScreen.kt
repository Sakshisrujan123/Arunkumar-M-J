package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.rememberAsyncImagePainter
import com.example.database.LessonPlan
import com.example.database.QuizQuestion
import com.example.utils.PdfGenerator
import com.example.viewmodel.LessonPlanViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: LessonPlanViewModel,
    planId: Int,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var plan by remember { mutableStateOf<LessonPlan?>(null) }
    var quizQuestions by remember { mutableStateOf<List<QuizQuestion>>(emptyList()) }

    // Read plan and quizzes from Room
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

    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Content Details", "Interactive Materials")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = plan?.topic?.ifEmpty { "Edit Lesson Plan" } ?: "Loading...") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = {
                            val currentPlan = plan
                            if (currentPlan != null) {
                                PdfGenerator.generateAndSharePdf(context, currentPlan, quizQuestions)
                            }
                        },
                        modifier = Modifier.padding(end = 8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    ) {
                        Icon(imageVector = Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Print PDF", fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        if (plan == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val lessonPlan = plan!!
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(LightBg),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 840.dp)
                        .background(LightBg)
                ) {
                // High Density Live Sync Metadata Header Strip
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .border(1.dp, BorderLight)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(BadgePurpleBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = AccentPurpleOnContainer,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = lessonPlan.topic.ifEmpty { "Curriculum Chapter Draft" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Teacher Badge (Purple)
                        Row(
                            modifier = Modifier
                                .background(BadgePurpleBg, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(11.dp),
                                tint = AccentPurpleOnContainer
                            )
                            Text(
                                text = lessonPlan.teacherName.ifEmpty { "Lead Teacher" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AccentPurpleOnContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp)
                            )
                        }
                        
                        // Subject Badge (Blue)
                        Row(
                            modifier = Modifier
                                .background(BadgeBlueBg, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                modifier = Modifier.size(11.dp),
                                tint = PrimaryBlueOnContainer
                            )
                            Text(
                                text = lessonPlan.subjectName.ifEmpty { "Subject" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlueOnContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 110.dp)
                            )
                        }
                        
                        // Date Badge (Grey)
                        Row(
                            modifier = Modifier
                                .background(BadgeGrayBg, RoundedCornerShape(6.dp))
                                .border(1.dp, BadgeGrayBorder.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                modifier = Modifier.size(11.dp),
                                tint = SecondaryGrayOnContainer
                            )
                            Text(
                                text = "${lessonPlan.date} ${lessonPlan.month}".trim().ifEmpty { "No Date" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryGrayOnContainer
                            )
                        }
                    }
                }

                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.White,
                    contentColor = SchoolPrimary
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> LessonGeneralForm(
                        lessonPlan = lessonPlan,
                        onPlanUpdated = { updated ->
                            plan = updated
                            viewModel.updateLessonPlan(updated)
                        }
                    )
                    1 -> LessonInteractiveForm(
                        lessonPlan = lessonPlan,
                        quizQuestions = quizQuestions,
                        viewModel = viewModel,
                        onPlanUpdated = { updated ->
                            plan = updated
                            viewModel.updateLessonPlan(updated)
                        }
                    )
                }
            }
        }
    }
}
}

@Composable
fun LessonGeneralForm(
    lessonPlan: LessonPlan,
    onPlanUpdated: (LessonPlan) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        // School & Teacher Meta Cards
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Administrative Header", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    
                    OutlinedTextField(
                        value = lessonPlan.schoolName,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(schoolName = it)) },
                        label = { Text("School / Institute Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = lessonPlan.teacherName,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(teacherName = it)) },
                        label = { Text("Lead Teacher Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Calendar Specs Date, Month, Year
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Class Period / Date", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = lessonPlan.date,
                            onValueChange = { onPlanUpdated(lessonPlan.copy(date = it)) },
                            label = { Text("Date") },
                            placeholder = { Text("e.g. 20") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = lessonPlan.month,
                            onValueChange = { onPlanUpdated(lessonPlan.copy(month = it)) },
                            label = { Text("Month") },
                            placeholder = { Text("e.g. May") },
                            modifier = Modifier.weight(1.2f),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = lessonPlan.year,
                            onValueChange = { onPlanUpdated(lessonPlan.copy(year = it)) },
                            label = { Text("Year") },
                            placeholder = { Text("e.g. 2026") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Subject & Chapter fields
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Syllabus Category", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    
                    OutlinedTextField(
                        value = lessonPlan.subjectName,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(subjectName = it)) },
                        label = { Text("Subject Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = lessonPlan.topic,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(topic = it)) },
                        label = { Text("Chapter / Topic") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Interactive syllabus content textfields
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pedagogical Core Structure", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    
                    OutlinedTextField(
                        value = lessonPlan.objective,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(objective = it)) },
                        label = { Text("Objectives of the Lesson") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = lessonPlan.materialsRequired,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(materialsRequired = it)) },
                        label = { Text("Materials Required & Teaching Aids") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3
                    )

                    OutlinedTextField(
                        value = lessonPlan.activityPlan,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(activityPlan = it)) },
                        label = { Text("Activity Delivery Plan") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 4
                    )

                    OutlinedTextField(
                        value = lessonPlan.assessmentMethod,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(assessmentMethod = it)) },
                        label = { Text("Assessment Method & Tests") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        minLines = 3
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonInteractiveForm(
    lessonPlan: LessonPlan,
    quizQuestions: List<QuizQuestion>,
    viewModel: LessonPlanViewModel,
    onPlanUpdated: (LessonPlan) -> Unit
) {
    val context = LocalContext.current
    val isRecordingState by viewModel.isRecording.collectAsState()
    val activePlayingPath by viewModel.activePlayingPath.collectAsState()

    var showQuizDialog by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<QuizQuestion?>(null) }

    // Request Mic Permission
    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startRecordingAudio { path ->
                Toast.makeText(context, "Explanation audio recording started...", Toast.LENGTH_SHORT).show()
                onPlanUpdated(lessonPlan.copy(audioUrl = path))
            }
        } else {
            Toast.makeText(context, "Microphone access is required to record audio notes.", Toast.LENGTH_LONG).show()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // Embedded Image Aid
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🏞️ Graphic / Class Illustration", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    
                    OutlinedTextField(
                        value = lessonPlan.imageUrl,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(imageUrl = it)) },
                        label = { Text("Image Link URL") },
                        placeholder = { Text("paste public illustration web address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (lessonPlan.imageUrl.isNotEmpty()) {
                        Image(
                            painter = rememberAsyncImagePainter(lessonPlan.imageUrl),
                            contentDescription = "Lesson Graphic Preview",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        // Quick Presets
                        Text("Or choose an academic preset:", style = MaterialTheme.typography.labelSmall)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val presets = listOf(
                                "Science" to "https://images.unsplash.com/photo-1507668077129-56e32842fceb?w=600",
                                "Maths" to "https://images.unsplash.com/photo-1509228468518-180dd4864904?w=600",
                                "History" to "https://images.unsplash.com/photo-1461360370896-922624d12aa1?w=600",
                                "Computers" to "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=600"
                            )
                            presets.forEach { pair ->
                                SuggestionChip(
                                    onClick = { onPlanUpdated(lessonPlan.copy(imageUrl = pair.second)) },
                                    label = { Text(pair.first) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Embedded YouTube Video
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🎥 Class Digital Video Aids", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    
                    OutlinedTextField(
                        value = lessonPlan.videoUrl,
                        onValueChange = { onPlanUpdated(lessonPlan.copy(videoUrl = it)) },
                        label = { Text("Video / Youtube Link URL") },
                        placeholder = { Text("e.g. www.youtube.com/watch?v=...") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    if (lessonPlan.videoUrl.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.VideoLibrary, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Educator Video Attachment Activated", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                Text(lessonPlan.videoUrl, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Embedded Audio explanations
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🎙️ Pronunciation & Voice Note Aid", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                    Text("Record voice notes translating core chapters or reading objectives out loud for regional classrooms.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isRecordingState) {
                            Button(
                                onClick = {
                                    val checkPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                                    if (checkPerm == PackageManager.PERMISSION_GRANTED) {
                                        viewModel.startRecordingAudio { path ->
                                            Toast.makeText(context, "Recording pronunciation started...", Toast.LENGTH_SHORT).show()
                                            onPlanUpdated(lessonPlan.copy(audioUrl = path))
                                        }
                                    } else {
                                        micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Mic, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Record Mic Explanation")
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.stopRecordingAudio { path ->
                                        if (path != null) {
                                            Toast.makeText(context, "Voice note saved!", Toast.LENGTH_SHORT).show()
                                            onPlanUpdated(lessonPlan.copy(audioUrl = path))
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color.Red, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("TAP TO STOP RECORDING", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (!lessonPlan.audioUrl.isNullOrEmpty()) {
                            val path = lessonPlan.audioUrl
                            if (activePlayingPath == path) {
                                IconButton(
                                    onClick = { viewModel.stopAudioPlayback() },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape)
                                        .size(44.dp)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = "Stop Play", tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            } else {
                                IconButton(
                                    onClick = { viewModel.playAudio(path) },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                        .size(44.dp)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play Explanation", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                        }
                    }

                    if (!lessonPlan.audioUrl.isNullOrEmpty()) {
                        Text("Audio note recorded successfully in app database storage.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Student Interactivity: Embedded Quizzes Manager
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🙋‍♀️ Interactive Pupil Quizzes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        FilledTonalButton(
                            onClick = {
                                editingQuestion = null
                                showQuizDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Question", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    if (quizQuestions.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No classroom revision questions added yet. Create interactive multiple-choice questions for students.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            quizQuestions.forEach { q ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(q.questionText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Correct Answer: Choice ${q.correctOption}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                editingQuestion = q
                                                showQuizDialog = true
                                            }) {
                                                Icon(Icons.Default.Edit, contentDescription = "Edit Question", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { viewModel.deleteQuizQuestion(q) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Delete Question", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuizDialog) {
        QuizQuestionEditorDialog(
            lessonPlanId = lessonPlan.id,
            question = editingQuestion,
            onDismiss = { showQuizDialog = false },
            onSave = { q ->
                if (q.id == 0) {
                    viewModel.addQuizQuestion(q)
                } else {
                    viewModel.updateQuizQuestion(q)
                }
                showQuizDialog = false
            }
        )
    }
}

@Composable
fun QuizQuestionEditorDialog(
    lessonPlanId: Int,
    question: QuizQuestion?,
    onDismiss: () -> Unit,
    onSave: (QuizQuestion) -> Unit
) {
    var questionText by remember { mutableStateOf(question?.questionText ?: "") }
    var optionA by remember { mutableStateOf(question?.optionA ?: "") }
    var optionB by remember { mutableStateOf(question?.optionB ?: "") }
    var optionC by remember { mutableStateOf(question?.optionC ?: "") }
    var optionD by remember { mutableStateOf(question?.optionD ?: "") }
    var correctOption by remember { mutableStateOf(question?.correctOption ?: "A") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            LazyColumn(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = if (question == null) "Create MCQ Question" else "Edit MCQ Question",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = { Text("Question Text") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = optionA,
                        onValueChange = { optionA = it },
                        label = { Text("Option A") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = optionB,
                        onValueChange = { optionB = it },
                        label = { Text("Option B") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = optionC,
                        onValueChange = { optionC = it },
                        label = { Text("Option C") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    OutlinedTextField(
                        value = optionD,
                        onValueChange = { optionD = it },
                        label = { Text("Option D") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                item {
                    Text("Select Correct Option:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        listOf("A", "B", "C", "D").forEach { opt ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = correctOption == opt,
                                    onClick = { correctOption = opt }
                                )
                                Text(opt)
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (questionText.isNotEmpty() && optionA.isNotEmpty() && optionB.isNotEmpty()) {
                                    val compiled = QuizQuestion(
                                        id = question?.id ?: 0,
                                        lessonPlanId = lessonPlanId,
                                        questionText = questionText,
                                        optionA = optionA,
                                        optionB = optionB,
                                        optionC = optionC,
                                        optionD = optionD,
                                        correctOption = correctOption
                                    )
                                    onSave(compiled)
                                }
                            },
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save Question")
                        }
                    }
                }
            }
        }
    }
}
