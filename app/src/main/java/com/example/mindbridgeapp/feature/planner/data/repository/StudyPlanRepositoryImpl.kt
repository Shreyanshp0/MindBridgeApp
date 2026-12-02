package com.example.mindbridgeapp.feature.planner.data.repository

import androidx.room.withTransaction
import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.core.sync.RemoteStudyTaskDto
import com.example.mindbridgeapp.core.sync.SyncRepository
import com.example.mindbridgeapp.data.local.dao.PlannerDao
import com.example.mindbridgeapp.data.local.dao.StudyPlanDao
import com.example.mindbridgeapp.data.local.database.CalmWeekDatabase
import com.example.mindbridgeapp.data.local.entity.StudyPlanEntity
import com.example.mindbridgeapp.data.local.entity.StudyTaskEntity
import com.example.mindbridgeapp.feature.chatbot.data.remote.AIApiService
import com.example.mindbridgeapp.feature.chatbot.data.remote.ApiErrorResponse
import com.example.mindbridgeapp.feature.chatbot.data.remote.GeneratePlanRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.ProposedSessionDto
import com.example.mindbridgeapp.feature.chatbot.data.remote.StudyPlanStatusUpdateRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.StudyPlanUpdateRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.SubjectSummaryDto
import com.example.mindbridgeapp.feature.planner.data.mapper.toDomain
import com.example.mindbridgeapp.feature.planner.domain.model.GeneratedStudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.ProposedStudySession
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlan
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanSource
import com.example.mindbridgeapp.feature.planner.domain.model.StudyPlanStatus
import com.example.mindbridgeapp.feature.planner.domain.model.TaskPriority
import com.example.mindbridgeapp.feature.planner.domain.repository.StudyPlanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StudyPlanRepositoryImpl @Inject constructor(
    private val apiService: AIApiService,
    private val studyPlanDao: StudyPlanDao,
    private val plannerDao: PlannerDao,
    private val database: CalmWeekDatabase,
    private val syncRepository: SyncRepository,
    private val json: Json
) : StudyPlanRepository {

    override suspend fun generateStudyPlan(
        userId: String,
        studentRequirements: String,
        availabilityContext: String
    ): Result<GeneratedStudyPlan> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                val today = DateUtils.getTodayLocalDate()
                val subjects = plannerDao.getSubjectsForUser(userId).first()
                val subjectSummaries = subjects.map { SubjectSummaryDto(it.id, it.name) }
                val enrichedAvailability = buildString {
                    append("Today's date is $today. ")
                    if (availabilityContext.isNotBlank()) {
                        append(availabilityContext.trim())
                    }
                }.trim()
                val req = GeneratePlanRequest(studentRequirements, subjectSummaries, enrichedAvailability)

                val res = try {
                    apiService.generateStudyPlan(req)
                } catch (e: Exception) {
                    return@withContext Result.Error(
                        e,
                        "Unable to reach CalmWeek AI to generate a study plan. Please check your connection."
                    )
                }

                if (res.code() == 401) {
                    return@withContext Result.Error(
                        message = "Your session is not authorized for online AI. Please sign in again."
                    )
                }

                if (!res.isSuccessful || res.body() == null) {
                    val serverMessage = res.errorBody()?.string()?.let { errorBody ->
                        try {
                            json.decodeFromString<ApiErrorResponse>(errorBody).message
                        } catch (_: SerializationException) {
                            null
                        }
                    }?.takeIf(String::isNotBlank)
                    return@withContext Result.Error(
                        message = serverMessage
                            ?: "Failed to generate study plan (HTTP ${res.code()}). Please try again."
                    )
                }

                val body = res.body() ?: return@withContext Result.Error(message = "Empty response from server.")
                val minSessionDate = body.sessions.mapNotNull { it.date.takeIf { d -> d.length >= 10 } }.minOrNull()
                val shiftDays = if (minSessionDate != null && minSessionDate < today) {
                    computeDaysBetween(minSessionDate, today).coerceAtLeast(0)
                } else {
                    0
                }
                val generatedPlan = GeneratedStudyPlan(
                    planId = body.planId,
                    title = body.title,
                    summary = body.summary,
                    status = body.status,
                    sessions = body.sessions.map { s ->
                        val adjustedDate = if (shiftDays > 0) shiftDateByDays(s.date, shiftDays) else s.date
                        ProposedStudySession(
                            temporaryId = s.temporaryId,
                            subjectId = s.subjectId,
                            title = s.title,
                            description = s.description,
                            date = adjustedDate,
                            startTime = s.startTime,
                            endTime = s.endTime,
                            durationMinutes = s.durationMinutes,
                            sessionType = s.sessionType,
                            priority = TaskPriority.fromName(s.priority)
                        )
                    }
                )

                Result.Success(generatedPlan)
            } catch (e: Exception) {
                Result.Error(e, "Failed to generate study plan: ${e.message}")
            }
        }
    }

    override suspend fun acceptStudyPlan(userId: String, plan: GeneratedStudyPlan): Result<StudyPlan> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        if (plan.sessions.isEmpty()) {
            return Result.Error(message = "Cannot accept a study plan with no sessions.")
        }
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val existingTasks = plannerDao.getAllTasksForUser(userId).first()
                    .filter { it.status != "COMPLETED" }

                for (session in plan.sessions) {
                    if (session.sessionType.contains("BREAK", ignoreCase = true)) continue
                    val sessionStart = parseMinutesOfDay(session.startTime) ?: continue
                    val sessionEnd = sessionStart + session.durationMinutes.coerceAtLeast(5)
                    val conflict = existingTasks.firstOrNull { task ->
                        if (task.scheduledDate != session.date) return@firstOrNull false
                        val taskStart = parseMinutesOfDay(task.startTime) ?: return@firstOrNull false
                        val taskEnd = taskStart + task.estimatedDurationMinutes.coerceAtLeast(5)
                        sessionStart < taskEnd && taskStart < sessionEnd
                    }
                    if (conflict != null) {
                        return@withContext Result.Error(
                            message = "Scheduling conflict on ${session.date} at ${session.startTime} with \"${conflict.title}\". Edit or remove the session first."
                        )
                    }
                }

                val remoteUpdate = try {
                    apiService.updateStudyPlan(
                        plan.planId,
                        StudyPlanUpdateRequest(
                            status = StudyPlanStatus.ACCEPTED.name,
                            sessions = plan.sessions.map { session ->
                                ProposedSessionDto(
                                    temporaryId = session.temporaryId,
                                    subjectId = session.subjectId,
                                    title = session.title,
                                    description = session.description,
                                    date = session.date,
                                    startTime = session.startTime,
                                    endTime = session.endTime,
                                    durationMinutes = session.durationMinutes,
                                    sessionType = session.sessionType,
                                    priority = session.priority.name
                                )
                            }
                        )
                    )
                } catch (e: Exception) {
                    return@withContext Result.Error(
                        e,
                        "Unable to save the accepted study plan to CalmWeek. Please try again."
                    )
                }
                if (!remoteUpdate.isSuccessful) {
                    return@withContext Result.Error(
                        message = "Failed to save the accepted study plan (HTTP ${remoteUpdate.code()}). Please try again."
                    )
                }

                val planEntity = StudyPlanEntity(
                    id = plan.planId,
                    userId = userId,
                    title = plan.title,
                    description = plan.summary,
                    status = StudyPlanStatus.ACCEPTED.name,
                    source = StudyPlanSource.AI_GENERATED.name,
                    generationId = plan.planId,
                    createdAt = now,
                    updatedAt = now,
                    acceptedAt = now,
                    timezone = "UTC"
                )

                val taskEntities = plan.sessions.map { s ->
                    StudyTaskEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        subjectId = s.subjectId,
                        title = s.title,
                        description = s.description,
                        scheduledDate = s.date,
                        startTime = s.startTime,
                        estimatedDurationMinutes = s.durationMinutes,
                        priority = s.priority.name,
                        status = "PENDING",
                        createdAt = now,
                        updatedAt = now,
                        completedAt = null,
                        studyPlanId = plan.planId,
                        source = StudyPlanSource.AI_GENERATED.name
                    )
                }

                var insertedTasks = false
                database.withTransaction {
                    val existing = studyPlanDao.getStudyPlanById(plan.planId, userId).first()
                    if (existing != null && existing.status == StudyPlanStatus.ACCEPTED.name) {
                        // Already accepted
                    } else {
                        studyPlanDao.insertStudyPlan(planEntity)
                        taskEntities.forEach { plannerDao.insertTask(it) }
                        insertedTasks = true
                    }
                }

                if (insertedTasks) {
                    taskEntities.forEach { entity ->
                        val dto = RemoteStudyTaskDto(
                            id = entity.id,
                            subjectId = entity.subjectId,
                            title = entity.title,
                            description = entity.description,
                            scheduledDate = entity.scheduledDate,
                            startTime = entity.startTime,
                            estimatedDurationMinutes = entity.estimatedDurationMinutes,
                            priority = entity.priority,
                            status = entity.status,
                            createdAt = entity.createdAt,
                            updatedAt = entity.updatedAt,
                            completedAt = entity.completedAt,
                            studyPlanId = entity.studyPlanId,
                            source = entity.source,
                            isDeleted = false
                        )
                        syncRepository.enqueueChange(
                            userId = userId,
                            entityType = "STUDY_TASK",
                            entityId = entity.id,
                            operation = "CREATE",
                            payloadJson = json.encodeToString(dto),
                            clientUpdatedAt = now
                        )
                    }
                }

                Result.Success(planEntity.toDomain())
            } catch (e: Exception) {
                Result.Error(e, "Failed to accept study plan: ${e.message}")
            }
        }
    }

    override suspend fun rejectStudyPlan(userId: String, planId: String): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                val existing = studyPlanDao.getStudyPlanById(planId, userId).first()
                if (existing != null && existing.status == StudyPlanStatus.ACCEPTED.name) {
                    return@withContext Result.Success(Unit)
                }
                val remoteUpdate = try {
                    apiService.updateStudyPlanStatus(
                        planId,
                        StudyPlanStatusUpdateRequest(status = StudyPlanStatus.REJECTED.name)
                    )
                } catch (e: Exception) {
                    return@withContext Result.Error(
                        e,
                        "Unable to save the rejected study plan to CalmWeek. Please try again."
                    )
                }
                if (!remoteUpdate.isSuccessful) {
                    return@withContext Result.Error(
                        message = "Failed to save the rejected study plan (HTTP ${remoteUpdate.code()}). Please try again."
                    )
                }
                if (existing != null) {
                    studyPlanDao.insertStudyPlan(
                        existing.copy(
                            status = StudyPlanStatus.REJECTED.name,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e, "Failed to reject plan: ${e.message}")
            }
        }
    }

    private fun computeDaysBetween(startIso: String, endIso: String): Int {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val start = sdf.parse(startIso.take(10)) ?: return 0
            val end = sdf.parse(endIso.take(10)) ?: return 0
            ((end.time - start.time) / (24L * 60L * 60L * 1000L)).toInt()
        } catch (_: Exception) {
            0
        }
    }

    private fun shiftDateByDays(isoDate: String, days: Int): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(isoDate.take(10)) ?: return isoDate
            val cal = Calendar.getInstance().apply {
                time = parsed
                add(Calendar.DAY_OF_YEAR, days)
            }
            sdf.format(cal.time)
        } catch (_: Exception) {
            isoDate
        }
    }

    private fun parseMinutesOfDay(time: String?): Int? {
        if (time.isNullOrBlank()) return null
        val parts = time.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        if (hour !in 0..23 || minute !in 0..59) return null
        return hour * 60 + minute
    }

    override fun getStudyPlans(userId: String): Flow<List<StudyPlan>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return studyPlanDao.getStudyPlansForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }
}
