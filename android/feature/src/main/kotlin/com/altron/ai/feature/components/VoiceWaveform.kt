package com.altron.ai.feature.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.altron.ai.core.AgentState
import com.altron.ai.feature.theme.AltronColors
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dual-tone Surgical Crimson & Soft Bone White live voice waveform.
 */
@Composable
fun VoiceWaveform(
    state: AgentState,
    audioLevel: Float,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "altron_waveform")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveform_phase"
    )

    val amplitudeFactor = when (state) {
        AgentState.LISTENING -> 0.65f + (audioLevel * 0.35f)
        AgentState.SPEAKING -> 0.75f
        AgentState.THINKING -> 0.25f
        AgentState.STANDBY -> 0.08f
        AgentState.OFF, AgentState.SAFETY_GATE -> 0.02f
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
    ) {
        val midY = size.height / 2f
        val steps = 64
        val primaryPath = Path()
        val secondaryPath = Path()

        for (i in 0..steps) {
            val t = i.toFloat() / steps
            val x = t * size.width
            val envelope = sin(t * PI).toFloat()
            val y1 = midY + sin(t * 7f * PI + phase).toFloat() * (size.height * 0.42f) * amplitudeFactor * envelope
            val y2 = midY + sin(t * 5f * PI - phase * 1.2f).toFloat() * (size.height * 0.28f) * amplitudeFactor * envelope

            if (i == 0) {
                primaryPath.moveTo(x, y1)
                secondaryPath.moveTo(x, y2)
            } else {
                primaryPath.lineTo(x, y1)
                secondaryPath.lineTo(x, y2)
            }
        }

        drawPath(
            path = secondaryPath,
            color = AltronColors.BoneWhite.copy(alpha = if (state == AgentState.OFF) 0.15f else 0.45f),
            style = Stroke(width = 1.5f, cap = StrokeCap.Round)
        )
        drawPath(
            path = primaryPath,
            color = if (state == AgentState.SAFETY_GATE) {
                AltronColors.TacticalAmber
            } else {
                AltronColors.SurgicalCrimson.copy(alpha = if (state == AgentState.OFF) 0.25f else 0.9f)
            },
            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
        )
    }
}
