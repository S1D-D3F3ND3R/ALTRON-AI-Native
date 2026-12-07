package com.altron.ai.feature.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.altron.ai.feature.theme.AltronColors

/**
 * Official angular notched Delta-A emblem enclosing the crimson sensor core.
 */
@Composable
fun DeltaAEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    strokeColor: Color = AltronColors.BoneWhite,
    coreColor: Color = AltronColors.SurgicalCrimson,
    showCoreGlow: Boolean = true
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokePx = w * 0.085f

        val deltaPath = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.86f, h * 0.86f)
            lineTo(w * 0.50f, h * 0.70f)
            lineTo(w * 0.14f, h * 0.86f)
            close()
        }

        drawPath(
            path = deltaPath,
            color = strokeColor,
            style = Stroke(width = strokePx, cap = StrokeCap.Butt, join = StrokeJoin.Miter)
        )

        // Signature tactical upper-right slash notch
        drawLine(
            color = strokeColor,
            start = Offset(w * 0.71f, h * 0.36f),
            end = Offset(w * 0.82f, h * 0.21f),
            strokeWidth = strokePx * 0.85f,
            cap = StrokeCap.Butt
        )

        val coreCenter = Offset(w * 0.50f, h * 0.54f)
        if (showCoreGlow) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(coreColor.copy(alpha = 0.55f), Color.Transparent),
                    center = coreCenter,
                    radius = w * 0.22f
                ),
                radius = w * 0.22f,
                center = coreCenter
            )
        }
        drawCircle(
            color = coreColor,
            radius = w * 0.085f,
            center = coreCenter
        )
    }
}
