package com.example.data.repository

import com.example.BuildConfig
import com.example.data.database.ChatDao
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.network.Content
import com.example.data.network.GenerateContentRequest
import com.example.data.network.Part
import com.example.data.network.RetrofitClient
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(private val chatDao: ChatDao) {

    val allSessions: Flow<List<ChatSession>> = chatDao.getAllSessions()

    fun getMessagesForSession(sessionId: String): Flow<List<ChatMessage>> {
        return chatDao.getMessagesForSession(sessionId)
    }

    suspend fun createNewSession(title: String, personaId: String): String {
        val sessionId = UUID.randomUUID().toString()
        val session = ChatSession(
            id = sessionId,
            title = title,
            personaId = personaId
        )
        chatDao.insertSession(session)
        return sessionId
    }

    suspend fun deleteSession(sessionId: String) {
        chatDao.deleteSessionById(sessionId)
    }

    suspend fun updateSessionTitle(sessionId: String, newTitle: String) {
        chatDao.updateSessionTitle(sessionId, newTitle)
    }

    suspend fun updateSession(session: ChatSession) {
        chatDao.updateSession(session)
    }

    suspend fun insertMessage(message: ChatMessage) {
        chatDao.insertMessage(message)
        chatDao.updateSessionLastActive(message.sessionId, message.timestamp)
    }

    suspend fun sendChatToGemini(
        sessionId: String,
        userMessage: String,
        history: List<ChatMessage>,
        systemInstructionText: String
    ): String {
        // 1. Save user's message to DB
        val userMsgObj = ChatMessage(
            sessionId = sessionId,
            role = "user",
            content = userMessage,
            timestamp = System.currentTimeMillis()
        )
        insertMessage(userMsgObj)

        // 2. Build historic contents for API
        val contents = mutableListOf<Content>()
        
        // Add existing conversation history
        for (msg in history) {
            val apiRole = if (msg.role == "model") "model" else "user"
            contents.add(
                Content(
                    parts = listOf(Part(text = msg.content)),
                    role = apiRole
                )
            )
        }

        // Add the current message from user
        contents.add(
            Content(
                parts = listOf(Part(text = userMessage)),
                role = "user"
            )
        )

        // 3. Prepare system instruction Content
        val sysInstruction = Content(
            parts = listOf(Part(text = systemInstructionText))
        )

        // 4. Send request to Retrofit Service
        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = sysInstruction
        )

        val apiKey = BuildConfig.GEMINI_API_KEY
        val modelName = "gemini-3.5-flash"

        try {
            val response = RetrofitClient.service.generateContent(
                model = modelName,
                apiKey = apiKey,
                request = request
            )

            val modelReply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("No text response from Gemini API.")

            // 5. Save model's response to DB
            val modelMsgObj = ChatMessage(
                sessionId = sessionId,
                role = "model",
                content = modelReply,
                timestamp = System.currentTimeMillis()
            )
            insertMessage(modelMsgObj)

            return modelReply
        } catch (e: Exception) {
            throw e
        }
    }
}
