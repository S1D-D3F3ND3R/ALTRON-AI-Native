package com.altron.ai.feature.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altron.ai.core.AgentState
import com.altron.ai.feature.components.DeltaAEmblem
import com.altron.ai.feature.components.OpticalCore
import com.altron.ai.feature.components.VoiceWaveform
import com.altron.ai.feature.theme.AltronColors

/**
 * True Black (#000000) full-screen AMOLED Hands-Free Mode tailored for OnePlus Nord CE5.
 */
@Composable
fun AmoledHandsFreeOverlay(
    state: AgentState,
    audioLevel: Float,
    lastResponse: String?,
    onCoreTap: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AltronColors.TrueBlack)
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onExit,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Exit AMOLED hands-free mode",
                tint = AltronColors.NeutralAsh
            )
        }

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            DeltaAEmblem(size = 44.dp)

            OpticalCore(
                state = state,
                audioLevel = audioLevel,
                onTap = onCoreTap,
                size = 212.dp
            )

            VoiceWaveform(
                state = state,
                audioLevel = audioLevel,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Text(
                text = "AL · ${state.label}",
                color = AltronColors.BoneWhite,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.4.sp
            )

            if (!lastResponse.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = lastResponse,
                    color = AltronColors.NeutralAsh,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    maxLines = 3,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
