package com.example.mindbridgeapp.feature.chatbot.domain.repository

import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.feature.chatbot.data.remote.SafetyInfoDto
import com.example.mindbridgeapp.feature.chatbot.data.remote.SourceCitationDto
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.ConversationType
import kotlinx.coroutines.flow.Flow

sealed class ChatStreamEvent {
    data class Delta(val text: String) : ChatStreamEvent()
    data class Complete(
        val message: ChatMessage,
        val sources: List<SourceCitationDto> = emptyList(),
        val safety: SafetyInfoDto? = null
    ) : ChatStreamEvent()
    data class Error(val message: String) : ChatStreamEvent()
}

interface ChatRepository {
    fun getConversations(
        userId: String,
        conversationType: ConversationType = ConversationType.WELLNESS
    ): Flow<List<Conversation>>
    fun getMessages(userId: String, conversationId: String): Flow<List<ChatMessage>>
    suspend fun createConversation(
        userId: String,
        initialTitle: String? = null,
        conversationType: ConversationType = ConversationType.WELLNESS
    ): Result<Conversation>
    suspend fun sendMessage(
        userId: String,
        conversationId: String,
        content: String,
        contextPreferences: ChatContextPreferences
    ): Result<ChatMessage>
    suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit>
}
