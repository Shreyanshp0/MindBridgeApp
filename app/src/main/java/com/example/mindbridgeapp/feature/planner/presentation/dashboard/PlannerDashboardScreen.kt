package com.example.mindbridgeapp.feature.planner.presentation.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopBarAction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekEmptyState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekLoadingIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.model.TaskStatus
import com.example.mindbridgeapp.feature.planner.presentation.PlannerViewModel
import com.example.mindbridgeapp.feature.planner.presentation.subjects.SubjectDialog
import com.example.mindbridgeapp.feature.planner.presentation.subjects.parseHexColor
import com.example.mindbridgeapp.feature.planner.presentation.tasks.TaskCreateSheet

@Composable
fun PlannerDashboardRoute(
    onStartSessionForTask: (taskId: String, title: String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToAIPlanner: () -> Unit = {},
    showBackButton: Boolean = true,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasksForSelectedDate.collectAsStateWithLifecycle()
    val taskCountsByDate by viewModel.taskCountsByDate.collectAsStateWithLifecycle()

    PlannerDashboardScreen(
        selectedDate = uiState.selectedDate,
        weekAnchorDate = uiState.weekAnchorDate,
        selectedSubjectFilterId = uiState.selectedSubjectFilterId,
        subjects = subjects,
        tasks = tasks,
        taskCountsByDate = taskCountsByDate,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        onClearError = { viewModel.clearError() },
        onDateSelected = { viewModel.setSelectedDate(it) },
        onJumpToDate = { viewModel.jumpToDate(it) },
        onPreviousWeek = { viewModel.previousWeek() },
        onNextWeek = { viewModel.nextWeek() },
        onJumpToToday = { viewModel.jumpToToday() },
        onSubjectFilterSelected = { viewModel.setSelectedSubjectFilter(it) },
        onToggleTaskCompletion = { viewModel.toggleTaskCompletion(it) },
        onDeleteTask = { viewModel.deleteTask(it) },
        onSaveSubject = { name, desc, color ->
            viewModel.createSubject(name, desc, color) {}
        },
        onSaveTask = { taskId, subjectId, title, desc, date, time, duration, priority ->
            viewModel.createTask(taskId, subjectId, title, desc, date, time, duration, priority) {}
        },
        onStartSessionForTask = onStartSessionForTask,
        onNavigateToAIPlanner = onNavigateToAIPlanner,
        onNavigateToHistory = onNavigateToHistory,
        onBackClick = onBackClick,
        showBackButton = showBackButton,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerDashboardScreen(
    selectedDate: String,
    selectedSubjectFilterId: String?,
    subjects: List<Subject>,
    tasks: List<StudyTask>,
    onDateSelected: (String) -> Unit,
    onSubjectFilterSelected: (String?) -> Unit,
    onToggleTaskCompletion: (StudyTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onSaveSubject: (name: String, description: String?, colorKey: String) -> Unit,
    onSaveTask: (
        taskId: String?,
        subjectId: String?,
        title: String,
        description: String?,
        scheduledDate: String,
        startTime: String?,
        estimatedDurationMinutes: Int,
        priority: TaskPriority
    ) -> Unit,
    onStartSessionForTask: (taskId: String, title: String) -> Unit,
    onNavigateToHistory: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onClearError: () -> Unit = {},
    onNavigateToAIPlanner: () -> Unit = {},
    weekAnchorDate: String = selectedDate,
    taskCountsByDate: Map<String, Int> = emptyMap(),
    onJumpToDate: (String) -> Unit = onDateSelected,
    onPreviousWeek: () -> Unit = {},
    onNextWeek: () -> Unit = {},
    onJumpToToday: () -> Unit = {},
    showBackButton: Boolean = true
) {
    var showSubjectDialog by remember { mutableStateOf(false) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var selectedTaskToEdit by remember { mutableStateOf<StudyTask?>(null) }

    val completedCount = tasks.count { it.status == TaskStatus.COMPLETED }
    val progress = if (tasks.isNotEmpty()) completedCount.toFloat() / tasks.size else 0f

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = "Study Planner",
                onNavigateBack = if (showBackButton) onBackClick else null,
                actions = {
                    CalmWeekTopBarAction(
                        icon = Icons.Default.History,
                        contentDescription = "Study History",
                        onClick = onNavigateToHistory
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedTaskToEdit = null
                    showTaskSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Task")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            color = MaterialTheme.colorScheme.background
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (errorMessage != null) {
                    item {
                        CalmWeekErrorState(
                            title = "Planner Error",
                            message = errorMessage,
                            retryLabel = "Dismiss",
                            onRetry = onClearError
                        )
                    }
                }

                // Date Selector Row directly below header
                item {
                    val today = DateUtils.getTodayLocalDate()
                    val visibleDates = DateUtils.getDateWindow(weekAnchorDate)
                    val monthLabel = DateUtils.formatMonthYear(selectedDate)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (monthLabel.isNotBlank()) monthLabel else "Select Date",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (selectedDate != today) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .clickable { onJumpToToday() }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "Today",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            IconButton(
                                onClick = onPreviousWeek,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Previous week",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = onNextWeek,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Next week",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleDates, key = { it }) { date ->
                            val isSelected = date == selectedDate
                            val isToday = date == today
                            val hasTasks = (taskCountsByDate[date] ?: 0) > 0

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else if (isToday) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { onDateSelected(date) }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = DateUtils.getShortDayName(date),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = date.takeLast(2),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                when {
                                                    hasTasks && isSelected -> MaterialTheme.colorScheme.onPrimary
                                                    hasTasks -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                                                }
                                            )
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact AI Study Planner Entry + Today's Progress
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CalmWeekCard(
                            onClick = onNavigateToAIPlanner,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "AI Study Planner",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Generate",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open AI Study Planner",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        CalmWeekCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = DateUtils.formatDateForDisplay(selectedDate),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$completedCount / ${tasks.size} tasks done",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            CalmWeekProgressIndicator(
                                progress = progress,
                                showPercentage = true,
                                height = 6.dp
                            )
                        }
                    }
                }

                // Subject Filters Row (+ Subject integrated inline)
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            FilterChipItem(
                                name = "All",
                                isSelected = selectedSubjectFilterId == null,
                                onClick = { onSubjectFilterSelected(null) }
                            )
                        }

                        items(subjects, key = { it.id }) { subject ->
                            FilterChipItem(
                                name = subject.name,
                                colorKey = subject.colorKey,
                                isSelected = selectedSubjectFilterId == subject.id,
                                onClick = { onSubjectFilterSelected(subject.id) }
                            )
                        }

                        item {
                            FilterChipItem(
                                name = "+ Subject",
                                isSelected = false,
                                onClick = { showSubjectDialog = true }
                            )
                        }
                    }
                }

                // Task List
                if (isLoading && tasks.isEmpty()) {
                    item {
                        CalmWeekLoadingIndicator(
                            message = "Loading your study schedule...",
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    }
                } else if (tasks.isEmpty()) {
                    val otherDatesWithTasks = taskCountsByDate
                        .filterKeys { it != selectedDate }
                        .filterValues { it > 0 }
                        .toSortedMap()

                    if (otherDatesWithTasks.isNotEmpty()) {
                        item {
                            CalmWeekCard(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            ) {
                                Text(
                                    text = "Tasks Scheduled on Other Dates",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap a date below to view your scheduled or AI-generated sessions:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    otherDatesWithTasks.forEach { (date, count) ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .clickable { onJumpToDate(date) }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "${DateUtils.formatDateForDisplay(date)} ($count)",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        CalmWeekEmptyState(
                            title = "No Tasks for ${DateUtils.formatDateForDisplay(selectedDate)}",
                            description = "Add a task manually, ask CalmWeek AI to draft a plan, or jump to another scheduled date.",
                            actionLabel = "Add Study Task",
                            onActionClick = {
                                selectedTaskToEdit = null
                                showTaskSheet = true
                            }
                        )
                    }
                } else {
                    items(tasks, key = { it.id }) { task ->
                        StudyTaskItem(
                            task = task,
                            onEditClick = {
                                selectedTaskToEdit = task
                                showTaskSheet = true
                            },
                            onToggleCompletion = { onToggleTaskCompletion(task) },
                            onStartSession = { onStartSessionForTask(task.id, task.title) },
                            onDeleteClick = { onDeleteTask(task.id) }
                        )
                    }
                }
            }
        }
    }

    if (showSubjectDialog) {
        SubjectDialog(
            onDismissRequest = { showSubjectDialog = false },
            onSaveSubject = { name, desc, color ->
                onSaveSubject(name, desc, color)
                showSubjectDialog = false
            }
        )
    }

    if (showTaskSheet) {
        TaskCreateSheet(
            subjects = subjects,
            existingTask = selectedTaskToEdit,
            onDismissRequest = { showTaskSheet = false },
            onSaveTask = { taskId, subjectId, title, desc, date, time, duration, priority ->
                onSaveTask(taskId, subjectId, title, desc, date, time, duration, priority)
                showTaskSheet = false
            }
        )
    }
}

@Composable
private fun FilterChipItem(
    name: String,
    colorKey: String = "",
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = parseHexColor(colorKey, fallback = MaterialTheme.colorScheme.primary)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) color else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyTaskItem(
    task: StudyTask,
    onEditClick: () -> Unit,
    onToggleCompletion: () -> Unit,
    onStartSession: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fallbackColor = MaterialTheme.colorScheme.primary
    val isCompleted = task.status == TaskStatus.COMPLETED
    val isAiGenerated = task.source.equals("AI_GENERATED", ignoreCase = true) || task.studyPlanId != null
    val subjectColor = parseHexColor(task.subjectColorKey ?: "", fallback = fallbackColor)

    CalmWeekCard(
        onClick = onEditClick,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { onToggleCompletion() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (task.subjectName != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(subjectColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = task.subjectName,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = subjectColor
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(task.priority.color.copy(alpha = 0.2f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.priority.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = task.priority.color
                        )
                    }

                    if (isAiGenerated) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "AI Plan",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                if (!task.description.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Est. ${task.estimatedDurationMinutes} mins ${if (!task.startTime.isNullOrEmpty()) "• Start: ${task.startTime}" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            if (!isCompleted) {
                IconButton(
                    onClick = onStartSession,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Start Study Session",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            var menuExpanded by remember { mutableStateOf(false) }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Task options",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit task") },
                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEditClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete task", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDeleteClick()
                        }
                    )
                }
            }
        }
    }
}
