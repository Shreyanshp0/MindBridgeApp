package com.example.mindbridgeapp.feature.chatbot.presentation.chat

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.sync.SyncStatusViewModel
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopBarAction
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.core.ui.text.MarkdownText
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.MessageRole
import com.example.mindbridgeapp.feature.chatbot.presentation.ChatViewModel
import com.example.mindbridgeapp.feature.planner.data.parser.StudyPlanParseResult
import com.example.mindbridgeapp.feature.planner.data.parser.StudyPlanParser
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewCard
import com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class CompanionMode(val label: String, val prompts: List<String>) {
    EXAM_STRESS(
        "Exam Stress",
        listOf(
            "I'm feeling overwhelmed by my syllabus.",
            "I am scared of failing my upcoming exam.",
            "Help me calm down before my exam.",
            "I feel guilty whenever I take a break."
        )
    ),
    MOTIVATION(
        "Motivation",
        listOf(
            "I had a bad study day.",
            "I'm struggling to stay motivated."
        )
    ),
    FOCUS(
        "Focus",
        listOf(
            "I cannot concentrate while studying.",
            "I have too little time left for preparation."
        )
    ),
    PLANNER(
        "Study Plan",
        listOf(
            "Create a study plan for my upcoming exams.",
            "Help me organize my study routine."
        )
    )
}

