package com.altron.ai.feature.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.altron.ai.core.SafetyGateRequest
import com.altron.ai.feature.theme.AltronColors

/**
 * Tactical Amber (#F59E0B) hard confirmation modal for Tier 2 high-impact actions.
 * Cannot be dismissed by tapping outside — requires explicit DENY or APPROVE.
 */
@Composable
fun TacticalSafetyDialog(
    request: SafetyGateRequest,
    onDeny: () -> Unit,
    onApprove: () -> Unit
) {
    Dialog(
        onDismissRequest = onDeny,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            color = AltronColors.ObsidianAsh,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, AltronColors.TacticalAmber),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Safety Gate",
                        tint = AltronColors.TacticalAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "SAFETY GATE · TIER 2",
                        color = AltronColors.TacticalAmber,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                }

                Text(
                    text = request.summary,
                    color = AltronColors.BoneWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 22.sp
                )

                Surface(
                    color = AltronColors.FlatCharcoal,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AltronColors.HairlineZinc),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "TARGET: ${request.targetAppOrResource}",
                            color = AltronColors.NeutralAsh,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        if (request.parameters.isNotEmpty()) {
                            HorizontalDivider(color = AltronColors.HairlineZinc)
                            request.parameters.forEach { (key, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = key.uppercase(),
                                        color = AltronColors.NeutralAsh,
                                        fontSize = 10.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Text(
                                        text = value,
                                        color = AltronColors.BoneWhite,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDeny,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AltronColors.HairlineZinc)
                    ) {
                        Text(
                            text = "DENY",
                            color = AltronColors.BoneWhite,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Button(
                        onClick = onApprove,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AltronColors.TacticalAmber,
                            contentColor = AltronColors.MatteCarbon
                        )
                    ) {
                        Text(
                            text = "APPROVE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }
    }
}
