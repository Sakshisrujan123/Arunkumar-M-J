package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.LessonPlan
import com.example.ui.theme.*
import com.example.viewmodel.AiState
import com.example.viewmodel.LessonPlanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: LessonPlanViewModel,
    onNavigateToEdit: (Int) -> Unit,
    onNavigateToPlayQuiz: (Int) -> Unit
) {
    val plans by viewModel.allLessonPlans.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    var showAiDialog by remember { mutableStateOf(false) }

    // Search and Language stats query
    var searchQuery by remember { mutableStateOf("") }
    val filteredPlans = remember(plans, searchQuery) {
        if (searchQuery.trim().isEmpty()) {
            plans
        } else {
            plans.filter {
                it.subjectName.contains(searchQuery, ignoreCase = true) ||
                        it.topic.contains(searchQuery, ignoreCase = true) ||
                        it.schoolName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(PrimaryBlueContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = PrimaryBlueOnContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Lesson Builder",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "St. Xavier's International School",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CoolGray,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.border(width = 1.dp, color = BorderLight)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAiDialog = true },
                containerColor = SchoolPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(bottom = 12.dp, end = 4.dp)
                    .height(44.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome, 
                        contentDescription = "AI Plan Builder",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "AI Draft Builder", 
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(LightBg),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWideScreen = maxWidth >= 720.dp

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 1200.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = if (isWideScreen) 340.dp else 290.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = if (isWideScreen) 100.dp else 80.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DashboardStatsPanel(plansCount = plans.size)
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Search by Subject, Chapter or School") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    if (filteredPlans.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyStateView(
                                onTriggerAiBuilder = { showAiDialog = true },
                                isFiltering = searchQuery.trim().isNotEmpty()
                            )
                        }
                    } else {
                        items(filteredPlans) { plan ->
                            LessonPlanCard(
                                plan = plan,
                                onClick = { onNavigateToEdit(plan.id) },
                                onDelete = { viewModel.deleteLessonPlan(plan) },
                                onPlayQuiz = { onNavigateToPlayQuiz(plan.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAiDialog) {
        AiGeneratorDialog(
            viewModel = viewModel,
            aiState = aiState,
            onDismiss = {
                viewModel.clearAiState()
                showAiDialog = false
            },
            onGeneratedSuccessfully = { newId ->
                viewModel.clearAiState()
                showAiDialog = false
                onNavigateToEdit(newId)
            }
        )
    }
}

@Composable
fun DashboardStatsPanel(plansCount: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Educator Workspace",
                    fontWeight = FontWeight.Bold,
                    color = SchoolPrimary,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Draft curriculum lessons, generate localized materials, and launch classroom revision quizzes.",
                    color = CoolGray,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 15.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(
                        color = PrimaryBlueContainer,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(1.dp, PrimaryBlueContainer.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "$plansCount",
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge,
                    color = PrimaryBlueOnContainer
                )
                Text(
                    text = "Total Plans",
                    style = MaterialTheme.typography.labelSmall,
                    color = PrimaryBlueOnContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun LessonPlanCard(
    plan: LessonPlan,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onPlayQuiz: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, BorderLight)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // High Density Header: School and Language
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = plan.schoolName.ifEmpty { "St. Xavier's International" }.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CoolGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                
                // Language badge
                Box(
                    modifier = Modifier
                        .background(
                            color = PrimaryBlueContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = plan.language,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryBlueOnContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Topic Big Title
            Text(
                text = plan.topic.ifEmpty { "Untitled Lesson Plan" },
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Dynamic short objective preview (Italic, just like the style guide's description text)
            if (plan.objective.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = plan.objective,
                    color = CoolGray,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Meta Info Strip (Visual Badges Row - horizontal scrolling if overflow)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Teacher Badge (Purple)
                Row(
                    modifier = Modifier
                        .background(BadgePurpleBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        tint = AccentPurpleOnContainer
                    )
                    Text(
                        text = plan.teacherName.ifEmpty { "Educator" },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AccentPurpleOnContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 100.dp)
                    )
                }

                // Subject Badge (Blue)
                Row(
                    modifier = Modifier
                        .background(BadgeBlueBg, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        tint = PrimaryBlueOnContainer
                    )
                    Text(
                        text = "${plan.subjectName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlueOnContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 100.dp)
                    )
                }

                // Date Badge (Grey)
                Row(
                    modifier = Modifier
                        .background(BadgeGrayBg, RoundedCornerShape(6.dp))
                        .border(1.dp, BadgeGrayBorder.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(10.dp),
                        tint = SecondaryGrayOnContainer
                    )
                    Text(
                        text = "${plan.date} ${plan.month}".trim().ifEmpty { "No Date" },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryGrayOnContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Divider(color = BorderLight, thickness = 1.dp)

            Spacer(modifier = Modifier.height(8.dp))

            // Action row: Running quiz and Open edit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Delete Button on the left
                IconButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFFFCE8E6), RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Plan",
                        tint = Color(0xFFC5221F),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(
                        onClick = onPlayQuiz,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = AccentPurpleContainer,
                            contentColor = SchoolTertiary
                        ),
                        border = BorderStroke(1.dp, AccentPurpleBorder)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = SchoolTertiary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "MCQ Quiz", 
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onClick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SchoolPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Open Builder", 
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Lesson Plan?") },
            text = { Text("Are you sure you want to permanently delete this chapter's lesson plan?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun EmptyStateView(onTriggerAiBuilder: () -> Unit, isFiltering: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Icon(
                imageVector = if (isFiltering) Icons.Default.FindInPage else Icons.Default.LocalLibrary,
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .padding(8.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isFiltering) "No matching lesson plans found" else "Design Your First Lesson Plan",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (isFiltering) "Try adjusting your keywords in the search bar above." 
                else "Leverage artificial intelligence to generate customized syllabus structured lesson plans in all Indian languages in A4 print layout, or build them by hand.",
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                style = MaterialTheme.typography.bodyMedium
            )
            if (!isFiltering) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onTriggerAiBuilder,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Generative Wizard", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGeneratorDialog(
    viewModel: LessonPlanViewModel,
    aiState: AiState,
    onDismiss: () -> Unit,
    onGeneratedSuccessfully: (Int) -> Unit
) {
    var schoolName by remember { mutableStateOf("") }
    var teacherName by remember { mutableStateOf("") }
    var subjectName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }

    // Language list for CBSE/Syllabus selector
    val languages = listOf("English", "Hindi (हिंदी)", "Kannada (ಕನ್ನಡ)", "Tamil (தமிழ்)", "Telugu (తెలుగు)", "Malayalam (മലയാളം)", "Marathi (मराठी)", "Bengali (বাংলা)", "Gujarati (ગુજરાતી)", "Punjabi (ਪੰਜਾਬੀ)", "Odia (ଓଡ଼ିଆ)")
    var selectedLanguage by remember { mutableStateOf(languages[0]) }

    val boards = listOf("CBSE Board", "ICSE Board", "General State Syllabus", "Karnataka State Syllabus", "Maharashtra State Board")
    var selectedBoard by remember { mutableStateOf(boards[0]) }

    val grades = listOf("Class 1 - 5 (Primary)", "Class 6 - 8 (Middle School)", "Class 9 - 10 (High School)", "Class 11 - 12 (Higher Secondary)")
    var selectedGrade by remember { mutableStateOf(grades[1]) }

    var errors by remember { mutableStateOf("") }

    LaunchedEffect(aiState) {
        if (aiState is AiState.Success) {
            // Note: we parsed ID inside viewmodel success callback
        }
    }

    Dialog(onDismissRequest = { if (aiState !is AiState.Loading) onDismiss() }) {
        Card(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Lesson Builder 🤖",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(onClick = onDismiss, enabled = aiState !is AiState.Loading) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    Text(
                        text = "Fill details to auto-architect comprehensive CBSE-standard outline plan with interactive student quiz questions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                if (aiState is AiState.Loading) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(strokeWidth = 4.dp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "AI is drafting your plan in $selectedLanguage...",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Translating chapters, aligning interactive items and compiling quizzes. Please wait upto 30 seconds.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                } else {
                    item {
                        if (aiState is AiState.Error) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = aiState.error,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        if (errors.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = errors,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = schoolName,
                            onValueChange = { schoolName = it },
                            label = { Text("School Name") },
                            placeholder = { Text("e.g. Kendriya Vidyalaya") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = teacherName,
                            onValueChange = { teacherName = it },
                            label = { Text("Teacher Name") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = subjectName,
                            onValueChange = { subjectName = it },
                            label = { Text("Subject Name") },
                            placeholder = { Text("e.g. Science, Mathematics") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = topic,
                            onValueChange = { topic = it },
                            label = { Text("Chapter Topic") },
                            placeholder = { Text("e.g. Photosynthesis, Triangles") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    item {
                        Text("Academic Board Syllabus", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            boards.forEach { b ->
                                FilterChip(
                                    selected = selectedBoard == b,
                                    onClick = { selectedBoard = b },
                                    label = { Text(b) }
                                )
                            }
                        }
                    }

                    item {
                        Text("Choose Grade Level", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            grades.forEach { g ->
                                FilterChip(
                                    selected = selectedGrade == g,
                                    onClick = { selectedGrade = g },
                                    label = { Text(g) }
                                )
                            }
                        }
                    }

                    item {
                        Text("Syllabus Language", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            languages.forEach { l ->
                                FilterChip(
                                    selected = selectedLanguage == l,
                                    onClick = { selectedLanguage = l },
                                    label = { Text(l) }
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (subjectName.trim().isEmpty() || topic.trim().isEmpty()) {
                                    errors = "Please fill in both Subject name and Chapter Topic."
                                } else {
                                    errors = ""
                                    viewModel.generateLessonWithAi(
                                        schoolName = schoolName,
                                        teacherName = teacherName,
                                        subjectName = subjectName,
                                        topic = topic,
                                        language = selectedLanguage,
                                        board = selectedBoard,
                                        grade = selectedGrade,
                                        onGenerated = onGeneratedSuccessfully
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Draft Academic Plan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
