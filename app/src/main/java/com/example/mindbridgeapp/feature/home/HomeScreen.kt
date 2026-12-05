package com.example.mindbridgeapp.feature.home

import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopBarAction

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.core.navigation.ScreenRoute
import com.example.mindbridgeapp.core.sync.SyncState
import com.example.mindbridgeapp.core.sync.SyncStatusViewModel
import com.example.mindbridgeapp.core.sync.SyncSummary
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.BentoCard
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.cards.SectionHeader
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekLoadingIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekSuccessMessage
import com.example.mindbridgeapp.core.ui.feedback.SyncStatusBadge
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.presentation.AssessmentViewModel
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import com.example.mindbridgeapp.feature.mood.presentation.DashboardMoodUiState
import com.example.mindbridgeapp.feature.mood.presentation.MoodViewModel
import com.example.mindbridgeapp.feature.mood.presentation.checkin.MoodCheckInSheet
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.presentation.PlannerViewModel

@Composable
fun HomeRoute(
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPrimaryTab: (String) -> Unit,
    onStartStudySession: (taskId: String, title: String) -> Unit,
    modifier: Modifier = Modifier,
    moodViewModel: MoodViewModel = hiltViewModel(),
    plannerViewModel: PlannerViewModel = hiltViewModel(),
    assessmentViewModel: AssessmentViewModel = hiltViewModel(),
    syncStatusViewModel: SyncStatusViewModel = hiltViewModel()
) {
    val dashboardState by moodViewModel.dashboardState.collectAsStateWithLifecycle()
    val saveState by moodViewModel.saveState.collectAsStateWithLifecycle()
    val todayTasks by plannerViewModel.tasksForSelectedDate.collectAsStateWithLifecycle()
    val latestAssessment by assessmentViewModel.latestAssessment.collectAsStateWithLifecycle()
    val syncSummary by syncStatusViewModel.syncSummary.collectAsStateWithLifecycle()

    HomeScreen(
        dashboardState = dashboardState,
        saveState = saveState,
        todayTasks = todayTasks,
        latestAssessment = latestAssessment,
        syncSummary = syncSummary,
        onNavigateToRoute = onNavigateToRoute,
        onNavigateToPrimaryTab = onNavigateToPrimaryTab,
        onStartStudySession = onStartStudySession,
        onSaveMoodCheckIn = { mood, intensity, note ->
            moodViewModel.saveCheckIn(mood, intensity, note) {}
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    dashboardState: DashboardMoodUiState,
    saveState: Result<MoodEntryDomain>?,
    todayTasks: List<StudyTask>,
    latestAssessment: AssessmentResultDomain?,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPrimaryTab: (String) -> Unit,
    onStartStudySession: (taskId: String, title: String) -> Unit,
    onSaveMoodCheckIn: (MoodType, Int, String?) -> Unit,
    modifier: Modifier = Modifier,
    syncSummary: SyncSummary = SyncSummary()
) {
    var showCheckInSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = dashboardState.greeting.ifBlank { "Welcome back" },
                subtitle = DateUtils.formatDateForDisplay(DateUtils.getTodayLocalDate()),
                actions = {
                    if (syncSummary.state != SyncState.ONLINE) {
                        SyncStatusBadge(
                            summary = syncSummary,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }
                    CalmWeekTopBarAction(
                        icon = Icons.Default.NotificationsNone,
                        contentDescription = "Notifications",
                        onClick = { onNavigateToRoute(ScreenRoute.Notifications.route) }
                    )
                    CalmWeekTopBarAction(
                        icon = Icons.Default.AccountCircle,
                        contentDescription = "Profile and Settings",
                        tint = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigateToRoute(ScreenRoute.Profile.route) }
                    )
                }
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (dashboardState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CalmWeekLoadingIndicator(message = "Loading your daily overview...")
                }
            } else {
                HomeDashboardContent(
                    dashboardState = dashboardState,
                    saveState = saveState,
                    todayTasks = todayTasks,
                    latestAssessment = latestAssessment,
                    onOpenCheckIn = { showCheckInSheet = true },
                    onNavigateToRoute = onNavigateToRoute,
                    onNavigateToPrimaryTab = onNavigateToPrimaryTab,
                    onStartStudySession = onStartStudySession
                )
            }
        }
    }

    if (showCheckInSheet) {
        MoodCheckInSheet(
            existingEntry = dashboardState.todayEntry,
            onDismissRequest = { showCheckInSheet = false },
            onSaveCheckIn = { mood, intensity, note ->
                onSaveMoodCheckIn(mood, intensity, note)
                showCheckInSheet = false
            }
        )
    }
}

