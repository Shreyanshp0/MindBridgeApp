package com.example.mindbridgeapp.feature.relaxation

import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekOutlinedButton
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekProgressIndicator
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekSuccessMessage
import com.example.mindbridgeapp.core.ui.inputs.CalmWeekMultilineTextField
import kotlinx.coroutines.delay
import java.util.Locale

enum class BreathingPhase(val label: String) {
    INHALE("Inhale"),
    HOLD("Hold"),
    EXHALE("Exhale")
}

data class BreathingSnapshot(
    val phase: BreathingPhase,
    val phaseCountdownSeconds: Int,
    val circleScale: Float,
    val remainingSessionSeconds: Int
)

object BreathingCycleCalculator {
    private const val MIN_SCALE = 0.56f
    private const val MAX_SCALE = 1.0f

    fun calculate(
        elapsedMillis: Long,
        totalSessionSeconds: Int,
        inhaleSeconds: Int = 4,
        holdSeconds: Int = 4,
        exhaleSeconds: Int = 4
    ): BreathingSnapshot {
        val clampedElapsed = elapsedMillis.coerceAtLeast(0L)
        val totalMillis = totalSessionSeconds * 1000L
        val remainingMillis = (totalMillis - clampedElapsed).coerceAtLeast(0L)
        val remainingSessionSeconds = ((remainingMillis + 999L) / 1000L).toInt()

        val cycleSeconds = (inhaleSeconds + holdSeconds + exhaleSeconds).coerceAtLeast(1)
        val cycleMillis = cycleSeconds * 1000L
        val posInCycle = clampedElapsed % cycleMillis

        val inhaleEnd = inhaleSeconds * 1000L
        val holdEnd = inhaleEnd + (holdSeconds * 1000L)

        return when {
            posInCycle < inhaleEnd -> {
                val progress = (posInCycle.toFloat() / inhaleEnd.toFloat()).coerceIn(0f, 1f)
                val remainingPhaseMs = inhaleEnd - posInCycle
                BreathingSnapshot(
                    phase = BreathingPhase.INHALE,
                    phaseCountdownSeconds = ((remainingPhaseMs + 999L) / 1000L).toInt().coerceAtLeast(1),
                    circleScale = MIN_SCALE + (MAX_SCALE - MIN_SCALE) * progress,
                    remainingSessionSeconds = remainingSessionSeconds
                )
            }
            posInCycle < holdEnd -> {
                val remainingPhaseMs = holdEnd - posInCycle
                BreathingSnapshot(
                    phase = BreathingPhase.HOLD,
                    phaseCountdownSeconds = ((remainingPhaseMs + 999L) / 1000L).toInt().coerceAtLeast(1),
                    circleScale = MAX_SCALE,
                    remainingSessionSeconds = remainingSessionSeconds
                )
            }
            else -> {
                val exhaleMs = (exhaleSeconds * 1000L).coerceAtLeast(1L)
                val exhaleElapsed = posInCycle - holdEnd
                val progress = (exhaleElapsed.toFloat() / exhaleMs.toFloat()).coerceIn(0f, 1f)
                val remainingPhaseMs = (cycleMillis - posInCycle).coerceAtLeast(1L)
                BreathingSnapshot(
                    phase = BreathingPhase.EXHALE,
                    phaseCountdownSeconds = ((remainingPhaseMs + 999L) / 1000L).toInt().coerceAtLeast(1),
                    circleScale = MAX_SCALE - (MAX_SCALE - MIN_SCALE) * progress,
                    remainingSessionSeconds = remainingSessionSeconds
                )
            }
        }
    }
}

