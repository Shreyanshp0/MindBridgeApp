package com.example.mindbridgeapp.feature.mood.presentation.checkin

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindbridgeapp.core.ui.bottomsheet.CalmWeekBottomSheet
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekMultilineTextField
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MoodCheckInSheet(
    existingEntry: MoodEntryDomain?,
    onDismissRequest: () -> Unit,
    onSaveCheckIn: (MoodType, Int, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMood by remember { mutableStateOf(existingEntry?.mood ?: MoodType.HAPPY) }
    var intensityValue by remember { mutableFloatStateOf((existingEntry?.intensity ?: 3).toFloat()) }
    var examWorry by remember { mutableStateOf("A little") }
    var prepConfidence by remember { mutableStateOf("Moderate") }
    var focusDifficulty by remember { mutableStateOf("No") }
    var noteText by remember { mutableStateOf(existingEntry?.note ?: "") }

    val stressLabel = when (intensityValue.toInt()) {
        1 -> "Very Calm"
        2 -> "Mild Stress"
        3 -> "Moderate"
        4 -> "High Stress"
        5 -> "Very Stressed"
        else -> "Moderate"
    }

    CalmWeekBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            Text(
                text = if (existingEntry == null) "Daily Exam Stress Check-in" else "Edit Today's Check-in",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Mood
            Text(
                text = "1. How are you feeling today?",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MoodType.entries.forEach { mood ->
                    val isSelected = mood == selectedMood
                    val bgColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        label = "MoodCheckInBgAnimation"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        label = "MoodCheckInBorderAnimation"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .semantics {
                                contentDescription = "Select mood ${mood.label}"
                            }
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedMood = mood }
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(bgColor)
                                .border(2.dp, borderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = mood.emoji, fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mood.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Exam Stress Level
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "2. Exam stress level",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "$stressLabel (${intensityValue.toInt()}/5)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Slider(
                value = intensityValue,
                onValueChange = { intensityValue = it },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Exam Worry
            Text(
                text = "3. Worried about an upcoming exam?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf("No", "A little", "Yes"),
                selected = examWorry,
                onSelect = { examWorry = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Preparation Confidence
            Text(
                text = "4. Preparation confidence",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf("Low", "Moderate", "High"),
                selected = prepConfidence,
                onSelect = { prepConfidence = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Concentration Difficulty
            Text(
                text = "5. Difficulty concentrating?",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf("No", "Yes"),
                selected = focusDifficulty,
                onSelect = { focusDifficulty = it }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Optional Note
            Text(
                text = "Short reflection (Optional)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            CalmWeekMultilineTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = "Notes or reflections",
                placeholder = "e.g., Feeling nervous about DBMS chapters, need a clear plan...",
                minHeight = 76.dp
            )

            Spacer(modifier = Modifier.height(20.dp))

            CalmWeekPrimaryButton(
                text = if (existingEntry == null) "Complete Check-in" else "Update Check-in",
                onClick = {
                    val examSummary = "Exam worry: $examWorry • Confidence: $prepConfidence • Focus trouble: $focusDifficulty"
                    val finalNote = if (noteText.isNotBlank()) {
                        "${noteText.trim()} ($examSummary)"
                    } else {
                        examSummary
                    }
                    onSaveCheckIn(selectedMood, intensityValue.toInt(), finalNote)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceChipRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelect(option) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
