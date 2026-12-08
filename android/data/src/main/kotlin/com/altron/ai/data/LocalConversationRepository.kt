package com.altron.ai.data

import android.content.ContentValues
import android.content.Context
import com.altron.ai.core.ExecutionPath
import com.altron.ai.core.PermissionTier
import com.altron.ai.domain.AuditLogEntry
import com.altron.ai.domain.ChatMessage
import com.altron.ai.domain.ConversationRepository
import com.altron.ai.domain.MessageRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class LocalConversationRepository(context: Context) : ConversationRepository {

    private val dbHelper = AltronDatabaseHelper(context)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    override val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLogEntry>>(emptyList())
    override val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    init {
        refreshSync()
    }

    override suspend fun saveMessage(message: ChatMessage) {
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put("id", message.id)
                put("role", message.role.name)
                put("content", message.content)
                put("execution_path", message.executionPath.name)
                put("latency_ms", message.latencyMs)
                put("timestamp_ms", message.timestampMs)
            }
            dbHelper.writableDatabase.insert("messages", null, values)
            refreshSync()
        }
    }

    override suspend fun saveAuditLog(entry: AuditLogEntry) {
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put("id", entry.id)
                put("action_name", entry.actionName)
                put("summary", entry.summary)
                put("permission_tier", entry.tier.name)
                put("status", entry.status)
                put("timestamp_ms", entry.timestampMs)
            }
            dbHelper.writableDatabase.insert("audit_logs", null, values)
            refreshSync()
        }
    }

    override suspend fun saveQuickNote(content: String) {
        withContext(Dispatchers.IO) {
            val values = ContentValues().apply {
                put("content", content)
                put("timestamp_ms", System.currentTimeMillis())
            }
            dbHelper.writableDatabase.insert("quick_notes", null, values)
        }
    }

    override suspend fun clearConversationHistory() {
        withContext(Dispatchers.IO) {
            dbHelper.writableDatabase.delete("messages", null, null)
            refreshSync()
        }
    }

    private fun refreshSync() {
        val loadedMessages = mutableListOf<ChatMessage>()
        dbHelper.readableDatabase.rawQuery(
            "SELECT id, role, content, execution_path, latency_ms, timestamp_ms FROM messages ORDER BY timestamp_ms ASC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                loadedMessages += ChatMessage(
                    id = cursor.getString(0),
                    role = runCatching { MessageRole.valueOf(cursor.getString(1)) }.getOrDefault(MessageRole.ASSISTANT),
                    content = cursor.getString(2),
                    executionPath = runCatching { ExecutionPath.valueOf(cursor.getString(3)) }.getOrDefault(ExecutionPath.FAST_PATH),
                    latencyMs = cursor.getLong(4),
                    timestampMs = cursor.getLong(5)
                )
            }
        }
        _messages.value = loadedMessages

        val loadedLogs = mutableListOf<AuditLogEntry>()
        dbHelper.readableDatabase.rawQuery(
            "SELECT id, action_name, summary, permission_tier, status, timestamp_ms FROM audit_logs ORDER BY timestamp_ms DESC LIMIT 50",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                loadedLogs += AuditLogEntry(
                    id = cursor.getString(0),
                    actionName = cursor.getString(1),
                    summary = cursor.getString(2),
                    tier = runCatching { PermissionTier.valueOf(cursor.getString(3)) }.getOrDefault(PermissionTier.TIER_0_READ_ONLY),
                    status = cursor.getString(4),
                    timestampMs = cursor.getLong(5)
                )
            }
        }
        _auditLogs.value = loadedLogs
    }
}