private enum class CalmActivity(val label: String) {
    BREATHING("Breathing"),
    GROUNDING("5-4-3-2-1"),
    MUSCLE("Muscle Relax"),
    REFRAMING("Reframing")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalmCornerScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedActivity by rememberSaveable { mutableStateOf(CalmActivity.BREATHING) }

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = "Calm Corner",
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
                // Balanced 2x2 exercise grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            listOf(CalmActivity.BREATHING, CalmActivity.GROUNDING),
                            listOf(CalmActivity.MUSCLE, CalmActivity.REFRAMING)
                        ).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { activity ->
                                    val selected = selectedActivity == activity
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedActivity = activity }
                                            .padding(vertical = 12.dp, horizontal = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = activity.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    when (selectedActivity) {
                        CalmActivity.BREATHING -> GuidedBreathingSection()
                        CalmActivity.GROUNDING -> GroundingSection()
                        CalmActivity.MUSCLE -> MuscleRelaxationSection()
                        CalmActivity.REFRAMING -> ThoughtReframingSection()
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "These exercises support study-break calm and reflection. They are not intended to diagnose, treat, or cure any medical or mental health condition.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuidedBreathingSection() {
    var totalSeconds by rememberSaveable { mutableIntStateOf(120) }
    var holdSeconds by rememberSaveable { mutableIntStateOf(4) }
    var hasStarted by rememberSaveable { mutableStateOf(false) }
    var isRunning by rememberSaveable { mutableStateOf(false) }
    var isFinished by rememberSaveable { mutableStateOf(false) }
    var elapsedMillis by rememberSaveable { mutableLongStateOf(0L) }

    LaunchedEffect(isRunning, totalSeconds, holdSeconds) {
        if (!isRunning) return@LaunchedEffect
        var lastTimeNanos = android.os.SystemClock.elapsedRealtimeNanos()
        while (isRunning) {
            withFrameNanos { _ ->
                val nowNanos = android.os.SystemClock.elapsedRealtimeNanos()
                val deltaMillis = ((nowNanos - lastTimeNanos) / 1_000_000L).coerceIn(0L, 250L)
                lastTimeNanos = nowNanos
                elapsedMillis += deltaMillis
                if (elapsedMillis >= totalSeconds * 1000L) {
                    elapsedMillis = totalSeconds * 1000L
                    isRunning = false
                    isFinished = true
                }
            }
        }
    }

    val snapshot = BreathingCycleCalculator.calculate(
        elapsedMillis = elapsedMillis,
        totalSessionSeconds = totalSeconds,
        inhaleSeconds = 4,
        holdSeconds = holdSeconds,
        exhaleSeconds = 4
    )

    val mins = snapshot.remainingSessionSeconds / 60
    val secs = snapshot.remainingSessionSeconds % 60
    val timeFormatted = String.format(Locale.US, "%02d:%02d", mins, secs)

    val displayScale = if (!hasStarted && !isFinished) 0.56f else snapshot.circleScale
    val phaseText = when {
        isFinished -> "Complete"
        !hasStarted -> "Ready"
        else -> snapshot.phase.label
    }
    val accessibleSummary = if (hasStarted && !isFinished) {
        "${snapshot.phase.label}, ${snapshot.phaseCountdownSeconds} seconds, $timeFormatted remaining"
    } else {
        "$phaseText, $timeFormatted"
    }

    CalmWeekCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Study Break Breathing",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "4s Inhale • ${holdSeconds}s Hold • 4s Exhale",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!hasStarted && !isFinished) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60 to "1 min", 120 to "2 min", 180 to "3 min").forEach { (sec, label) ->
                        FilterChip(
                            selected = totalSeconds == sec,
                            onClick = { totalSeconds = sec },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(4 to "4-4-4 Pace", 2 to "4-2-4 Gentle").forEach { (hold, label) ->
                        FilterChip(
                            selected = holdSeconds == hold,
                            onClick = { holdSeconds = hold },
                            label = { Text(label) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .size(200.dp)
                    .semantics { contentDescription = accessibleSummary },
                contentAlignment = Alignment.Center
            ) {
                // Outer subtle guide ring
                Box(
                    modifier = Modifier
                        .size(192.dp)
                        .clip(CircleShape)
                        .border(
                            width = 1.5.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                )

                // Synchronized animated breathing circle
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(displayScale)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = phaseText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (hasStarted && !isFinished) {
                        Text(
                            text = "${snapshot.phaseCountdownSeconds}s",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = timeFormatted,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when {
                isFinished -> {
                    CalmWeekSuccessMessage(
                        message = "Breathing exercise complete. Return to your study session whenever you're ready."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CalmWeekPrimaryButton(
                        text = "Practice Again",
                        onClick = {
                            elapsedMillis = 0L
                            isFinished = false
                            hasStarted = true
                            isRunning = true
                        }
                    )
                }
                !hasStarted -> {
                    CalmWeekPrimaryButton(
                        text = "Start",
                        onClick = {
                            elapsedMillis = 0L
                            isFinished = false
                            hasStarted = true
                            isRunning = true
                        },
                        icon = Icons.Default.PlayArrow
                    )
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CalmWeekPrimaryButton(
                            text = if (isRunning) "Pause" else "Resume",
                            onClick = { isRunning = !isRunning },
                            icon = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                        CalmWeekOutlinedButton(
                            text = "End Session",
                            onClick = {
                                isRunning = false
                                hasStarted = false
                                isFinished = false
                                elapsedMillis = 0L
                            },
                            icon = Icons.Default.Stop,
                            modifier = Modifier.weight(1f),
                            fullWidth = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroundingSection() {
    val steps = listOf(
        "5 Things You Can See" to "Look around your study space and name five objects you can see right now.",
        "4 Things You Can Feel" to "Notice four physical sensations—your feet on the floor, the chair, or your notebook.",
        "3 Things You Can Hear" to "Listen for three subtle sounds around you, near or far.",
        "2 Things You Can Smell" to "Notice two scents in the air, or recall a calm scent you enjoy.",
        "1 Thing You Can Taste" to "Notice one taste, or take a slow sip of water."
    )
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf(false) }

    CalmWeekCard {
        if (completed) {
            CalmWeekSuccessMessage(message = "5-4-3-2-1 grounding complete.")
            Spacer(modifier = Modifier.height(12.dp))
            CalmWeekOutlinedButton(
                text = "Practice Again",
                onClick = {
                    stepIndex = 0
                    completed = false
                }
            )
        } else {
            Text(
                text = "5-4-3-2-1 Grounding",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Step ${stepIndex + 1} of ${steps.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            CalmWeekProgressIndicator(
                progress = (stepIndex + 1).toFloat() / steps.size,
                showPercentage = false,
                height = 6.dp
            )
            Spacer(modifier = Modifier.height(18.dp))
            AnimatedContent(
                targetState = stepIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "GroundingStepTransition"
            ) { idx ->
                val (title, description) = steps[idx]
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (stepIndex > 0) {
                    CalmWeekOutlinedButton(
                        text = "Back",
                        onClick = { stepIndex-- },
                        modifier = Modifier.weight(1f),
                        fullWidth = false
                    )
                }
                CalmWeekPrimaryButton(
                    text = if (stepIndex == steps.lastIndex) "Finish" else "Next",
                    onClick = {
                        if (stepIndex == steps.lastIndex) completed = true else stepIndex++
                    },
                    modifier = Modifier.weight(1f),
                    fullWidth = false
                )
            }
        }
    }
}

@Composable
private fun MuscleRelaxationSection() {
    val steps = listOf(
        "Hands & Forearms" to "Clench both fists gently for 5 seconds, then release and notice the warmth for 10 seconds.",
        "Shoulders & Neck" to "Lift your shoulders toward your ears for 5 seconds, then let them drop completely.",
        "Face & Jaw" to "Unclench your jaw, soften your forehead, and take one slow breath.",
        "Legs & Feet" to "Press your feet firmly into the floor for 5 seconds, then relax them."
    )
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var completed by rememberSaveable { mutableStateOf(false) }

    CalmWeekCard {
        if (completed) {
            CalmWeekSuccessMessage(message = "Progressive muscle relaxation complete.")
            Spacer(modifier = Modifier.height(12.dp))
            CalmWeekOutlinedButton(
                text = "Restart",
                onClick = {
                    stepIndex = 0
                    completed = false
                }
            )
        } else {
            val (area, instruction) = steps[stepIndex]
            Text(
                text = "Progressive Muscle Relaxation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Step ${stepIndex + 1} of ${steps.size}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            CalmWeekProgressIndicator(
                progress = (stepIndex + 1).toFloat() / steps.size,
                showPercentage = false,
                height = 6.dp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = area,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = instruction,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (stepIndex > 0) {
                    CalmWeekOutlinedButton(
                        text = "Back",
                        onClick = { stepIndex-- },
                        modifier = Modifier.weight(1f),
                        fullWidth = false
                    )
                }
                CalmWeekPrimaryButton(
                    text = if (stepIndex == steps.lastIndex) "Finish" else "Next",
                    onClick = {
                        if (stepIndex == steps.lastIndex) completed = true else stepIndex++
                    },
                    modifier = Modifier.weight(1f),
                    fullWidth = false
                )
            }
        }
    }
}

@Composable
private fun ThoughtReframingSection() {
    var stressfulThought by remember { mutableStateOf("") }
    var evidenceCheck by remember { mutableStateOf("") }
    var balancedThought by remember { mutableStateOf("") }
    var savedLocally by remember { mutableStateOf(false) }

    CalmWeekCard {
        Text(
            text = "Exam Thought Reframing",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Examine stressful exam thoughts gently and write a realistic next step.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                .padding(12.dp)
        ) {
            Text(
                text = "Example: \"I am definitely going to fail.\" → \"I am worried about my preparation, but I can focus on the topics I have time to revise.\"",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        CalmWeekMultilineTextField(
            value = stressfulThought,
            onValueChange = {
                stressfulThought = it
                savedLocally = false
            },
            label = "1. Stressful thought",
            placeholder = "Type the worry on your mind (e.g., I haven't covered enough chapters...)",
            minHeight = 76.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        CalmWeekMultilineTextField(
            value = evidenceCheck,
            onValueChange = {
                evidenceCheck = it
                savedLocally = false
            },
            label = "2. Evidence & perspective",
            placeholder = "Type what supports or challenges it (e.g., I already revised 3 core topics...)",
            minHeight = 76.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        CalmWeekMultilineTextField(
            value = balancedThought,
            onValueChange = {
                balancedThought = it
                savedLocally = false
            },
            label = "3. Balanced alternative",
            placeholder = "Write a calmer next step (e.g., I can focus on one 25-minute block now.)",
            minHeight = 76.dp
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (savedLocally) {
            CalmWeekSuccessMessage(message = "Reflection completed for this session.")
            Spacer(modifier = Modifier.height(10.dp))
        }

        CalmWeekPrimaryButton(
            text = "Complete Reflection",
            enabled = stressfulThought.isNotBlank() && balancedThought.isNotBlank(),
            onClick = { savedLocally = true }
        )
    }
}
