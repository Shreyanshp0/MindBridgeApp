package com.example.mindbridgeapp.feature.insights

import androidx.lifecycle.ViewModel
import com.example.mindbridgeapp.feature.mood.domain.model.MoodEntryDomain
import com.example.mindbridgeapp.feature.assessment.domain.model.AssessmentResultDomain
import com.example.mindbridgeapp.feature.planner.domain.model.StudyTask
import com.example.mindbridgeapp.feature.planner.domain.model.StudySession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class InsightsUiState(
    val isLoading: Boolean = false,
    val latestMood: MoodEntryDomain? = null,
    val latestAssessment: AssessmentResultDomain? = null,
    val assessmentCount: Int = 0,
    val todayTasks: List<StudyTask> = emptyList(),
    val completedSessions: List<StudySession> = emptyList()
)

@HiltViewModel
class InsightsViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()
}
