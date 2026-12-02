package com.example.mindbridgeapp.feature.planner.presentation.session

import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopBarAction

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.mindbridgeapp.core.designsystem.theme.spacing
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.feature.planner.domain.model.SessionStatus
import com.example.mindbridgeapp.feature.planner.domain.model.SessionType
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import com.example.mindbridgeapp.feature.planner.domain.preferences.TimerPreferences
import com.example.mindbridgeapp.feature.planner.domain.timer.TimerState
import com.example.mindbridgeapp.feature.planner.reminder.StudyNotificationHelper

@SuppressLint("MissingPermission")
@Composable
fun StudySessionRoute(
    taskId: String?,
    taskTitle: String?,
    onFinishSession: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudyTimerViewModel = hiltViewModel()
) {
    val activeSession by viewModel.activeSession.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val exactAlarmFallback by viewModel.exactAlarmFallbackActive.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    var askedNotifPermission by remember { mutableStateOf(false) }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(timerState?.isFinished) {
        if (timerState?.isFinished == true && activeSession?.status == SessionStatus.RUNNING) {
            val session = activeSession ?: return@LaunchedEffect
            viewModel.finishSession(session.id, notifyIfNaturalCompletion = true) {
                Toast.makeText(context, "Session completed!", Toast.LENGTH_LONG).show()
            }
        }
    }

    StudySessionScreen(
        taskTitle = taskTitle ?: "Standalone Session",
        activeSession = activeSession,
        timerState = timerState,
        preferences = preferences,
        exactAlarmFallback = exactAlarmFallback,
        onStartSession = { duration, type ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !askedNotifPermission) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    askedNotifPermission = true
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            if (preferences.buttonHapticsEnabled) triggerHaptic(vibrator)
            viewModel.startSession(
                taskId = taskId,
                subjectId = null,
                title = taskTitle ?: "Study Session",
                durationMinutes = duration,
                sessionType = type
            )
        },
        onPauseSession = { sessionId ->
            if (preferences.buttonHapticsEnabled) triggerHaptic(vibrator)
            viewModel.pauseSession(sessionId)
        },
        onResumeSession = { sessionId ->
            if (preferences.buttonHapticsEnabled) triggerHaptic(vibrator)
            viewModel.resumeSession(sessionId)
        },
        onFinishSession = { sessionId ->
            if (preferences.buttonHapticsEnabled) triggerHaptic(vibrator)
            viewModel.finishSession(sessionId, notifyIfNaturalCompletion = false, onFinished = onFinishSession)
        },
        onCancelSession = { sessionId ->
            if (preferences.buttonHapticsEnabled) triggerHaptic(vibrator)
            viewModel.cancelSession(sessionId, onFinishSession)
        },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@SuppressLint("MissingPermission")
private fun triggerHaptic(vibrator: Vibrator) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    } catch (e: Exception) {
        // Ignore missing permissions
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudySessionScreen(
    taskTitle: String,
    activeSession: StudySession?,
    timerState: TimerState?,
    preferences: TimerPreferences,
    onStartSession: (durationMinutes: Int, type: SessionType) -> Unit,
    onPauseSession: (sessionId: String) -> Unit,
    onResumeSession: (sessionId: String) -> Unit,
    onFinishSession: (sessionId: String) -> Unit,
    onCancelSession: (sessionId: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    exactAlarmFallback: Boolean = false
) {
    var showSettings by remember { mutableStateOf(false) }

    val isBreak = activeSession?.sessionType == SessionType.SHORT_BREAK || activeSession?.sessionType == SessionType.LONG_BREAK
    val bgColor = if (isBreak) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.background

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = if (isBreak) "Take a Break" else "Study Session",
                onNavigateBack = onBackClick,
                actions = {
                    CalmWeekTopBarAction(
                        icon = Icons.Default.Settings,
                        contentDescription = "Timer Preferences",
                        onClick = { showSettings = true }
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
            color = bgColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = activeSession?.title ?: taskTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(8.dp))

                val sessionTypeText = when (activeSession?.sessionType) {
                    SessionType.SHORT_BREAK -> "Short Break"
                    SessionType.LONG_BREAK -> "Long Break"
                    SessionType.FOCUS, null -> "Focus Session"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isBreak) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.primaryContainer
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = sessionTypeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isBreak) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Smooth Circular Timer Dial
                val progress = timerState?.progress ?: 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    label = "TimerProgressAnimation"
                )

                val remainingSeconds = (timerState?.remainingMillis ?: (preferences.focusDurationMinutes * 60 * 1000L)) / 1000
                val minutes = remainingSeconds / 60
                val seconds = remainingSeconds % 60
                val formattedTime = String.format(java.util.Locale.US, "%02d:%02d", minutes, seconds)

                val ringColor = if (isBreak) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 12.dp.toPx()
                        // Draw track
                        drawArc(
                            color = ringColor.copy(alpha = 0.2f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round),
                            size = Size(size.width, size.height)
                        )
                        // Draw progress
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * (1f - animatedProgress),
                            useCenter = false,
                            style = Stroke(strokeWidth, cap = StrokeCap.Round),
                            size = Size(size.width, size.height)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedContent(
                            targetState = formattedTime,
                            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                            label = "TimeAnimation"
                        ) { timeText ->
                            Text(
                                text = timeText,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                fontSize = 72.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        val statusText = when (activeSession?.status) {
                            SessionStatus.RUNNING -> if (isBreak) "Resting..." else "Focusing..."
                            SessionStatus.PAUSED -> "Paused"
                            SessionStatus.COMPLETED -> "Completed"
                            else -> "Ready"
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (activeSession?.status == SessionStatus.PAUSED) MaterialTheme.colorScheme.errorContainer else ringColor.copy(alpha = 0.2f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (activeSession?.status == SessionStatus.PAUSED) MaterialTheme.colorScheme.onErrorContainer else ringColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraLarge))

                // Controls
                if (activeSession == null || activeSession.status == SessionStatus.COMPLETED) {
                    if (activeSession?.status == SessionStatus.COMPLETED) {
                        CalmWeekCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Session Completed!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                CalmWeekPrimaryButton(
                                    text = "Mark Done & Go Back",
                                    onClick = { onFinishSession(activeSession.id) }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Start Next Session",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CalmWeekOutlinedButton(
                            text = "${preferences.focusDurationMinutes}m Focus",
                            onClick = { onStartSession(preferences.focusDurationMinutes, SessionType.FOCUS) },
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekOutlinedButton(
                            text = "${preferences.shortBreakDurationMinutes}m Break",
                            onClick = { onStartSession(preferences.shortBreakDurationMinutes, SessionType.SHORT_BREAK) },
                            icon = Icons.Default.Coffee,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (activeSession.status == SessionStatus.RUNNING) {
                            CalmWeekOutlinedButton(
                                text = "Pause",
                                onClick = { onPauseSession(activeSession.id) },
                                icon = Icons.Default.Pause,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                        } else if (activeSession.status == SessionStatus.PAUSED) {
                            CalmWeekOutlinedButton(
                                text = "Resume",
                                onClick = { onResumeSession(activeSession.id) },
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.weight(1f),
                                fullWidth = false
                            )
                        }

                        CalmWeekPrimaryButton(
                            text = "Finish Early",
                            onClick = { onFinishSession(activeSession.id) },
                            icon = Icons.Default.Check,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    CalmWeekOutlinedButton(
                        text = "Cancel Timer",
                        onClick = { onCancelSession(activeSession.id) },
                        icon = Icons.Default.Close
                    )
                }
            }
        }
    }

    // Timer Settings Modal placeholder for Phase 8 completeness
    if (showSettings) {
        TimerSettingsDialog(
            preferences = preferences,
            onDismiss = { showSettings = false },
            onSave = { /* save preferences logic here */ showSettings = false }
        )
    }
}

@Composable
fun TimerSettingsDialog(
    preferences: TimerPreferences,
    onDismiss: () -> Unit,
    onSave: (TimerPreferences) -> Unit
) {
    // Basic placeholder for dialog
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Timer Preferences") },
        text = { Text("Focus duration: ${preferences.focusDurationMinutes}m\nShort break: ${preferences.shortBreakDurationMinutes}m\n(More settings saved via DataStore)") },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { onSave(preferences) }) {
                Text("Close")
            }
        }
    )
}
