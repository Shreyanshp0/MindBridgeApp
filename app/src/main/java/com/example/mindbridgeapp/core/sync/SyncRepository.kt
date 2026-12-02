package com.example.mindbridgeapp.core.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.example.mindbridgeapp.data.local.dao.JournalDao
import com.example.mindbridgeapp.data.local.dao.MoodDao
import com.example.mindbridgeapp.data.local.dao.PendingSyncDao
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.data.local.entity.JournalEntryEntity
import com.example.mindbridgeapp.data.local.entity.MoodEntity
import com.example.mindbridgeapp.data.local.entity.PendingSyncEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepository @Inject constructor(
    private val pendingSyncDao: PendingSyncDao,
    private val moodDao: MoodDao,
    private val journalDao: JournalDao,
    private val plannerDao: PlannerDao,
    private val syncApiService: SyncApiService,
    private val connectivityMonitor: ConnectivityMonitor,
    private val syncScheduler: SyncScheduler,
    private val dataStore: DataStore<Preferences>
) {
    private val KEY_LAST_SYNCED_AT = longPreferencesKey("last_synced_at_millis")
    private val _isSyncing = MutableStateFlow(false)

    suspend fun enqueueChange(
        userId: String,
        entityType: String,
        entityId: String,
        operation: String,
        payloadJson: String,
        clientUpdatedAt: Long = System.currentTimeMillis()
    ) {
        if (userId.isBlank()) return
        withContext(Dispatchers.IO) {
            pendingSyncDao.upsert(
                PendingSyncEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    entityType = entityType,
                    entityId = entityId,
                    operation = operation,
                    payloadJson = payloadJson,
                    clientUpdatedAt = clientUpdatedAt,
                    status = "PENDING"
                )
            )
        }
        syncScheduler.scheduleImmediateSync()
    }

    fun observeSyncSummary(userId: String): Flow<SyncSummary> {
        val lastSyncedFlow = dataStore.data.map { it[KEY_LAST_SYNCED_AT] }
        return combine(
            connectivityMonitor.isOnline,
            pendingSyncDao.observePendingCount(userId),
            pendingSyncDao.observeFailedCount(userId),
            _isSyncing,
            lastSyncedFlow
        ) { isOnline, pendingCount, failedCount, isSyncing, lastSyncedAt ->
            val state = when {
                isSyncing -> SyncState.SYNCING
                !isOnline -> SyncState.OFFLINE
                failedCount > 0 -> SyncState.SYNC_FAILED
                pendingCount > 0 -> SyncState.PENDING_CHANGES
                else -> SyncState.ONLINE
            }
            SyncSummary(
                state = state,
                isOnline = isOnline,
                pendingCount = pendingCount,
                failedCount = failedCount,
                lastSyncedAtMillis = lastSyncedAt
            )
        }
    }

    suspend fun syncNow(userId: String): Boolean {
        if (userId.isBlank()) return true
        if (!connectivityMonitor.checkCurrentConnectivity()) return false

        return withContext(Dispatchers.IO) {
            _isSyncing.value = true
            try {
                // 1. Push pending outbox items
                val pending = pendingSyncDao.getPendingForUser(userId)
                if (pending.isNotEmpty()) {
                    val pushReq = SyncPushRequest(
                        items = pending.map {
                            SyncItemDto(
                                outboxId = it.id,
                                entityType = it.entityType,
                                entityId = it.entityId,
                                operation = it.operation,
                                payloadJson = it.payloadJson,
                                clientUpdatedAt = it.clientUpdatedAt
                            )
                        }
                    )
                    val pushRes = syncApiService.push(pushReq)
                    if (pushRes.isSuccessful && pushRes.body() != null) {
                        val body = pushRes.body() ?: run {
                            pending.forEach { pendingSyncDao.markFailed(it.id, "HTTP ${pushRes.code()}") }
                            return@withContext false
                        }
                        if (body.syncedIds.isNotEmpty()) {
                            pendingSyncDao.markSynced(body.syncedIds)
                        }
                        body.failed.forEach { failure ->
                            pendingSyncDao.markFailed(failure.outboxId, failure.reason)
                        }
                    } else {
                        pending.forEach {
                            pendingSyncDao.markFailed(it.id, "HTTP ${pushRes.code()}")
                        }
                        return@withContext false
                    }
                }

                // 2. Pull remote delta since last sync (timestamp-based conflict reconciliation)
                var currentSince = dataStore.data.first()[KEY_LAST_SYNCED_AT] ?: 0L
                var hasMore = true
                var pullSuccess = true

                while (hasMore) {
                    val pullRes = syncApiService.pull(currentSince)
                    if (pullRes.isSuccessful && pullRes.body() != null) {
                        val delta = pullRes.body() ?: run { pullSuccess = false; break }
                        reconcilePull(userId, delta)
                        dataStore.edit { it[KEY_LAST_SYNCED_AT] = delta.serverTimestamp }
                        pendingSyncDao.pruneSynced(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000L)
                        hasMore = delta.hasMore && delta.nextSince != null && delta.nextSince > currentSince
                        if (delta.nextSince != null) {
                            currentSince = delta.nextSince
                        }
                    } else {
                        pullSuccess = false
                        hasMore = false
                    }
                }
                pullSuccess
            } catch (_: Throwable) {
                false
            } finally {
                _isSyncing.value = false
            }
        }
    }

    private suspend fun reconcilePull(userId: String, delta: SyncPullResponse) {
        // Reconcile only when remote updatedAt > local updatedAt so newer offline edits are never overwritten
        delta.moods.forEach { remote ->
            val local = moodDao.getMoodForDate(userId, remote.localDate).first()
            if (local == null || remote.updatedAt > local.updatedAt) {
                moodDao.insertOrUpdate(
                    MoodEntity(
                        id = remote.id,
                        userId = userId,
                        mood = remote.mood,
                        intensity = remote.intensity,
                        note = remote.note,
                        createdAt = remote.createdAt,
                        updatedAt = remote.updatedAt,
                        localDate = remote.localDate
                    )
                )
            }
        }

        delta.journals.forEach { remote ->
            val local = journalDao.getById(remote.id, userId)
            if (local == null || remote.updatedAt > local.updatedAt) {
                journalDao.upsert(
                    JournalEntryEntity(
                        id = remote.id,
                        userId = userId,
                        date = remote.date,
                        prompt = remote.prompt,
                        content = remote.content,
                        mood = remote.mood,
                        createdAt = remote.createdAt,
                        updatedAt = remote.updatedAt,
                        isDeleted = remote.isDeleted
                    )
                )
            }
        }

        delta.studyTasks.forEach { remote ->
            val local = plannerDao.getTaskById(remote.id, userId).first()
            if (remote.isDeleted) {
                if (local == null || remote.updatedAt > local.updatedAt) {
                    plannerDao.deleteTask(remote.id, userId)
                }
            } else if (local == null || remote.updatedAt > local.updatedAt) {
                plannerDao.insertTask(
                    StudyTaskEntity(
                        id = remote.id,
                        userId = userId,
                        subjectId = remote.subjectId,
                        title = remote.title,
                        description = remote.description,
                        scheduledDate = remote.scheduledDate,
                        startTime = remote.startTime,
                        estimatedDurationMinutes = remote.estimatedDurationMinutes,
                        priority = remote.priority,
                        status = remote.status,
                        createdAt = remote.createdAt,
                        updatedAt = remote.updatedAt,
                        completedAt = remote.completedAt,
                        studyPlanId = remote.studyPlanId,
                        source = remote.source
                    )
                )
            }
        }
    }
}
