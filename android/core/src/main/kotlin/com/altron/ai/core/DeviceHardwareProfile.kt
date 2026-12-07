package com.altron.ai.core

import android.app.ActivityManager
import android.content.Context
import android.os.Build

/**
 * Inspects Android silicon and RAM at runtime to choose the appropriate local model tier
 * without assuming hardware capacity before benchmarking.
 */
data class DeviceHardwareProfile(
    val manufacturer: String,
    val model: String,
    val soc: String,
    val totalRamGb: Double,
    val availableRamGb: Double,
    val cpuCores: Int,
    val androidVersion: String,
    val recommendedLlmTier: String,
    val idleUnloadSeconds: Int,
    val isOxygenOsTarget: Boolean
) {
    val compactSummary: String
        get() = "$model · ${String.format("%.1f", totalRamGb)} GB RAM · $recommendedLlmTier"

    companion object {
        fun detect(context: Context): DeviceHardwareProfile {
            val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            activityManager?.getMemoryInfo(memInfo)

            val totalGb = memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)
            val availGb = memInfo.availMem.toDouble() / (1024.0 * 1024.0 * 1024.0)
            val socName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Build.SOC_MODEL.ifBlank { Build.HARDWARE }
            } else {
                Build.HARDWARE
            }

            val recommended = when {
                totalGb >= 10.5 -> "Gemma 4 E4B (LiteRT-LM · 12 GB profile)"
                totalGb >= 6.5 -> "Gemma 4 E2B (LiteRT-LM · 8 GB profile)"
                else -> "Lightweight Q4 GGUF (llama.cpp NEON fallback)"
            }

            val isOnePlus = Build.MANUFACTURER.equals("OnePlus", ignoreCase = true)

            return DeviceHardwareProfile(
                manufacturer = Build.MANUFACTURER,
                model = Build.MODEL,
                soc = socName,
                totalRamGb = totalGb,
                availableRamGb = availGb,
                cpuCores = Runtime.getRuntime().availableProcessors(),
                androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
                recommendedLlmTier = recommended,
                idleUnloadSeconds = 120,
                isOxygenOsTarget = isOnePlus
            )
        }
    }
}
