package com.example.mindbridgeapp.feature.profile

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.sync.SyncState
import com.example.mindbridgeapp.core.sync.SyncStatusViewModel
import com.example.mindbridgeapp.core.sync.SyncSummary
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.SyncStatusBadge
import com.example.mindbridgeapp.feature.auth.presentation.AuthViewModel
import com.example.mindbridgeapp.feature.planner.domain.preferences.TimerPreferences
import com.example.mindbridgeapp.feature.planner.presentation.session.StudyTimerViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileRoute(
    onBackClick: () -> Unit,
    onNavigateToAssessment: () -> Unit,
    onNavigateToLearningProfile: () -> Unit,
    onNavigateToAICompanion: () -> Unit,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = hiltViewModel(),
    timerViewModel: StudyTimerViewModel = hiltViewModel(),
    syncStatusViewModel: SyncStatusViewModel = hiltViewModel()
) {
    val session by authViewModel.sessionState.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val timerPrefs by timerViewModel.preferences.collectAsStateWithLifecycle()
    val syncSummary by syncStatusViewModel.syncSummary.collectAsStateWithLifecycle()

    ProfileScreen(
        userName = session.userName ?: "Student",
        userEmail = session.email ?: "Local Student Account",
        isLoggedIn = session.isLoggedIn,
        timerPreferences = timerPrefs,
        syncSummary = syncSummary,
        onSyncNow = { syncStatusViewModel.syncNow() },
        onUpdateTimerPreferences = { timerViewModel.updatePreferences(it) },
        onNavigateToAssessment = onNavigateToAssessment,
        onNavigateToLearningProfile = onNavigateToLearningProfile,
        onNavigateToAICompanion = onNavigateToAICompanion,
        onLogoutClick = { authViewModel.logout(onLogoutSuccess) },
        onBackClick = onBackClick,
        hasSavedCredentials = authUiState.hasSavedCredentials,
        onForgetSavedCredentials = { authViewModel.forgetSavedCredentials() },
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userName: String,
    userEmail: String,
    isLoggedIn: Boolean,
    timerPreferences: TimerPreferences,
    onUpdateTimerPreferences: (TimerPreferences) -> Unit,
    onNavigateToAssessment: () -> Unit,
    onNavigateToLearningProfile: () -> Unit,
    onNavigateToAICompanion: () -> Unit,
    onLogoutClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    syncSummary: SyncSummary = SyncSummary(),
    onSyncNow: () -> Unit = {},
    hasSavedCredentials: Boolean = false,
    onForgetSavedCredentials: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = "Profile & Settings",
                onNavigateBack = onBackClick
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Personal Information
                item {
                    SectionLabel("Personal Information")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalmWeekCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 2. Account & Sync Settings
                item {
                    SectionLabel("Account & Sync")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalmWeekCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Session Status",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isLoggedIn) "Authenticated session" else "Not signed in",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                SyncStatusBadge(summary = syncSummary)
                            }

                            val lastSyncedText = syncSummary.lastSyncedAtMillis?.let { ts ->
                                "Last synced: ${SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(ts))}"
                            } ?: "Not synced with server yet"

                            Text(
                                text = lastSyncedText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CalmWeekOutlinedButton(
                                    text = "Learning Profile",
                                    onClick = onNavigateToLearningProfile,
                                    icon = Icons.Default.Psychology,
                                    modifier = Modifier.weight(1f),
                                    fullWidth = false
                                )
                                CalmWeekOutlinedButton(
                                    text = if (syncSummary.state == SyncState.SYNCING) "Syncing..." else "Sync Now",
                                    enabled = syncSummary.isOnline && syncSummary.state != SyncState.SYNCING,
                                    onClick = onSyncNow,
                                    icon = Icons.Default.Refresh,
                                    modifier = Modifier.weight(1f),
                                    fullWidth = false
                                )
                            }
                        }
                    }
                }

                // 3. Notifications
                item {
                    SectionLabel("Notification Preferences")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalmWeekCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Completion Sound",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Play sound when study ends",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = timerPreferences.completionSoundEnabled,
                                    onCheckedChange = {
                                        onUpdateTimerPreferences(timerPreferences.copy(completionSoundEnabled = it))
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Completion Vibration",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Vibrate when a session completes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = timerPreferences.completionVibrationEnabled,
                                    onCheckedChange = {
                                        onUpdateTimerPreferences(timerPreferences.copy(completionVibrationEnabled = it))
                                    }
                                )
                            }
                        }
                    }
                }

                // 4. Timer Preferences
                item {
                    SectionLabel("Timer Preferences")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalmWeekCard {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Button Haptic Feedback",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Tactile feedback on timer controls",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = timerPreferences.buttonHapticsEnabled,
                                    onCheckedChange = {
                                        onUpdateTimerPreferences(timerPreferences.copy(buttonHapticsEnabled = it))
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Default Focus / Short Break",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${timerPreferences.focusDurationMinutes}m / ${timerPreferences.shortBreakDurationMinutes}m",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // 5. Support
                item {
                    SectionLabel("Support")
                    Spacer(modifier = Modifier.height(8.dp))
                    CalmWeekCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Need immediate crisis support? Reach out to your local emergency services or mental health helpline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CalmWeekOutlinedButton(
                                    text = "AI Chat",
                                    onClick = onNavigateToAICompanion,
                                    icon = Icons.Default.SupportAgent,
                                    modifier = Modifier.weight(1f),
                                    fullWidth = false
                                )
                                CalmWeekOutlinedButton(
                                    text = "Assessment",
                                    onClick = onNavigateToAssessment,
                                    icon = Icons.Default.Psychology,
                                    modifier = Modifier.weight(1f),
                                    fullWidth = false
                                )
                            }
                        }
                    }
                }

                // 6. Security & Credentials
                if (hasSavedCredentials) {
                    item {
                        SectionLabel("Saved Credentials")
                        Spacer(modifier = Modifier.height(8.dp))
                        CalmWeekCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Your login credentials are encrypted on this device for quicker offline sign-in.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                CalmWeekOutlinedButton(
                                    text = "Forget Saved Credentials",
                                    onClick = onForgetSavedCredentials,
                                    fullWidth = true
                                )
                            }
                        }
                    }
                }

                // 7. Logout
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    CalmWeekOutlinedButton(
                        text = "Log Out",
                        onClick = onLogoutClick,
                        icon = Icons.AutoMirrored.Filled.Logout,
                        fullWidth = true
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { heading() }
    )
}
