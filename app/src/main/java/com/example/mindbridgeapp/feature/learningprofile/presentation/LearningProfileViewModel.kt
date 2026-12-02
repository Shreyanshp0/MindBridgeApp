package com.example.mindbridgeapp.feature.learningprofile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswerDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAnswersRequest
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningAssessmentDefinitionDto
import com.example.mindbridgeapp.feature.learningprofile.data.remote.LearningProfileDto
import com.example.mindbridgeapp.feature.learningprofile.domain.repository.LearningProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import javax.inject.Inject

enum class LearningProfileScreenMode { LOADING, HOME, QUESTION, REVIEW, PROFILE }

data class LearningProfileUiState(
    val mode: LearningProfileScreenMode = LearningProfileScreenMode.LOADING,
    val definition: LearningAssessmentDefinitionDto? = null,
    val profile: LearningProfileDto? = null,
    val answers: Map<String, LearningAnswerDto> = emptyMap(),
    val currentQuestionIndex: Int = 0,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
) {
    val currentQuestion get() = definition?.questions?.getOrNull(currentQuestionIndex)
    val questionProgress: Int
        get() = definition?.questions?.takeIf { it.isNotEmpty() }
            ?.let { ((currentQuestionIndex + 1) * 100) / it.size } ?: 0
    val currentCategoryProgress: Pair<Int, Int>
        get() {
            val questions = definition?.questions.orEmpty()
            val current = currentQuestion ?: return 0 to 0
            val categoryQuestions = questions.filter { it.category == current.category }
            val categoryIndex = categoryQuestions.indexOfFirst { it.id == current.id } + 1
            return categoryIndex to categoryQuestions.size
        }
}

