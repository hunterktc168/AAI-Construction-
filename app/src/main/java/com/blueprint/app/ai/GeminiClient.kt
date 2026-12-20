package com.blueprint.app.ai

data class IntakeMessage(
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
)

interface GeminiClient {
    suspend fun sendMessage(history: List<IntakeMessage>, prompt: String): Result<String>
}
