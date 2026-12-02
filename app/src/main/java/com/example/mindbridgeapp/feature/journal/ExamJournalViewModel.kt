package com.example.mindbridgeapp.feature.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.sync.RemoteJournalDto
import com.example.mindbridgeapp.core.sync.SyncRepository
import com.example.mindbridgeapp.data.local.dao.JournalDao
import com.example.mindbridgeapp.data.local.entity.JournalEntryEntity
import com.example.mindbridgeapp.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.mindbridgeapp.feature.chatbot.data.remote.AIApiService
import com.example.mindbridgeapp.feature.chatbot.data.remote.SummarizeRequest
import com.example.mindbridgeapp.feature.mood.domain.model.MoodType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject

data class ReflectionUiState(
    val reflection: String? = null,
    val prompts: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class SummaryUiState(
    val summary: String? = null,
    val keyPoints: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ExamJournalViewModel @Inject constructor(
    private val observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    private val journalDao: JournalDao,
    private val syncRepository: SyncRepository,
    private val aiApiService: AIApiService,
    private val json: Json
) : ViewModel() {

    private val _reflectionState = MutableStateFlow(ReflectionUiState())
    val reflectionState: StateFlow<ReflectionUiState> = _reflectionState.asStateFlow()

    private val _summaryState = MutableStateFlow(SummaryUiState())
    val summaryState: StateFlow<SummaryUiState> = _summaryState.asStateFlow()

    val entries: StateFlow<List<ExamJournalEntryUi>> = observeAuthSessionUseCase()
        .flatMapLatest { session ->
            val userId = session.userId.orEmpty()
            if (userId.isEmpty()) {
                flowOf(emptyList())
            } else {
                journalDao.getEntriesForUser(userId).map { list ->
                    list.map { entity ->
                        ExamJournalEntryUi(
                            id = entity.id,
                            date = entity.date,
                            prompt = entity.prompt,
                            content = entity.content,
                            mood = entity.mood?.let { name -> MoodType.entries.find { it.name == name } }
                        )
                    }
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun fetchJournalReflection(journalId: String) {
        viewModelScope.launch {
            _reflectionState.value = ReflectionUiState(isLoading = true)
            try {
                val res = aiApiService.getJournalReflection(journalId)
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    _reflectionState.value = ReflectionUiState(
                        reflection = body.reflection,
                        prompts = body.prompts,
                        isLoading = false
                    )
                } else {
                    _reflectionState.value = ReflectionUiState(
                        isLoading = false,
                        errorMessage = "Failed to load reflection (HTTP ${res.code()})."
                    )
                }
            } catch (e: Exception) {
                _reflectionState.value = ReflectionUiState(
                    isLoading = false,
                    errorMessage = e.message ?: "Network error loading reflection."
                )
            }
        }
    }

    fun clearReflection() {
        _reflectionState.value = ReflectionUiState()
    }

    fun summarizeJournal(text: String) {
        viewModelScope.launch {
            _summaryState.value = SummaryUiState(isLoading = true)
            try {
                val res = aiApiService.summarizeText(SummarizeRequest(text = text, type = "JOURNAL"))
                if (res.isSuccessful && res.body() != null) {
                    val body = res.body()!!
                    _summaryState.value = SummaryUiState(
                        summary = body.summary,
                        keyPoints = body.keyPoints,
                        isLoading = false
                    )
                } else {
                    _summaryState.value = SummaryUiState(
                        isLoading = false,
                        errorMessage = "Failed to generate summary (HTTP ${res.code()})."
                    )
                }
            } catch (e: Exception) {
                _summaryState.value = SummaryUiState(
                    isLoading = false,
                    errorMessage = e.message ?: "Network error generating summary."
                )
            }
        }
    }

    fun clearSummary() {
        _summaryState.value = SummaryUiState()
    }

    fun saveEntry(
        existingId: String?,
        prompt: String,
        content: String,
        mood: MoodType?
    ) {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            if (userId.isBlank()) return@launch

            val now = System.currentTimeMillis()
            val id = existingId ?: UUID.randomUUID().toString()
            val isUpdate = existingId != null
            val existing = if (isUpdate) withContext(Dispatchers.IO) { journalDao.getById(id, userId) } else null

            val entity = JournalEntryEntity(
                id = id,
                userId = userId,
                date = existing?.date ?: DateUtils.getTodayLocalDate(),
                prompt = prompt,
                content = content,
                mood = mood?.name,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isDeleted = false
            )

            withContext(Dispatchers.IO) {
                journalDao.upsert(entity)
            }

            val dto = RemoteJournalDto(
                id = entity.id,
                date = entity.date,
                prompt = entity.prompt,
                content = entity.content,
                mood = entity.mood,
                createdAt = entity.createdAt,
                updatedAt = entity.updatedAt,
                isDeleted = false
            )
            syncRepository.enqueueChange(
                userId = userId,
                entityType = "JOURNAL",
                entityId = entity.id,
                operation = if (isUpdate) "UPDATE" else "CREATE",
                payloadJson = json.encodeToString(dto),
                clientUpdatedAt = now
            )
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            val userId = observeAuthSessionUseCase().first().userId.orEmpty()
            if (userId.isBlank()) return@launch
            val now = System.currentTimeMillis()

            val existing = withContext(Dispatchers.IO) {
                val item = journalDao.getById(entryId, userId)
                journalDao.softDelete(entryId, userId, now)
                item
            }

            if (existing != null) {
                val dto = RemoteJournalDto(
                    id = existing.id,
                    date = existing.date,
                    prompt = existing.prompt,
                    content = existing.content,
                    mood = existing.mood,
                    createdAt = existing.createdAt,
                    updatedAt = now,
                    isDeleted = true
                )
                syncRepository.enqueueChange(
                    userId = userId,
                    entityType = "JOURNAL",
                    entityId = existing.id,
                    operation = "DELETE",
                    payloadJson = json.encodeToString(dto),
                    clientUpdatedAt = now
                )
            }
        }
    }
}