@HiltViewModel
class LearningProfileViewModel @Inject constructor(
    private val repository: LearningProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LearningProfileUiState())
    val uiState = _uiState.asStateFlow()
    private var draftJob: Job? = null
    private var editingExistingProfile = false

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val definition = repository.getAssessmentDefinition()) {
                is Result.Success -> {
                    when (val profile = repository.getProfile()) {
                        is Result.Success -> {
                            val mode = if (profile.data.status == "COMPLETED" || profile.data.status == "NEEDS_UPDATING") {
                                LearningProfileScreenMode.PROFILE
                            } else LearningProfileScreenMode.HOME
                            _uiState.value = LearningProfileUiState(
                                mode = mode,
                                definition = definition.data,
                                profile = profile.data,
                                answers = profile.data.answers,
                                isLoading = false
                            )
                        }
                        is Result.Error -> showLoadError(profile.message)
                        Result.Loading -> Unit
                    }
                }
                is Result.Error -> showLoadError(definition.message)
                Result.Loading -> Unit
            }
        }
    }

    fun startAssessment() {
        val state = _uiState.value
        val resumeIndex = state.definition?.questions?.indexOfFirst { it.id !in state.answers } ?: -1
        editingExistingProfile = state.profile?.profileVersion?.let { it > 0 } == true
        _uiState.value = state.copy(
            mode = LearningProfileScreenMode.QUESTION,
            currentQuestionIndex = if (resumeIndex >= 0) resumeIndex else 0,
            errorMessage = null
        )
    }

    fun selectSingle(questionId: String, value: String) {
        updateAnswer(questionId, LearningAnswerDto(JsonPrimitive(value)))
    }

    fun toggleMultiple(questionId: String, value: String) {
        val question = _uiState.value.definition?.questions?.firstOrNull { it.id == questionId } ?: return
        val current = selectedValues(_uiState.value.answers[questionId])
        val updated = if (value in current) {
            current - value
        } else if (value in question.exclusiveChoices) {
            listOf(value)
        } else {
            current.filterNot { it in question.exclusiveChoices } + value
        }
        if (updated.isEmpty()) {
            val answers = _uiState.value.answers - questionId
            _uiState.value = _uiState.value.copy(answers = answers, errorMessage = null)
            queueDraftSave()
        } else {
            updateAnswer(questionId, LearningAnswerDto(JsonArray(updated.map(::JsonPrimitive))))
        }
    }

    fun updateOtherText(questionId: String, text: String) {
        val answer = _uiState.value.answers[questionId] ?: return
        _uiState.value = _uiState.value.copy(
            answers = _uiState.value.answers + (questionId to answer.copy(otherText = text)),
            errorMessage = null
        )
        queueDraftSave()
    }

    private fun updateAnswer(questionId: String, answer: LearningAnswerDto) {
        _uiState.value = _uiState.value.copy(
            answers = _uiState.value.answers + (questionId to answer),
            errorMessage = null
        )
        queueDraftSave()
    }

    fun nextQuestion() {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        val answer = state.answers[question.id]
        if (selectedValues(answer).isEmpty()
            || (question.allowOther && selectedValues(answer).contains("other") && answer?.otherText.isNullOrBlank())) {
            _uiState.value = state.copy(errorMessage = "Choose an answer to continue.")
            return
        }
        val definition = state.definition ?: return
        _uiState.value = if (state.currentQuestionIndex == definition.questions.lastIndex) {
            state.copy(mode = LearningProfileScreenMode.REVIEW, errorMessage = null)
        } else {
            state.copy(currentQuestionIndex = state.currentQuestionIndex + 1, errorMessage = null)
        }
    }

    fun previousQuestion() {
        val state = _uiState.value
        if (state.mode == LearningProfileScreenMode.REVIEW) {
            _uiState.value = state.copy(
                mode = LearningProfileScreenMode.QUESTION,
                currentQuestionIndex = state.definition?.questions?.lastIndex ?: 0,
                errorMessage = null
            )
            return
        }
        if (state.currentQuestionIndex > 0) {
            _uiState.value = state.copy(currentQuestionIndex = state.currentQuestionIndex - 1, errorMessage = null)
        } else {
            _uiState.value = state.copy(mode = LearningProfileScreenMode.HOME, errorMessage = null)
        }
    }

    fun editQuestion(index: Int) {
        if (index in _uiState.value.definition?.questions.orEmpty().indices) {
            _uiState.value = _uiState.value.copy(
                mode = LearningProfileScreenMode.QUESTION,
                currentQuestionIndex = index,
                errorMessage = null
            )
        }
    }

    fun saveDraftAndThen(onSaved: () -> Unit) {
        draftJob?.cancel()
        viewModelScope.launch {
            when (val result = repository.saveDraft(LearningAnswersRequest(_uiState.value.answers))) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(profile = result.data, errorMessage = null)
                    onSaved()
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(errorMessage = result.message)
                Result.Loading -> Unit
            }
        }
    }

    private fun queueDraftSave() {
        if (_uiState.value.answers.isEmpty()) return
        draftJob?.cancel()
        draftJob = viewModelScope.launch {
            delay(450)
            try {
                when (val result = repository.saveDraft(LearningAnswersRequest(_uiState.value.answers))) {
                    is Result.Success -> _uiState.value = _uiState.value.copy(profile = result.data)
                    is Result.Error -> _uiState.value = _uiState.value.copy(errorMessage = result.message)
                    Result.Loading -> Unit
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        }
    }

    fun skipAssessment() {
        draftJob?.cancel()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            if (_uiState.value.answers.isNotEmpty()) {
                when (val draft = repository.saveDraft(LearningAnswersRequest(_uiState.value.answers))) {
                    is Result.Success -> _uiState.value = _uiState.value.copy(profile = draft.data)
                    is Result.Error -> {
                        _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = draft.message)
                        return@launch
                    }
                    Result.Loading -> Unit
                }
            }
            when (val result = repository.skipAssessment()) {
                is Result.Success -> _uiState.value = _uiState.value.copy(
                    mode = LearningProfileScreenMode.HOME,
                    profile = result.data,
                    isSubmitting = false
                )
                is Result.Error -> _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = result.message)
                Result.Loading -> Unit
            }
        }
    }

    fun submitAssessment() {
        val state = _uiState.value
        val missing = state.definition?.questions.orEmpty().indexOfFirst { question ->
            val answer = state.answers[question.id]
            selectedValues(answer).isEmpty()
                || (question.allowOther && selectedValues(answer).contains("other") && answer?.otherText.isNullOrBlank())
        }
        if (missing >= 0) {
            _uiState.value = state.copy(
                mode = LearningProfileScreenMode.QUESTION,
                currentQuestionIndex = missing,
                errorMessage = "Answer each question before submitting."
            )
            return
        }

        draftJob?.cancel()
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            val request = LearningAnswersRequest(_uiState.value.answers)
            val result = if (editingExistingProfile) {
                repository.updateProfile(request)
            } else {
                repository.submitAssessment(request)
            }
            when (result) {
                is Result.Success -> {
                    editingExistingProfile = true
                    _uiState.value = _uiState.value.copy(
                        mode = LearningProfileScreenMode.PROFILE,
                        profile = result.data,
                        isSubmitting = false,
                        errorMessage = null
                    )
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = result.message)
                Result.Loading -> Unit
            }
        }
    }

    fun deleteProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmitting = true, errorMessage = null)
            when (val result = repository.deleteProfile()) {
                is Result.Success -> {
                    editingExistingProfile = false
                    refresh()
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(isSubmitting = false, errorMessage = result.message)
                Result.Loading -> Unit
            }
        }
    }

    private fun showLoadError(message: String?) {
        _uiState.value = _uiState.value.copy(
            mode = LearningProfileScreenMode.HOME,
            isLoading = false,
            errorMessage = message ?: "Could not load your learning profile."
        )
    }

    private fun selectedValues(answer: LearningAnswerDto?): List<String> = when (val selected = answer?.selected) {
        is JsonArray -> selected.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        is JsonPrimitive -> selected.contentOrNull?.let(::listOf).orEmpty()
        else -> emptyList()
    }
}
