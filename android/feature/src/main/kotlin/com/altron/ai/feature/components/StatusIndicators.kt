package com.altron.ai.feature.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altron.ai.core.AgentState
import com.altron.ai.core.LanguageMode
import com.altron.ai.feature.theme.AltronColors

/**
 * Minimalist pill badges for LOCAL residency, MR · HI · EN language mode, and live mic state.
 */
@Composable
fun StatusIndicators(
    state: AgentState,
    languageMode: LanguageMode,
    onCycleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LOCAL offline residency pill
        Surface(
            color = AltronColors.FlatCharcoal,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, AltronColors.HairlineZinc)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(AltronColors.VerifiedEmerald)
                )
                Text(
                    text = "LOCAL",
                    color = AltronColors.BoneWhite,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp
                )
            }
        }

        // Interactive MR · HI · EN trilingual indicator
        Surface(
            color = AltronColors.FlatCharcoal,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, AltronColors.HairlineZinc),
            modifier = Modifier.clickable(onClick = onCycleLanguage)
        ) {
            Text(
                text = languageMode.code,
                color = AltronColors.NeutralAsh,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.1.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        // Active state badge
        val dotColor = Color(state.accentHex)
        Surface(
            color = AltronColors.FlatCharcoal,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, AltronColors.HairlineZinc)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = state.label,
                    color = if (state == AgentState.SAFETY_GATE) AltronColors.TacticalAmber else AltronColors.NeutralAsh,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.1.sp
                )
            }
        }
    }
}
