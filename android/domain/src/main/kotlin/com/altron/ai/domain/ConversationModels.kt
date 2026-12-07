package com.altron.ai.domain

import com.altron.ai.core.ExecutionPath
import com.altron.ai.core.PermissionTier
import kotlinx.serialization.Serializable
import java.util.UUID

enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val executionPath: ExecutionPath = ExecutionPath.FAST_PATH,
    val latencyMs: Long = 0L,
    val timestampMs: Long = System.currentTimeMillis()
)

data class AuditLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val actionName: String,
    val summary: String,
    val tier: PermissionTier,
    val status: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Serializable
data class WorkflowStep(
    val action: String,
    val params: Map<String, String>
)

@Serializable
data class WorkflowRecipe(
    val skillId: String,
    val triggerPhrases: List<String>,
    val platform: String = "android_arm64",
    val permissionTier: String = "auto_approved",
    val steps: List<WorkflowStep>,
    val verifiedRuns: Int = 0
)
