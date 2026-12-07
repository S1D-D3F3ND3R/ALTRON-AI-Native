package com.altron.ai.core

import java.util.UUID

/**
 * Immutable payload displayed by TacticalSafetyDialog whenever a Tier 2 action
 * pauses execution for explicit human approval.
 */
data class SafetyGateRequest(
    val id: String = UUID.randomUUID().toString(),
    val actionName: String,
    val summary: String,
    val targetAppOrResource: String,
    val parameters: Map<String, String>,
    val tier: PermissionTier = PermissionTier.TIER_2_HIGH_IMPACT,
    val timestampMs: Long = System.currentTimeMillis()
)

enum class SafetyGateDecision {
    APPROVED,
    DENIED
}
