package com.example.mindbridgeapp.feature.chatbot.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class GeneratePlanRequest(
    val studentRequirements: String,
    val existingSubjects: List<SubjectSummaryDto>,
    val availabilityContext: String,
    val timezone: String = java.util.TimeZone.getDefault().id
)

@Serializable
data class SubjectSummaryDto(
    val id: String,
    val name: String
)

@Serializable
data class ProposedSessionDto(
    val temporaryId: String,
    val subjectId: String,
    val title: String,
    val description: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val durationMinutes: Int,
    val sessionType: String,
    val priority: String
)

@Serializable
data class GeneratePlanResponse(
    val planId: String,
    val title: String,
    val summary: String,
    val status: String,
    val sessions: List<ProposedSessionDto>
)

@Serializable
data class StudyPlanUpdateRequest(
    val status: String,
    val sessions: List<ProposedSessionDto>
)

@Serializable
data class StudyPlanStatusUpdateRequest(
    val status: String
)

@Serializable
data class ApiErrorResponse(
    val message: String
)
