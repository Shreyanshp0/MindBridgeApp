package com.example.mindbridgeapp.feature.insights

import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.BentoCard
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.cards.SectionHeader
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekLoadingIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.assessment.presentation.AssessmentViewModel
import com.example.mindbridgeapp.feature.mood.presentation.DashboardMoodUiState
import com.example.mindbridgeapp.feature.mood.presentation.MoodViewModel
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.presentation.PlannerViewModel
import com.example.mindbridgeapp.feature.planner.presentation.session.StudyTimerViewModel

@Composable
fun InsightsRoute(
    onNavigateToMoodHistory: () -> Unit,
    onNavigateToAssessmentIntro: () -> Unit,
    onNavigateToAssessmentHistory: () -> Unit,
    onNavigateToStudyHistory: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToCalmCorner: () -> Unit = {},
    onNavigateToExamJournal: () -> Unit = {},
    viewModel: InsightsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val moodState = DashboardMoodUiState(
        todayEntry = uiState.latestMood,
        isLoading = uiState.isLoading
    )

    InsightsScreen(
        moodState = moodState,
        latestAssessment = uiState.latestAssessment,
        assessmentCount = uiState.assessmentCount,
        todayTasks = uiState.todayTasks,
        completedSessions = uiState.completedSessions,
        onNavigateToMoodHistory = onNavigateToMoodHistory,
        onNavigateToAssessmentIntro = onNavigateToAssessmentIntro,
        onNavigateToAssessmentHistory = onNavigateToAssessmentHistory,
        onNavigateToStudyHistory = onNavigateToStudyHistory,
        onNavigateToCalmCorner = onNavigateToCalmCorner,
        onNavigateToExamJournal = onNavigateToExamJournal,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    moodState: DashboardMoodUiState,
    latestAssessment: AssessmentResultDomain?,
    assessmentCount: Int,
    todayTasks: List<StudyTask>,
    completedSessions: List<StudySession>,
    onNavigateToMoodHistory: () -> Unit,
    onNavigateToAssessmentIntro: () -> Unit,
    onNavigateToAssessmentHistory: () -> Unit,
    onNavigateToStudyHistory: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToCalmCorner: () -> Unit = {},
    onNavigateToExamJournal: () -> Unit = {}
) {
    val focusSessions = completedSessions.filter { it.sessionType == SessionType.FOCUS }
    val totalFocusMinutes = focusSessions.sumOf { (it.actualFocusDurationMillis / 60_000L).toInt() }
    val completedTasksToday = todayTasks.count { it.status == TaskStatus.COMPLETED }
    val taskProgress = if (todayTasks.isNotEmpty()) completedTasksToday.toFloat() / todayTasks.size else 0f

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(title = "Wellness & Study Insights")
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            if (moodState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CalmWeekLoadingIndicator(message = "Loading your insights...")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Study Progress & Focus Stats
                    item {
                        CalmWeekCard {
                            SectionHeader(
                                title = "Study Progress & Focus",
                                subtitle = "Completed focus sessions and today's tasks",
                                actionText = "History",
                                onActionClick = onNavigateToStudyHistory,
                                modifier = Modifier.semantics { heading() }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                BentoCard(
                                    title = "${focusSessions.size}",
                                    subtitle = "Focus sessions",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    modifier = Modifier.weight(1f)
                                ) {}
                                BentoCard(
                                    title = "${totalFocusMinutes}m",
                                    subtitle = "Focused time",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier.weight(1f)
                                ) {}
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Tasks completed",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$completedTasksToday / ${todayTasks.size}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            CalmWeekProgressIndicator(
                                progress = taskProgress,
                                showPercentage = true,
                                height = 8.dp
                            )
                        }
                    }

                    // Weekly Mood Trends
                    item {
                        CalmWeekCard {
                            SectionHeader(
                                title = "Weekly Mood Trends",
                                subtitle = "${moodState.weeklyCheckInCount} of 7 days logged this week",
                                actionText = "Mood History",
                                onActionClick = onNavigateToMoodHistory,
                                modifier = Modifier.semantics { heading() }
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                moodState.weeklyDayItems.forEach { dayItem ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = dayItem.dayLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (dayItem.moodEntry != null) MaterialTheme.colorScheme.secondaryContainer
                                                    else MaterialTheme.colorScheme.surfaceVariant
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayItem.moodEntry?.mood?.emoji ?: "—",
                                                fontSize = if (dayItem.moodEntry != null) 16.sp else 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Stress Assessment Summary
                    item {
                        CalmWeekCard {
                            SectionHeader(
                                title = "Stress Assessment",
                                subtitle = if (assessmentCount > 0) "$assessmentCount completed check-ins" else "No assessments completed yet",
                                actionText = if (assessmentCount > 0) "History" else null,
                                onActionClick = if (assessmentCount > 0) onNavigateToAssessmentHistory else null,
                                modifier = Modifier.semantics { heading() }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (latestAssessment != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                        .padding(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = latestAssessment.category.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Latest score: ${latestAssessment.totalScore}/50",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                CalmWeekOutlinedButton(
                                    text = "Retake Stress Assessment",
                                    onClick = onNavigateToAssessmentIntro,
                                    icon = Icons.Default.Psychology
                                )
                            } else {
                                Text(
                                    text = "Take a brief stress assessment to track your academic stress levels and receive tailored wellness recommendations.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                CalmWeekPrimaryButton(
                                    text = "Start Stress Assessment",
                                    onClick = onNavigateToAssessmentIntro,
                                    icon = Icons.Default.Psychology
                                )
                            }
                        }
                    }

                    // Data-Supported Stress & Workload Pattern (only when underlying data supports it)
                    val unfinishedTasks = todayTasks.count { it.status != TaskStatus.COMPLETED && it.status != TaskStatus.CANCELLED }
                    val todayStress = moodState.todayEntry?.intensity ?: 0
                    if (unfinishedTasks >= 2 && todayStress >= 4) {
                        item {
                            CalmWeekCard(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "Stress & Workload Observation",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "You reported higher stress today ($todayStress/5) with $unfinishedTasks unfinished study tasks. Taking a 2-minute break in Calm Corner or splitting tasks into smaller blocks may help.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Quick History & Support Links
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CalmWeekOutlinedButton(
                                text = "Mood Log",
                                onClick = onNavigateToMoodHistory,
                                icon = Icons.Default.History,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                            CalmWeekOutlinedButton(
                                text = "Study Log",
                                onClick = onNavigateToStudyHistory,
                                icon = Icons.Default.Timer,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CalmWeekOutlinedButton(
                                text = "Calm Corner",
                                onClick = onNavigateToCalmCorner,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                            CalmWeekOutlinedButton(
                                text = "Exam Journal",
                                onClick = onNavigateToExamJournal,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                        }
                    }
                }
            }
        }
    }
}

