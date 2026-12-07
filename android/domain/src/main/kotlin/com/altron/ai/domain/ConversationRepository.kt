package com.altron.ai.domain

import kotlinx.coroutines.flow.StateFlow

interface ConversationRepository {
    val messages: StateFlow<List<ChatMessage>>
    val auditLogs: StateFlow<List<AuditLogEntry>>
    suspend fun saveMessage(message: ChatMessage)
    suspend fun saveAuditLog(entry: AuditLogEntry)
    suspend fun saveQuickNote(content: String)
    suspend fun clearConversationHistory()
}
