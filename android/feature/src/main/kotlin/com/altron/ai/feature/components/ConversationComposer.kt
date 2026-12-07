package com.altron.ai.feature.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altron.ai.core.AgentState
import com.altron.ai.feature.theme.AltronColors

/**
 * Ultra-minimal floating pill composer for text commands, one-tap mic, and speech barge-in.
 */
@Composable
fun ConversationComposer(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onMicClick: () -> Unit,
    agentState: AgentState,
    modifier: Modifier = Modifier
) {
    Surface(
        color = AltronColors.FlatCharcoal,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, AltronColors.HairlineZinc),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(
                    color = AltronColors.BoneWhite,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(AltronColors.SurgicalCrimson),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                decorationBox = { innerTextField ->
                    if (text.isEmpty()) {
                        Text(
                            text = "Ask AL in English, Hindi, or Marathi…",
                            color = AltronColors.NeutralAsh,
                            fontSize = 14.sp
                        )
                    }
                    innerTextField()
                }
            )

            if (text.isNotBlank()) {
                IconButton(
                    onClick = onSend,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AltronColors.SurgicalCrimson)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Send",
                        tint = AltronColors.BoneWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                val isInterruptible = agentState == AgentState.SPEAKING || agentState == AgentState.LISTENING
                IconButton(
                    onClick = onMicClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isInterruptible) AltronColors.SoftCoralRed else AltronColors.SurgicalCrimson
                        )
                ) {
                    Icon(
                        imageVector = if (isInterruptible) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = if (isInterruptible) "Stop" else "Voice input",
                        tint = AltronColors.BoneWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
