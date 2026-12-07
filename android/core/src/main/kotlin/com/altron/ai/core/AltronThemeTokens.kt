package com.altron.ai.core

/**
 * Authoritative Noir & Surgical Crimson design tokens mirroring shared-schemas/theme.json.
 * Discipline: 90% Matte Carbon, 8% Bone White, 2% Surgical Crimson.
 */
object AltronThemeTokens {
    // Surfaces
    const val CANVAS: Long = 0xFF09090B
    const val ELEVATED: Long = 0xFF121215
    const val MODAL: Long = 0xFF1B1B1F
    const val BORDER_HAIRLINE: Long = 0xFF27272A
    const val AMOLED_VOICE_BG: Long = 0xFF000000

    // Brand
    const val PRIMARY_ACCENT: Long = 0xFFE11D48   // Surgical Crimson
    const val SECONDARY_ACCENT: Long = 0xFFFB7185 // Soft Coral-Red
    const val TEXT_PRIMARY: Long = 0xFFF4F4F5     // Soft Bone White
    const val TEXT_MUTED: Long = 0xFF8E8E93       // Neutral Ash

    // Live Agent States
    const val STATE_OFF: Long = 0xFF52525B         // Dim Zinc
    const val STATE_STANDBY: Long = 0xFFE11D48     // Crimson Core
    const val STATE_LISTENING: Long = 0xFFF4F4F5   // Bone White
    const val STATE_THINKING: Long = 0xFFE11D48    // Surgical Crimson
    const val STATE_SPEAKING: Long = 0xFFFB7185    // Soft Coral-Red
    const val STATE_VERIFIED: Long = 0xFF10B981    // Verified Emerald
    const val STATE_SAFETY_GATE: Long = 0xFFF59E0B // Tactical Amber
}
