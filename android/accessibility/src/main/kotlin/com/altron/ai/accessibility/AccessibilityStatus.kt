package com.altron.ai.accessibility

/**
 * Phase 5 Android Autonomous Hands scaffolding.
 * AccessibilityService remains strictly optional, user-enabled, and inactive in Phase 1.
 */
data class AccessibilityCapabilityState(
    val isEnabledByUser: Boolean = false,
    val statusNote: String = "Phase 5 module — disabled by default until explicitly enabled in Android Settings."
)
