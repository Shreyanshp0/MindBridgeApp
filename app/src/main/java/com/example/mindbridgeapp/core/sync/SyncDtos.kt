package com.example.mindbridgeapp.core.sync

import kotlinx.serialization.Serializable

enum class SyncState {
    ONLINE,
    OFFLINE,
    SYNCING,
    PENDING_CHANGES,
    SYNC_FAILED
}

data class SyncSummary(
    val state: SyncState = SyncState.ONLINE,
    val isOnline: Boolean = true,
    val pendingCount: Int = 0,
    val failedCount: Int = 0,
    val lastSyncedAtMillis: Long? = null
)

@Serializable
data class SyncItemDto(
    val outboxId: String,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val payloadJson: String,
    val clientUpdatedAt: Long
)

@Serializable
data class SyncPushRequest(
    val items: List<SyncItemDto>
)

@Serializable
data class SyncFailureDto(
    val outboxId: String,
    val reason: String
)

@Serializable
data class SyncPushResponse(
    val syncedIds: List<String> = emptyList(),
    val failed: List<SyncFailureDto> = emptyList(),
    val serverTimestamp: Long = System.currentTimeMillis()
)

@Serializable
data class RemoteJournalDto(
    val id: String,
    val date: String,
    val prompt: String,
    val content: String,
    val mood: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val isDeleted: Boolean = false
)

@Serializable
data class RemoteMoodDto(
    val id: String,
    val mood: String,
    val intensity: Int,
    val note: String? = null,
    val localDate: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class RemoteStudyTaskDto(
    val id: String,
    val subjectId: String? = null,
    val title: String,
    val description: String? = null,
    val scheduledDate: String,
    val startTime: String? = null,
    val estimatedDurationMinutes: Int,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long,
    val completedAt: Long? = null,
    val studyPlanId: String? = null,
    val source: String = "MANUAL",
    val isDeleted: Boolean = false
)

@Serializable
data class SyncPullResponse(
    val serverTimestamp: Long = System.currentTimeMillis(),
    val hasMore: Boolean = false,
    val nextSince: Long? = null,
    val moods: List<RemoteMoodDto> = emptyList(),
    val journals: List<RemoteJournalDto> = emptyList(),
    val studyTasks: List<RemoteStudyTaskDto> = emptyList()
)
