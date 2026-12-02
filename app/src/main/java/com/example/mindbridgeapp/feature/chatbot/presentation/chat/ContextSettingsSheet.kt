package com.example.mindbridgeapp.feature.chatbot.presentation.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.mindbridgeapp.core.ui.bottomsheet.CalmWeekBottomSheet
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContextSettingsSheet(
    preferences: ChatContextPreferences,
    onToggleMood: (Boolean) -> Unit,
    onToggleAssessment: (Boolean) -> Unit,
    onToggleStudy: (Boolean) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    CalmWeekBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Personalized Context Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Control what information CalmWeek AI can reference to give you tailored wellness guidance. Sharing is completely optional and private.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            CalmWeekCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ContextToggleRow(
                        title = "Include Daily Mood Status",
                        subtitle = "Allows AI to reference today's check-in mood and intensity rating.",
                        checked = preferences.includeMoodSummary,
                        onCheckedChange = onToggleMood
                    )

                    ContextToggleRow(
                        title = "Include Stress Assessment Level",
                        subtitle = "Allows AI to reference your latest self-reported stress score category.",
                        checked = preferences.includeAssessmentSummary,
                        onCheckedChange = onToggleAssessment
                    )

                    ContextToggleRow(
                        title = "Include Study Schedule Progress",
                        subtitle = "Allows AI to reference your completed tasks count for today.",
                        checked = preferences.includeStudySummary,
                        onCheckedChange = onToggleStudy
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ContextToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
