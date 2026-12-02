package com.example.mindbridgeapp.feature.assessment.presentation.questionnaire

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mindbridgeapp.core.designsystem.components.CalmWeekTopAppBar
import com.example.mindbridgeapp.core.ui.buttons.CalmWeekPrimaryButton
import com.example.mindbridgeapp.core.ui.cards.CalmWeekCard
import com.example.mindbridgeapp.core.ui.feedback.CalmWeekErrorState
import com.example.mindbridgeapp.feature.assessment.domain.model.Question
import com.example.mindbridgeapp.feature.assessment.presentation.AssessmentViewModel

@Composable
fun AssessmentReviewRoute(
    onSubmitSuccess: (String) -> Unit,
    onEditQuestionClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AssessmentViewModel = hiltViewModel()
) {
    val state by viewModel.questionnaireState.collectAsStateWithLifecycle()

    AssessmentReviewScreen(
        questions = state.questions,
        answers = state.selectedAnswers,
        isSubmitting = state.isSubmitting,
        errorMessage = state.errorMessage,
        onEditQuestionClick = onEditQuestionClick,
        onSubmitClick = {
            viewModel.submitAssessment(onSubmitSuccess)
        },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentReviewScreen(
    questions: List<Question>,
    answers: Map<String, Int>,
    isSubmitting: Boolean,
    errorMessage: String?,
    onEditQuestionClick: (Int) -> Unit,
    onSubmitClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allAnswered = answers.size == questions.size && questions.isNotEmpty()

    Scaffold(
        topBar = {
            CalmWeekTopAppBar(
                title = "Review Responses",
                onNavigateBack = onBackClick
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (errorMessage != null) {
                        CalmWeekErrorState(
                            title = "Submission Error",
                            message = errorMessage,
                            retryLabel = null
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    CalmWeekPrimaryButton(
                        text = "Submit Assessment",
                        onClick = onSubmitClick,
                        enabled = allAnswered && !isSubmitting,
                        isLoading = isSubmitting
                    )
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Review your selections below. You can tap any question to change your response before submitting.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                itemsIndexed(questions, key = { _, question -> question.id }) { index, question ->
                    val selectedScore = answers[question.id]
                    val optionLabel = question.options.find { it.score == selectedScore }?.label ?: "Not Answered"

                    CalmWeekCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEditQuestionClick(index) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Q${question.number}. ${question.category.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = question.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Your response: $optionLabel (${selectedScore ?: "-"}/5)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedScore != null) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(onClick = { onEditQuestionClick(index) }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit answer",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