@Composable
fun ChatRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    onOpenCalmCorner: () -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    chatViewModel: ChatViewModel = hiltViewModel(),
    studyPlanViewModel: StudyPlanPreviewViewModel = hiltViewModel(),
    syncStatusViewModel: SyncStatusViewModel = hiltViewModel()
) {
    val uiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    val conversations by chatViewModel.conversations.collectAsStateWithLifecycle()
    val messages by chatViewModel.currentMessages.collectAsStateWithLifecycle()
    val studyPlanState by studyPlanViewModel.uiState.collectAsStateWithLifecycle()
    val syncSummary by syncStatusViewModel.syncSummary.collectAsStateWithLifecycle()

    ChatScreen(
        uiState = uiState,
        conversations = conversations,
        messages = messages,
        studyPlanState = studyPlanState,
        onSendMessage = { chatViewModel.sendMessage(it) },
        onStartNewChat = { chatViewModel.startNewConversation() },
        onSelectConversation = { chatViewModel.selectConversation(it) },
        onDeleteConversation = { chatViewModel.deleteConversation(it) },
        onToggleMoodContext = { chatViewModel.toggleMoodContext(it) },
        onToggleAssessmentContext = { chatViewModel.toggleAssessmentContext(it) },
        onToggleStudyContext = { chatViewModel.toggleStudyContext(it) },
        onSyncPreviewPlan = { studyPlanViewModel.setPreviewPlan(it) },
        onAcceptPlan = { studyPlanViewModel.acceptPlan() },
        onRejectPlan = { studyPlanViewModel.rejectPlan() },
        onEditSession = { studyPlanViewModel.updateSession(it) },
        onRemoveSession = { studyPlanViewModel.removeSession(it) },
        onClearError = { chatViewModel.clearError() },
        onRetryLastMessage = { chatViewModel.retryLastMessage() },
        onOpenCalmCorner = onOpenCalmCorner,
        onOpenPlanner = onOpenPlanner,
        onBackClick = onBackClick,
        showBackButton = showBackButton,
        isOnline = syncSummary.isOnline,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    uiState: com.example.mindbridgeapp.feature.chatbot.presentation.ChatUiState,
    conversations: List<Conversation>,
    messages: List<ChatMessage>,
    studyPlanState: com.example.mindbridgeapp.feature.planner.presentation.studyplan.StudyPlanPreviewUiState,
    onSendMessage: (String) -> Unit,
    onStartNewChat: () -> Unit,
    onSelectConversation: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    onToggleMoodContext: (Boolean) -> Unit,
    onToggleAssessmentContext: (Boolean) -> Unit,
    onToggleStudyContext: (Boolean) -> Unit,
    onAcceptPlan: () -> Unit,
    onRejectPlan: () -> Unit,
    onRemoveSession: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSyncPreviewPlan: (GeneratedStudyPlan) -> Unit = {},
    onEditSession: (ProposedStudySession) -> Unit = {},
    onClearError: () -> Unit = {},
    onRetryLastMessage: () -> Unit = {},
    onOpenCalmCorner: () -> Unit = {},
    onOpenPlanner: () -> Unit = {},
    showBackButton: Boolean = true,
    isOnline: Boolean = true
) {
    var inputText by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf(CompanionMode.EXAM_STRESS) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = "MindBridge AI",
                subtitle = if (isOnline) "Active" else "Offline",
                navigationIcon = if (showBackButton) {
                    {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else null,
                actions = {
                    IconButton(onClick = { showHistorySheet = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.List,
                            contentDescription = "Chat History",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { showSettingsSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Context Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        bottomBar = {
            // Instagram-Style Integrated Pill Composer
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.ime.exclude(WindowInsets.navigationBars))
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(26.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (inputText.isEmpty()) {
                                    Text(
                                        text = "Message MindBridge AI...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                                BasicTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    maxLines = 4,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (inputText.isNotBlank() && !uiState.isSending) {
                                                onSendMessage(inputText.trim())
                                                inputText = ""
                                            }
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    if (inputText.isNotBlank() && !uiState.isSending) {
                                        onSendMessage(inputText.trim())
                                        inputText = ""
                                    }
                                },
                                enabled = inputText.isNotBlank() && !uiState.isSending,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (inputText.isNotBlank() && !uiState.isSending) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                    )
                            ) {
                                if (uiState.isSending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send",
                                        tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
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
            Column(modifier = Modifier.fillMaxSize()) {
                AnimatedVisibility(visible = !isOnline) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Offline mode: local study plans active; AI responses paused.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val activeContexts = buildList {
                    if (uiState.contextPreferences.includeMoodSummary) add("Mood")
                    if (uiState.contextPreferences.includeAssessmentSummary) add("Stress Assessment")
                    if (uiState.contextPreferences.includeStudySummary) add("Study Progress")
                }

                AnimatedVisibility(visible = activeContexts.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Context:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                        activeContexts.forEach { label ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.errorMessage != null) {
                    uiState.errorMessage?.let { error ->
                        CalmWeekErrorState(
                            title = "Message Error",
                            message = error,
                            retryLabel = if (uiState.lastFailedMessage != null) "Retry" else "Dismiss",
                            onRetry = if (uiState.lastFailedMessage != null) onRetryLastMessage else onClearError,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                if (messages.isEmpty() && !uiState.isSending) {
                    // Welcome / Mode Selection State
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Exam Stress Companion",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Choose a support mode or ask for a study plan to ease exam pressure.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(CompanionMode.entries, key = { it.name }) { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = { selectedMode = mode },
                                    label = {
                                        Text(
                                            text = mode.label,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedMode.prompts.forEachIndexed { index, prompt ->
                                PromptChip(
                                    text = prompt,
                                    isHighlighted = selectedMode == CompanionMode.PLANNER && index == 0,
                                    onClick = { onSendMessage(prompt) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PromptChip(
                                text = "Open Calm Corner",
                                isHighlighted = true,
                                onClick = onOpenCalmCorner
                            )
                            PromptChip(
                                text = "Go to Study Planner",
                                isHighlighted = false,
                                onClick = onOpenPlanner
                            )
                        }
                    }
                } else {
                    // Chat Messages Feed
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(messages, key = { it.id }) { message ->
                            if (message.role == MessageRole.ASSISTANT) {
                                when (val parsed = remember(message.id, message.content) { StudyPlanParser.parse(message.content) }) {
                                    is StudyPlanParseResult.StructuredPlan -> {
                                        val parsedPlan = parsed.plan
                                        val isLatestMessage = message.id == messages.lastOrNull()?.id
                                        if (isLatestMessage) {
                                            LaunchedEffect(parsedPlan.planId) {
                                                onSyncPreviewPlan(parsedPlan)
                                            }
                                        }

                                        val matchesSyncedPlan = studyPlanState.generatedPlan?.planId == parsedPlan.planId
                                        val displayPlan = if (isLatestMessage && matchesSyncedPlan) {
                                            studyPlanState.generatedPlan ?: parsedPlan
                                        } else {
                                            parsedPlan
                                        }
                                        val isAccepted = isLatestMessage && studyPlanState.isAccepted && matchesSyncedPlan
                                        val isRejected = isLatestMessage && studyPlanState.isRejected

                                        StudyPlanPreviewCard(
                                            plan = displayPlan,
                                            isLoading = studyPlanState.isLoading && isLatestMessage,
                                            errorMessage = if (isLatestMessage) studyPlanState.errorMessage else null,
                                            isAccepted = isAccepted,
                                            isRejected = isRejected,
                                            isInteractive = isLatestMessage,
                                            onAccept = onAcceptPlan,
                                            onReject = onRejectPlan,
                                            onEditSession = onEditSession,
                                            onRemoveSession = onRemoveSession,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    }
                                    is StudyPlanParseResult.MalformedPlan -> {
                                        CalmWeekErrorState(
                                            title = "Study Plan Format Error",
                                            message = parsed.error,
                                            retryLabel = if (uiState.lastFailedMessage != null) "Retry" else null,
                                            onRetry = if (uiState.lastFailedMessage != null) onRetryLastMessage else ({}),
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    }
                                    is StudyPlanParseResult.PlainText -> {
                                        ChatMessageBubble(message = message)
                                    }
                                }
                            } else {
                                ChatMessageBubble(message = message)
                            }
                        }

                        if (uiState.isSending) {
                            item {
                                TypingIndicatorBubble()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showHistorySheet) {
        ConversationHistorySheet(
            conversations = conversations,
            activeConversationId = uiState.activeConversationId,
            onSelectConversation = onSelectConversation,
            onStartNewConversation = onStartNewChat,
            onDeleteConversation = onDeleteConversation,
            onDismissRequest = { showHistorySheet = false }
        )
    }

    if (showSettingsSheet) {
        ContextSettingsSheet(
            preferences = uiState.contextPreferences,
            onToggleMood = onToggleMoodContext,
            onToggleAssessment = onToggleAssessmentContext,
            onToggleStudy = onToggleStudyContext,
            onDismissRequest = { showSettingsSheet = false }
        )
    }
}

@Composable
private fun PromptChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false
) {
    val bgColor = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
    val fgColor = if (isHighlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (isHighlighted) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = fgColor
        )
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == MessageRole.USER
    val bubbleColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val dateStr = SimpleDateFormat("HH:mm", Locale.US).format(Date(message.createdAt))

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (isUser) 18.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 18.dp
                    )
                )
                .background(bubbleColor)
                .padding(14.dp)
        ) {
            Column {
                if (isUser) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                } else {
                    MarkdownText(
                        markdown = message.content,
                        color = textColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
private fun TypingIndicatorBubble() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "MindBridge AI is thinking...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.dp
                )
            }
        }
    }
}
