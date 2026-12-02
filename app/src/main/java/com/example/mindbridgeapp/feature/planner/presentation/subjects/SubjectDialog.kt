package com.example.mindbridgeapp.feature.planner.presentation.subjects

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekTextField

val subjectColorOptions = listOf(
    "#8B7CF6", // Primary Lavender
    "#79C9B5", // Mint
    "#4B9C7B", // Low Stress Green
    "#E9B949", // Moderate Stress Amber
    "#E98B4A", // Orange
    "#3B82F6", // Blue
    "#EC4899"  // Pink
)

@Composable
fun SubjectDialog(
    onDismissRequest: () -> Unit,
    onSaveSubject: (name: String, description: String?, colorKey: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(subjectColorOptions.first()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = "Add New Subject",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CalmWeekTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        error = null
                    },
                    label = "Subject Name",
                    placeholder = "e.g., Mathematics, Computer Science",
                    errorMessage = error
                )

                CalmWeekTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Description (Optional)",
                    placeholder = "e.g., Exam preparation & coursework",
                    singleLine = false
                )

                Text(
                    text = "Select Subject Color",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    subjectColorOptions.forEach { hexColor ->
                        val color = parseHexColor(hexColor, fallback = MaterialTheme.colorScheme.primary)
                        val isSelected = selectedColor == hexColor

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hexColor }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank()) {
                        error = "Subject name cannot be empty."
                    } else {
                        onSaveSubject(name.trim(), description.trim().ifEmpty { null }, selectedColor)
                    }
                }
            ) {
                Text(text = "Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = "Cancel")
            }
        },
        modifier = modifier
    )
}

fun parseHexColor(hex: String, fallback: Color = com.example.mindbridgeapp.core.designsystem.color.ColorTokens.PrimaryLight): Color {
    return try {
        val colorInt = android.graphics.Color.parseColor(hex)
        Color(colorInt)
    } catch (_: Exception) {
        fallback
    }
}
