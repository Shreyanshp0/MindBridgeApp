package com.example.mindbridgeapp.feature.chatbot.data.repository

import com.example.mindbridgeapp.core.common.DateUtils
import com.example.mindbridgeapp.core.common.Result
import com.example.mindbridgeapp.data.local.dao.ChatDao
import com.example.mindbridgeapp.data.local.entity.ChatMessageEntity
import com.example.mindbridgeapp.data.local.entity.ConversationEntity
import com.example.mindbridgeapp.feature.chatbot.data.mapper.toDomain
import com.example.mindbridgeapp.feature.chatbot.data.remote.AIApiService
import com.example.mindbridgeapp.feature.chatbot.data.remote.ContextPayloadDto
import com.example.mindbridgeapp.feature.chatbot.data.remote.CreateConversationRequest
import com.example.mindbridgeapp.feature.chatbot.data.remote.SendMessageRequest
import com.example.mindbridgeapp.feature.chatbot.domain.context.ChatContextBuilder
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatContextPreferences
import com.example.mindbridgeapp.feature.chatbot.domain.model.ChatMessage
import com.example.mindbridgeapp.feature.chatbot.domain.model.Conversation
import com.example.mindbridgeapp.feature.chatbot.domain.model.ConversationType
import com.example.mindbridgeapp.feature.chatbot.domain.model.MessageRole
import com.example.mindbridgeapp.feature.chatbot.domain.repository.ChatRepository
import com.example.mindbridgeapp.feature.chatbot.domain.safety.AISafetyEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val chatDao: ChatDao,
    private val apiService: AIApiService,
    private val contextBuilder: ChatContextBuilder
) : ChatRepository {

    override fun getConversations(
        userId: String,
        conversationType: ConversationType
    ): Flow<List<Conversation>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return chatDao.getConversationsForUserByType(userId, conversationType.value).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getMessages(userId: String, conversationId: String): Flow<List<ChatMessage>> {
        if (userId.isBlank()) return flowOf(emptyList())
        return chatDao.getMessagesForConversation(conversationId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun createConversation(
        userId: String,
        initialTitle: String?,
        conversationType: ConversationType
    ): Result<Conversation> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                val now = System.currentTimeMillis()
                val title = initialTitle ?: if (conversationType == ConversationType.STUDY_PLANNER) {
                    "Study Plan Session"
                } else {
                    "Wellness Chat"
                }
                val remoteId = try {
                    val res = apiService.createConversation(
                        CreateConversationRequest(title = title, type = conversationType.value)
                    )
                    if (res.isSuccessful) res.body()?.id else null
                } catch (_: Throwable) {
                    null
                }
                val conversationId = remoteId ?: UUID.randomUUID().toString()

                val entity = ConversationEntity(
                    id = conversationId,
                    userId = userId,
                    title = title,
                    createdAt = now,
                    updatedAt = now,
                    conversationType = conversationType.value
                )

                chatDao.insertConversation(entity)

                Result.Success(entity.toDomain())
            } catch (e: Throwable) {
                Result.Error(e, "Failed to create conversation: ${e.message}")
            }
        }
    }

    override suspend fun sendMessage(
        userId: String,
        conversationId: String,
        content: String,
        contextPreferences: ChatContextPreferences
    ): Result<ChatMessage> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                if (content.isBlank()) {
                    return@withContext Result.Error(message = "Message cannot be empty.")
                }

                val now = System.currentTimeMillis()
                val userMsgId = UUID.randomUUID().toString()

                // Save user message locally
                val userMessageEntity = ChatMessageEntity(
                    id = userMsgId,
                    conversationId = conversationId,
                    userId = userId,
                    role = MessageRole.USER.value,
                    content = content.trim(),
                    createdAt = now
                )
                chatDao.insertMessage(userMessageEntity)

                // Update conversation timestamp
                val conversation = chatDao.getConversationById(conversationId, userId).first()
                if (conversation != null) {
                    chatDao.updateConversation(conversation.copy(updatedAt = now))
                }

                if (AISafetyEngine.isCrisisMessage(content)) {
                    val crisisMsg = ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        conversationId = conversationId,
                        userId = userId,
                        role = MessageRole.ASSISTANT.value,
                        content = AISafetyEngine.getFallbackCrisisResponseText(),
                        createdAt = System.currentTimeMillis()
                    )
                    chatDao.insertMessage(crisisMsg)
                    return@withContext Result.Success(crisisMsg.toDomain())
                }

                val requestBody = SendMessageRequest(
                    content = content.trim(),
                    context = ContextPayloadDto(
                        includeMoodSummary = contextPreferences.includeMoodSummary,
                        includeAssessmentSummary = contextPreferences.includeAssessmentSummary,
                        includeStudySummary = contextPreferences.includeStudySummary
                    )
                )

                var activeConversationId = conversationId
                var apiResponse = try {
                    apiService.sendMessage(
                        conversationId = activeConversationId,
                        request = requestBody
                    )
                } catch (e: Throwable) {
                    return@withContext Result.Error(
                        e,
                        "Unable to reach CalmWeek AI. Please check your internet connection."
                    )
                }

                // Recover when sending to a locally-created/offline conversation not yet on the server
                if (apiResponse.code() == 404) {
                    val localConv = chatDao.getConversationById(activeConversationId, userId).first()
                    val remoteConvRes = try {
                        apiService.createConversation(
                            CreateConversationRequest(
                                title = localConv?.title ?: "Wellness Chat",
                                type = localConv?.conversationType ?: ConversationType.WELLNESS.value
                            )
                        )
                    } catch (_: Throwable) {
                        null
                    }
                    val remoteId = if (remoteConvRes?.isSuccessful == true) remoteConvRes.body()?.id else null
                    if (!remoteId.isNullOrBlank()) {
                        val oldId = activeConversationId
                        activeConversationId = remoteId
                        if (localConv != null) {
                            chatDao.insertConversation(localConv.copy(id = remoteId, updatedAt = System.currentTimeMillis()))
                            chatDao.reassignMessagesConversationId(oldId, remoteId)
                            chatDao.deleteConversation(oldId, userId)
                        }
                        apiResponse = try {
                            apiService.sendMessage(conversationId = remoteId, request = requestBody)
                        } catch (e: Throwable) {
                            return@withContext Result.Error(
                                e,
                                "Unable to reach CalmWeek AI. Please check your internet connection."
                            )
                        }
                    }
                }

                if (apiResponse.code() == 401) {
                    return@withContext Result.Error(
                        message = "Your session is not authorized for online AI. Please sign in again."
                    )
                }

                if (!apiResponse.isSuccessful || apiResponse.body() == null) {
                    return@withContext Result.Error(
                        message = "CalmWeek AI request failed (HTTP ${apiResponse.code()}). Please try again."
                    )
                }

                val body = apiResponse.body() ?: return@withContext Result.Error(message = "CalmWeek AI returned an empty response.")
                val assistantContent = body.message.content
                if (assistantContent.isBlank()) {
                    return@withContext Result.Error(message = "CalmWeek AI returned an empty response.")
                }

                val assistantMessageEntity = ChatMessageEntity(
                    id = body.message.id.ifBlank { UUID.randomUUID().toString() },
                    conversationId = activeConversationId,
                    userId = userId,
                    role = MessageRole.ASSISTANT.value,
                    content = assistantContent,
                    createdAt = System.currentTimeMillis()
                )

                chatDao.insertMessage(assistantMessageEntity)

                Result.Success(assistantMessageEntity.toDomain())
            } catch (e: Throwable) {
                Result.Error(e, "Failed to send message: ${e.message}")
            }
        }
    }

    override suspend fun deleteConversation(
        userId: String,
        conversationId: String
    ): Result<Unit> {
        if (userId.isBlank()) return Result.Error(message = "User is not authenticated.")
        return withContext(Dispatchers.IO) {
            try {
                chatDao.deleteConversation(conversationId, userId)
                try {
                    apiService.deleteConversation(conversationId)
                } catch (_: Throwable) {
                    // Offline delete
                }
                Result.Success(Unit)
            } catch (e: Throwable) {
                Result.Error(e, "Failed to delete conversation: ${e.message}")
            }
        }
    }
}