@Composable
private fun HomeDashboardContent(
    dashboardState: DashboardMoodUiState,
    saveState: Result<MoodEntryDomain>?,
    todayTasks: List<StudyTask>,
    latestAssessment: AssessmentResultDomain?,
    onOpenCheckIn: () -> Unit,
    onNavigateToRoute: (String) -> Unit,
    onNavigateToPrimaryTab: (String) -> Unit,
    onStartStudySession: (taskId: String, title: String) -> Unit
) {
    val completedTasks = todayTasks.count { it.status == TaskStatus.COMPLETED }
    val totalTasks = todayTasks.size
    val studyProgress = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
    val nextSession = todayTasks
        .filter { it.status != TaskStatus.COMPLETED && it.status != TaskStatus.CANCELLED }
        .sortedWith(compareBy<StudyTask> { it.startTime ?: "99:99" }.thenByDescending { it.priority.ordinal })
        .firstOrNull()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (saveState is Result.Success) {
            item {
                CalmWeekSuccessMessage(message = "Your daily exam stress check-in has been saved!")
            }
        }

        // 1. Next Study Session (Primary Action) or Planner CTA
        item {
            if (nextSession != null) {
                CalmWeekCard(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
                    gradientBrush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f),
                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Up Next",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.semantics { heading() }
                        )
                        nextSession.subjectName?.let { subject ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = subject,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = nextSession.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = buildString {
                            if (!nextSession.startTime.isNullOrBlank()) {
                                append("${nextSession.startTime} • ")
                            }
                            append("${nextSession.estimatedDurationMinutes} min")
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    CalmWeekPrimaryButton(
                        text = "Start Studying",
                        onClick = { onStartStudySession(nextSession.id, nextSession.title) },
                        icon = Icons.Default.PlayArrow
                    )
                }
            } else {
                CalmWeekCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                ) {
                    Text(
                        text = "Ready to plan today's study?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Organize your exam topics into focused blocks in the Smart Study Planner.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CalmWeekPrimaryButton(
                        text = "Open Study Planner",
                        onClick = { onNavigateToPrimaryTab(ScreenRoute.PlannerDashboard.route) },
                        icon = Icons.Default.CalendarToday
                    )
                }
            }
        }

        // 2. Today's Study Progress
        item {
            CalmWeekCard(
                onClick = { onNavigateToPrimaryTab(ScreenRoute.PlannerDashboard.route) }
            ) {
                SectionHeader(
                    title = "Today's Study Progress",
                    subtitle = if (totalTasks == 0) "No tasks scheduled today" else "$completedTasks of $totalTasks tasks completed",
                    actionText = "Planner",
                    onActionClick = { onNavigateToPrimaryTab(ScreenRoute.PlannerDashboard.route) },
                    modifier = Modifier.semantics { heading() }
                )

                Spacer(modifier = Modifier.height(12.dp))

                CalmWeekProgressIndicator(
                    progress = studyProgress,
                    showPercentage = true,
                    height = 8.dp
                )
            }
        }

        // 3. Compact Daily Mood & Exam Stress Status (Weekly Trends live in Insights)
        item {
            BentoCard(
                title = "Today's Stress Check-in",
                subtitle = if (dashboardState.todayEntry == null) "Not checked in yet" else "Checked in today",
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                if (dashboardState.todayEntry != null) {
                    val entry = dashboardState.todayEntry
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = entry.mood.emoji, fontSize = 34.sp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.mood.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Exam stress: ${entry.intensity}/5",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CalmWeekOutlinedButton(
                            text = "Update",
                            onClick = onOpenCheckIn,
                            fullWidth = false
                        )
                    }
                } else {
                    Text(
                        text = "Check in on your mood and exam stress in under 30 seconds.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CalmWeekOutlinedButton(
                        text = "Complete Check-in",
                        onClick = onOpenCheckIn
                    )
                }
            }
        }

        // 4. Conditional Latest Stress Assessment
        if (latestAssessment != null) {
            item {
                CalmWeekCard(
                    onClick = { onNavigateToRoute(ScreenRoute.AssessmentResult.createRoute(latestAssessment.id)) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Latest Exam Stress Check",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${latestAssessment.category.label} (${latestAssessment.totalScore}/50)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View Assessment",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 5. Responsive 2-column Exam Stress Toolkit (zero truncated labels)
        item {
            SectionHeader(
                title = "Exam Stress Toolkit",
                subtitle = "Quick support when pressure builds",
                modifier = Modifier.semantics { heading() }
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitTile(
                        title = "Calm Corner",
                        subtitle = "Breathing & grounding",
                        icon = Icons.Default.SelfImprovement,
                        onClick = { onNavigateToRoute(ScreenRoute.CalmCorner.route) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolkitTile(
                        title = "AI Companion",
                        subtitle = "Talk through stress",
                        icon = Icons.Default.AutoAwesome,
                        onClick = { onNavigateToPrimaryTab(ScreenRoute.AISupport.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ToolkitTile(
                        title = "Exam Journal",
                        subtitle = "Private reflections",
                        icon = Icons.Default.Book,
                        onClick = { onNavigateToRoute(ScreenRoute.ExamJournal.route) },
                        modifier = Modifier.weight(1f)
                    )
                    ToolkitTile(
                        title = "Stress Check",
                        subtitle = "Self-assessment",
                        icon = Icons.Default.Psychology,
                        onClick = { onNavigateToRoute(ScreenRoute.AssessmentIntro.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ToolkitTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CalmWeekCard(
        onClick = onClick,
        padding = 14.dp,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
