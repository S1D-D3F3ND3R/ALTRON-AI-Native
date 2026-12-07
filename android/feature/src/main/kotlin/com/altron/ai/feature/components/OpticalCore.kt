package com.altron.ai.feature.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.altron.ai.core.AgentState
import com.altron.ai.feature.theme.AltronColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Central mechanical-optical AI identity for A.L.T.R.O.N. (AL).
 * Genuinely wired to all six AgentState modes with Form + Color redundancy.
 */
@Composable
fun OpticalCore(
    state: AgentState,
    audioLevel: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 184.dp
) {
    val infinite = rememberInfiniteTransition(label = "altron_optical_core")

    val breathe by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val orbitalAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbital"
    )

    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "A.L.T.R.O.N. Optical Core state ${state.label}" }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onTap),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val center = Offset(cx, cy)
            val radius = this.size.minDimension * 0.44f

            when (state) {
                AgentState.OFF -> {
                    // Static matte mechanical ring, dim zinc (#52525B)
                    drawCircle(
                        color = AltronColors.DimZinc.copy(alpha = 0.45f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 3.5f)
                    )
                    drawCircle(
                        color = AltronColors.DimZinc.copy(alpha = 0.25f),
                        radius = radius * 0.78f,
                        center = center,
                        style = Stroke(width = 8f)
                    )
                    drawCircle(
                        color = AltronColors.HairlineZinc,
                        radius = radius * 0.62f,
                        center = center,
                        style = Stroke(width = 1.5f)
                    )
                }

                AgentState.STANDBY -> {
                    // Fine 60-tick calibrated reticle dial + slow-breathing crimson pinpoint dot
                    drawReticleDial(center, radius, AltronColors.NeutralAsh.copy(alpha = 0.45f))
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                AltronColors.SurgicalCrimson.copy(alpha = 0.48f * breathe),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius * 0.36f
                        ),
                        radius = radius * 0.36f,
                        center = center
                    )
                    drawCircle(
                        color = AltronColors.SurgicalCrimson,
                        radius = radius * 0.085f * (0.9f + 0.15f * breathe),
                        center = center
                    )
                }

                AgentState.LISTENING -> {
                    // Open shutter aperture (#F4F4F5) + reactive white & crimson audio bars
                    drawCircle(
                        color = AltronColors.BoneWhite,
                        radius = radius,
                        center = center,
                        style = Stroke(width = 4.5f)
                    )
                    // 6 minimalist aperture blades
                    for (i in 0 until 6) {
                        rotate(degrees = i * 60f + 12f, pivot = center) {
                            drawArc(
                                color = AltronColors.BoneWhite.copy(alpha = 0.85f),
                                startAngle = 0f,
                                sweepAngle = 38f,
                                useCenter = false,
                                topLeft = Offset(cx - radius * 0.86f, cy - radius * 0.86f),
                                size = Size(radius * 1.72f, radius * 1.72f),
                                style = Stroke(width = 6f, cap = StrokeCap.Butt)
                            )
                        }
                    }

                    // Reactive central audio bars
                    val barCount = 7
                    val spacing = radius * 0.16f
                    val startX = cx - ((barCount - 1) * spacing) / 2f
                    val liveBoost = 0.35f + (audioLevel * 0.65f)
                    for (i in 0 until barCount) {
                        val distanceFromMid = kotlin.math.abs(i - 3)
                        val waveFactor = (0.45f + 0.55f * kotlin.math.abs(sin(wavePhase + i * 0.7f))).toFloat()
                        val maxBarHeight = radius * (0.58f - distanceFromMid * 0.11f)
                        val barH = (maxBarHeight * waveFactor * liveBoost).coerceAtLeast(8f)
                        val barColor = if (i == 3 || i == 2 || i == 4) {
                            AltronColors.SurgicalCrimson
                        } else {
                            AltronColors.BoneWhite
                        }
                        drawLine(
                            color = barColor,
                            start = Offset(startX + i * spacing, cy - barH / 2f),
                            end = Offset(startX + i * spacing, cy + barH / 2f),
                            strokeWidth = 5f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                AgentState.THINKING -> {
                    // Concentric rotating crimson orbital arcs around Delta-A mark
                    rotate(degrees = orbitalAngle, pivot = center) {
                        drawArc(
                            color = AltronColors.SurgicalCrimson,
                            startAngle = 0f,
                            sweepAngle = 110f,
                            useCenter = false,
                            topLeft = Offset(cx - radius, cy - radius),
                            size = Size(radius * 2f, radius * 2f),
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = AltronColors.SurgicalCrimson.copy(alpha = 0.45f),
                            startAngle = 180f,
                            sweepAngle = 95f,
                            useCenter = false,
                            topLeft = Offset(cx - radius, cy - radius),
                            size = Size(radius * 2f, radius * 2f),
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                    }
                    rotate(degrees = -orbitalAngle * 1.4f, pivot = center) {
                        val innerR = radius * 0.76f
                        drawArc(
                            color = AltronColors.SoftCoralRed.copy(alpha = 0.8f),
                            startAngle = 45f,
                            sweepAngle = 135f,
                            useCenter = false,
                            topLeft = Offset(cx - innerR, cy - innerR),
                            size = Size(innerR * 2f, innerR * 2f),
                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                        )
                    }
                }

                AgentState.SPEAKING -> {
                    // Calibrated dial enclosing smooth Soft Coral-Red (#FB7185) sine wave
                    drawReticleDial(center, radius, AltronColors.SoftCoralRed.copy(alpha = 0.55f))
                    drawCircle(
                        color = AltronColors.SoftCoralRed.copy(alpha = 0.65f),
                        radius = radius,
                        center = center,
                        style = Stroke(width = 2f)
                    )

                    val wavePath = Path()
                    val halfSpan = radius * 0.76f
                    val steps = 48
                    val amp = radius * (0.28f + 0.14f * breathe)
                    for (i in 0..steps) {
                        val t = i.toFloat() / steps
                        val x = (cx - halfSpan) + (t * halfSpan * 2f)
                        val envelope = sin(t * PI).toFloat()
                        val y = cy + sin(t * 4f * PI + wavePhase).toFloat() * amp * envelope
                        if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                    }
                    drawPath(
                        path = wavePath,
                        color = AltronColors.SoftCoralRed,
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                }

                AgentState.SAFETY_GATE -> {
                    // Segmented Tactical Amber (#F59E0B) lock ring + padlock glyph
                    val segments = 12
                    val gap = 7f
                    val sweep = (360f / segments) - gap
                    for (i in 0 until segments) {
                        drawArc(
                            color = AltronColors.TacticalAmber,
                            startAngle = i * (360f / segments),
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(cx - radius, cy - radius),
                            size = Size(radius * 2f, radius * 2f),
                            style = Stroke(width = 8f, cap = StrokeCap.Butt)
                        )
                    }
                    drawReticleDial(center, radius * 0.76f, AltronColors.TacticalAmber.copy(alpha = 0.5f))

                    // Precision padlock icon inside lock ring
                    val lockW = radius * 0.36f
                    val lockH = radius * 0.30f
                    drawArc(
                        color = AltronColors.TacticalAmber,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - lockW * 0.34f, cy - lockH * 0.95f),
                        size = Size(lockW * 0.68f, lockH * 0.95f),
                        style = Stroke(width = 4f, cap = StrokeCap.Round)
                    )
                    drawRoundRect(
                        color = AltronColors.TacticalAmber,
                        topLeft = Offset(cx - lockW / 2f, cy - lockH * 0.25f),
                        size = Size(lockW, lockH),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 4f)
                    )
                    drawCircle(
                        color = AltronColors.TacticalAmber,
                        radius = 4f,
                        center = Offset(cx, cy + lockH * 0.22f)
                    )
                }
            }
        }

        // In THINKING state, mount the Delta-A emblem cleanly inside the crimson orbital rings
        if (state == AgentState.THINKING) {
            DeltaAEmblem(
                size = size * 0.30f,
                strokeColor = AltronColors.SurgicalCrimson,
                coreColor = AltronColors.SoftCoralRed,
                showCoreGlow = true
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawReticleDial(
    center: Offset,
    radius: Float,
    color: Color
) {
    val ticks = 60
    for (i in 0 until ticks) {
        val angleRad = Math.toRadians(i * (360.0 / ticks))
        val isMajor = i % 5 == 0
        val innerR = radius - if (isMajor) 10f else 5f
        val start = Offset(
            x = center.x + (innerR * cos(angleRad)).toFloat(),
            y = center.y + (innerR * sin(angleRad)).toFloat()
        )
        val end = Offset(
            x = center.x + (radius * cos(angleRad)).toFloat(),
            y = center.y + (radius * sin(angleRad)).toFloat()
        )
        drawLine(
            color = color.copy(alpha = if (isMajor) 0.75f else 0.35f),
            start = start,
            end = end,
            strokeWidth = if (isMajor) 2f else 1f
        )
    }
}
