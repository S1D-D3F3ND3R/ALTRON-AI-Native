package com.altron.ai.feature.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.altron.ai.agent.AltronOrchestrator
import com.altron.ai.core.AgentState
import com.altron.ai.core.LanguageMode
import com.altron.ai.core.SafetyGateDecision
import com.altron.ai.domain.AuditLogEntry
import com.altron.ai.domain.ChatMessage
import com.altron.ai.domain.MessageRole
import com.altron.ai.feature.components.ConversationComposer
import com.altron.ai.feature.components.DeltaAEmblem
import com.altron.ai.feature.components.OpticalCore
import com.altron.ai.feature.components.StatusIndicators
import com.altron.ai.feature.components.TacticalSafetyDialog
import com.altron.ai.feature.components.VoiceWaveform
import com.altron.ai.feature.theme.AltronColors

/**
 * Calm, minimalist Noir & Surgical Crimson main experience for A.L.T.R.O.N. (AL).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AltronMainScreen(
    orchestrator: AltronOrchestrator,
    onToggleBackgroundService: (Boolean) -> Unit,
    onTriggerOneShotVoice: () -> Unit
) {
    val agentState by orchestrator.stateController.state.collectAsStateWithLifecycle()
    val audioLevel by orchestrator.stateController.audioLevel.collectAsStateWithLifecycle()
    val languageMode by orchestrator.stateController.activeLanguage.collectAsStateWithLifecycle()
    val backgroundOn by orchestrator.stateController.backgroundListeningEnabled.collectAsStateWithLifecycle()
    val safetyGate by orchestrator.stateController.pendingSafetyGate.collectAsStateWithLifecycle()
    val messages by orchestrator.repository.messages.collectAsStateWithLifecycle()
    val auditLogs by orchestrator.repository.auditLogs.collectAsStateWithLifecycle()
    val voiceRepliesOn by orchestrator.voiceRepliesEnabled.collectAsStateWithLifecycle()

    var inputText by remember { mutableStateOf("") }
    var amoledMode by remember { mutableStateOf(false) }
    var showControlSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    if (amoledMode) {
        AmoledHandsFreeOverlay(
            state = agentState,
            audioLevel = audioLevel,
            lastResponse = messages.lastOrNull { it.role == MessageRole.ASSISTANT }?.content,
            onCoreTap = {
                if (agentState == AgentState.SPEAKING) {
                    orchestrator.interruptSpeech(resumeListening = true)
                } else {
                    onTriggerOneShotVoice()
                }
            },
            onExit = { amoledMode = false }
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AltronColors.MatteCarbon)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            // Minimalist Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DeltaAEmblem(size = 28.dp)
                    Column {
                        Text(
                            text = "A.L.T.R.O.N.",
                            color = AltronColors.BoneWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.sp
                        )
                        Text(
                            text = "PHASE 1 · STANDALONE",
                            color = AltronColors.NeutralAsh,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.4.sp
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = { amoledMode = true }) {
                        Icon(
                            imageVector = Icons.Rounded.DarkMode,
                            contentDescription = "AMOLED hands-free mode",
                            tint = AltronColors.NeutralAsh,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { showControlSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Controls & Diagnostics",
                            tint = AltronColors.NeutralAsh,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Serene Optical Core Stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OpticalCore(
                    state = agentState,
                    audioLevel = audioLevel,
                    onTap = {
                        when (agentState) {
                            AgentState.SPEAKING -> orchestrator.interruptSpeech(resumeListening = true)
                            AgentState.OFF -> onToggleBackgroundService(true)
                            else -> onTriggerOneShotVoice()
                        }
                    },
                    size = if (messages.isEmpty()) 188.dp else 132.dp
                )

                StatusIndicators(
                    state = agentState,
                    languageMode = languageMode,
                    onCycleLanguage = {
                        val all = LanguageMode.entries
                        val next = all[(all.indexOf(languageMode) + 1) % all.size]
                        orchestrator.stateController.setLanguageMode(next)
                    }
                )

                VoiceWaveform(
                    state = agentState,
                    audioLevel = audioLevel,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Minimalist Conversation Stream
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Local-first. Ready on device.",
                            color = AltronColors.NeutralAsh,
                            fontSize = 13.sp
                        )
                        QuickCommandChips(
                            onSelect = { orchestrator.submitUserInput(it) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        MinimalMessageItem(msg)
                    }
                }
            }

            // Floating Pill Composer
            ConversationComposer(
                text = inputText,
                onTextChange = { inputText = it },
                onSend = {
                    val toSend = inputText
                    inputText = ""
                    orchestrator.submitUserInput(toSend)
                },
                onMicClick = {
                    if (agentState == AgentState.SPEAKING) {
                        orchestrator.interruptSpeech(resumeListening = false)
                    } else {
                        onTriggerOneShotVoice()
                    }
                },
                agentState = agentState,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp)
            )
        }
    }

    // Hard-pause Tactical Amber Safety Gate Modal
    safetyGate?.let { activeRequest ->
        TacticalSafetyDialog(
            request = activeRequest,
            onDeny = { orchestrator.handleSafetyGateDecision(SafetyGateDecision.DENIED) },
            onApprove = { orchestrator.handleSafetyGateDecision(SafetyGateDecision.APPROVED) }
        )
    }

    // Minimalist Slide-Up Controls, Privacy & Hardware Sheet
    if (showControlSheet) {
        ModalBottomSheet(
            onDismissRequest = { showControlSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = AltronColors.ObsidianAsh,
            contentColor = AltronColors.BoneWhite
        ) {
            ControlAndPrivacySheet(
                backgroundListeningOn = backgroundOn,
                voiceRepliesOn = voiceRepliesOn,
                hardwareSummary = orchestrator.hardwareProfile.compactSummary,
                soc = orchestrator.hardwareProfile.soc,
                isOxygenOs = orchestrator.hardwareProfile.isOxygenOsTarget,
                auditLogs = auditLogs,
                onToggleBackground = onToggleBackgroundService,
                onToggleVoiceReplies = { orchestrator.setVoiceRepliesEnabled(it) },
                onClearHistory = {
                    orchestrator.clearHistory()
                    showControlSheet = false
                },
                onTestSafetyGate = {
                    showControlSheet = false
                    orchestrator.submitUserInput("Delete 14 temp files in Downloads")
                }
            )
        }
    }
}

@Composable
private fun QuickCommandChips(onSelect: (String) -> Unit) {
    val samples = listOf(
        "Set timer 2 min",
        "Volume 60%",
        "Hardware status",
        "Write email to manager about deployment",
        "Delete temp files"
    )
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items(samples) { chip ->
            Surface(
                color = AltronColors.FlatCharcoal,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AltronColors.HairlineZinc),
                modifier = Modifier.clickable { onSelect(chip) }
            ) {
                Text(
                    text = chip,
                    color = AltronColors.NeutralAsh,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun MinimalMessageItem(message: ChatMessage) {
    val isUser = message.role == MessageRole.USER
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isUser) AltronColors.ObsidianAsh else AltronColors.FlatCharcoal,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AltronColors.HairlineZinc),
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = message.content,
                    color = AltronColors.BoneWhite,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
                if (!isUser) {
                    Text(
                        text = "${message.executionPath.tag} · ${message.latencyMs}ms",
                        color = AltronColors.NeutralAsh,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlAndPrivacySheet(
    backgroundListeningOn: Boolean,
    voiceRepliesOn: Boolean,
    hardwareSummary: String,
    soc: String,
    isOxygenOs: Boolean,
    auditLogs: List<AuditLogEntry>,
    onToggleBackground: (Boolean) -> Unit,
    onToggleVoiceReplies: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onTestSafetyGate: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "SYSTEM CONTROLS & PRIVACY",
            color = AltronColors.NeutralAsh,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.6.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Background Standby Service", color = AltronColors.BoneWhite, fontSize = 14.sp)
                Text("Foreground mic service · instant kill switch", color = AltronColors.NeutralAsh, fontSize = 12.sp)
            }
            Switch(
                checked = backgroundListeningOn,
                onCheckedChange = onToggleBackground,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = AltronColors.SurgicalCrimson,
                    checkedThumbColor = AltronColors.BoneWhite
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Local Voice Output (Indian TTS)", color = AltronColors.BoneWhite, fontSize = 14.sp)
                Text("Tap Optical Core anytime for barge-in stop", color = AltronColors.NeutralAsh, fontSize = 12.sp)
            }
            Switch(
                checked = voiceRepliesOn,
                onCheckedChange = onToggleVoiceReplies,
                colors = SwitchDefaults.colors(
                    checkedTrackColor = AltronColors.SurgicalCrimson,
                    checkedThumbColor = AltronColors.BoneWhite
                )
            )
        }

        HorizontalDivider(color = AltronColors.HairlineZinc)

        // Hardware Profile & Residency Card
        Surface(
            color = AltronColors.FlatCharcoal,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, AltronColors.HairlineZinc),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("HARDWARE & DATA RESIDENCY", color = AltronColors.NeutralAsh, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                Text(hardwareSummary, color = AltronColors.BoneWhite, fontSize = 13.sp)
                Text("SoC: $soc · Network permission: NONE (100% offline)", color = AltronColors.NeutralAsh, fontSize = 11.sp)
                if (isOxygenOs) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "OxygenOS 15 Tip: Enable Unrestricted Battery & Auto-launch in App Info for uninterrupted standby.",
                        color = AltronColors.SoftCoralRed,
                        fontSize = 11.sp
                    )
                }
            }
        }

        if (auditLogs.isNotEmpty()) {
            Text(
                text = "RECENT LOCAL AUDIT (${auditLogs.size})",
                color = AltronColors.NeutralAsh,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
            auditLogs.take(3).forEach { entry ->
                Text(
                    text = "• [${entry.status}] ${entry.actionName}: ${entry.summary}",
                    color = AltronColors.NeutralAsh,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = onTestSafetyGate) {
                Text("Test Safety Gate", color = AltronColors.TacticalAmber, fontSize = 12.sp)
            }
            TextButton(onClick = onClearHistory) {
                Text("Clear Local History", color = AltronColors.SoftCoralRed, fontSize = 12.sp)
            }
        }
    }
}
