package com.example.mindbridgeapp.feature.chatbot.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class CreateConversationRequest(
    val title: String? = null,
    val type: String = "WELLNESS"
)

@Serializable
data class ConversationDto(
    val id: String,
    val userId: String,
    val title: String,
    val createdAt: String,
    val updatedAt: String,
    val type: String? = null
)

@Serializable
data class SendMessageRequest(
    val content: String,
    val context: ContextPayloadDto? = null,
    val requestId: String? = null
)

@Serializable
data class ContextPayloadDto(
    val includeMoodSummary: Boolean = false,
    val includeAssessmentSummary: Boolean = false,
    val includeStudySummary: Boolean = false
)

@Serializable
data class SourceCitationDto(
    val title: String,
    val url: String? = null,
    val snippet: String? = null
)

@Serializable
data class CrisisResourceDto(
    val name: String,
    val contact: String,
    val description: String? = null
)

@Serializable
data class SafetyInfoDto(
    val isCrisis: Boolean = false,
    val level: String? = null,
    val resources: List<CrisisResourceDto> = emptyList()
)

@Serializable
data class ChatMessageDto(
    val id: String,
    val conversationId: String,
    val userId: String,
    val role: String,
    val content: String,
    val createdAt: String,
    val sources: List<SourceCitationDto>? = null,
    val safety: SafetyInfoDto? = null,
    val requestId: String? = null
)

@Serializable
data class SendMessageResponse(
    val conversationId: String,
    val message: ChatMessageDto,
    val sources: List<SourceCitationDto>? = null,
    val safety: SafetyInfoDto? = null
)

@Serializable
data class AiInsightsResponse(
    val insights: List<String> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val summary: String? = null
)

@Serializable
data class JournalReflectionResponse(
    val reflection: String,
    val prompts: List<String> = emptyList()
)

@Serializable
data class SummarizeRequest(
    val text: String? = null,
    val type: String = "PLANNER"
)

@Serializable
data class SummarizeResponse(
    val summary: String,
    val keyPoints: List<String> = emptyList()
)
