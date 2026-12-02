package com.example.mindbridgeapp.feature.planner.presentation.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.Subject
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority

import com.example.mindbridgeapp.core.ui.bottomsheet.CalmWeekBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCreateSheet(
    subjects: List<Subject>,
    existingTask: StudyTask? = null,
    onDismissRequest: () -> Unit,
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
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(existingTask?.title.orEmpty()) }
    var description by remember { mutableStateOf(existingTask?.description.orEmpty()) }
    var selectedSubjectId by remember { mutableStateOf(existingTask?.subjectId) }
    var scheduledDate by remember { mutableStateOf(existingTask?.scheduledDate ?: DateUtils.getTodayLocalDate()) }
    var startTime by remember { mutableStateOf(existingTask?.startTime.orEmpty()) }
    var estimatedDurationMinutes by remember { mutableFloatStateOf(existingTask?.estimatedDurationMinutes?.toFloat() ?: 30f) }
    var selectedPriority by remember { mutableStateOf(existingTask?.priority ?: TaskPriority.MEDIUM) }
    var titleError by remember { mutableStateOf<String?>(null) }

    CalmWeekBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (existingTask == null) "Schedule New Study Task" else "Edit Study Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            CalmWeekTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = null
                },
                label = "Task Title *",
                placeholder = "e.g., Review Chapter 4 Calculus",
                errorMessage = titleError
            )

            CalmWeekTextField(
                value = description,
                onValueChange = { description = it },
                label = "Notes / Objectives (Optional)",
                placeholder = "e.g., Practice problem set 1 to 10",
                singleLine = false
            )

            // Subject Selector
            Text(
                text = "Subject",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubjectChip(
                    name = "None",
                    colorKey = "#8B7CF6",
                    isSelected = selectedSubjectId == null,
                    onClick = { selectedSubjectId = null }
                )

                subjects.forEach { subject ->
                    SubjectChip(
                        name = subject.name,
                        colorKey = subject.colorKey,
                        isSelected = selectedSubjectId == subject.id,
                        onClick = { selectedSubjectId = subject.id }
                    )
                }
            }

            // Date and Time Fields
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CalmWeekTextField(
                    value = scheduledDate,
                    onValueChange = { scheduledDate = it },
                    label = "Scheduled Date",
                    placeholder = "YYYY-MM-DD",
                    modifier = Modifier.weight(1f)
                )

                CalmWeekTextField(
                    value = startTime,
                    onValueChange = { startTime = it },
                    label = "Start Time (Optional)",
                    placeholder = "e.g., 14:30",
                    modifier = Modifier.weight(1f)
                )
            }

            // Duration Slider
            Column {
                Text(
                    text = "Estimated Duration: ${estimatedDurationMinutes.toInt()} minutes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Slider(
                    value = estimatedDurationMinutes,
                    onValueChange = { estimatedDurationMinutes = it },
                    valueRange = 10f..120f,
                    steps = 10
                )
            }

            // Priority Selector
            Text(
                text = "Priority Level",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TaskPriority.entries.forEach { priority ->
                    val isSelected = selectedPriority == priority
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) priority.color.copy(alpha = 0.25f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = 2.dp,
                                color = if (isSelected) priority.color else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedPriority = priority }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = priority.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) priority.color else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            CalmWeekPrimaryButton(
                text = "Save Task",
                onClick = {
                    if (title.isBlank()) {
                        titleError = "Task title is required."
                    } else {
                        onSaveTask(
                            existingTask?.id,
                            selectedSubjectId,
                            title.trim(),
                            description.trim().ifEmpty { null },
                            scheduledDate.trim().ifEmpty { DateUtils.getTodayLocalDate() },
                            startTime.trim().ifEmpty { null },
                            estimatedDurationMinutes.toInt(),
                            selectedPriority
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SubjectChip(
    name: String,
    colorKey: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = com.example.mindbridgeapp.feature.planner.presentation.subjects.parseHexColor(colorKey)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) color.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant)
            .border(
                width = 1.dp,
                color = if (isSelected) color else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
