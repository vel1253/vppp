package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.ui.NovaTvUiState
import com.example.ui.components.GlassPanel
import com.example.ui.components.TvBadgeChip
import com.example.ui.components.TvFocusableActionButton
import com.example.ui.components.liquidGlass
import com.example.ui.theme.TvCrimsonLive
import com.example.ui.theme.TvCyanPrimary
import com.example.ui.theme.TvTextPrimary
import com.example.ui.theme.TvTextSecondary
import com.example.ui.theme.TvVioletSecondary

@Composable
fun TvGeminiAssistantScreen(
    uiState: NovaTvUiState,
    onInputChange: (String) -> Unit,
    onSendPrompt: (String?) -> Unit,
    onClearChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val quickPrompts = remember {
        listOf(
            "Explain quantum computing in 3 simple bullet points",
            "Give me a quick 15-minute dinner recipe",
            "Tips to optimize Android TV picture & HDR calibration",
            "Fun space trivia for family game night",
            "How to organize smart home routines for evening"
        )
    }

    LaunchedEffect(uiState.aiMessages.size, uiState.aiMessages.lastOrNull()?.text?.length) {
        if (uiState.aiMessages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.aiMessages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 18.dp, end = 20.dp, top = 14.dp, bottom = 14.dp)
            .testTag("tv_gemini_assistant_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Frosted Glass Gemini Banner
        GlassPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            accentColor = TvVioletSecondary,
            glassAlpha = 0.16f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassPanel(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        accentColor = TvCyanPrimary,
                        isSelected = true,
                        cornerRadiusDp = 22.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Gemini AI Assistant",
                            tint = TvCyanPrimary,
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.Center)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Gemini AI TV Assistant",
                                style = MaterialTheme.typography.titleLarge,
                                color = TvTextPrimary
                            )
                            TvBadgeChip(
                                text = "GEMINI",
                                backgroundColor = TvVioletSecondary.copy(alpha = 0.28f),
                                contentColor = Color(0xFFE0D1FF),
                                borderColor = TvVioletSecondary.copy(alpha = 0.7f)
                            )
                        }
                        Text(
                            text = "Ask questions, get daily summaries, recipes, or Android TV tips on your big screen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TvTextSecondary
                        )
                    }
                }

                if (uiState.aiMessages.isNotEmpty()) {
                    TvFocusableActionButton(
                        text = "Clear",
                        icon = Icons.Default.DeleteSweep,
                        onClick = onClearChat,
                        isPrimary = false,
                        testTagName = "ai_clear_chat_button"
                    )
                }
            }
        }

        // General-Purpose Quick Prompt Chips (Zero Movie Suggestions)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(quickPrompts) { prompt ->
                GlassPromptPill(
                    text = prompt,
                    enabled = !uiState.isAiResponding,
                    onClick = { onSendPrompt(prompt) }
                )
            }
        }

        // Frosted Glass Chat Area
        GlassPanel(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            accentColor = TvCyanPrimary,
            glassAlpha = 0.11f
        ) {
            if (uiState.aiMessages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = TvCyanPrimary,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "How can Gemini help on your TV today?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TvTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Select a prompt above or type any question below for instant streaming answers.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TvTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(uiState.aiMessages, key = { it.id }) { msg ->
                        GlassChatBubble(message = msg)
                    }
                }
            }
        }

        // Frosted Glass Input Composer
        GlassPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            accentColor = TvCyanPrimary,
            glassAlpha = 0.16f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = uiState.aiInputQuery,
                    onValueChange = onInputChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gemini_chat_input"),
                    placeholder = {
                        Text(
                            text = "Ask Gemini anything...",
                            color = TvTextSecondary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSendPrompt(null) }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TvCyanPrimary.copy(alpha = 0.85f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                        focusedTextColor = TvTextPrimary,
                        unfocusedTextColor = TvTextPrimary
                    )
                )

                TvFocusableActionButton(
                    text = if (uiState.isAiResponding) "Thinking..." else "Ask Gemini",
                    icon = Icons.AutoMirrored.Filled.Send,
                    onClick = { onSendPrompt(null) },
                    isPrimary = true,
                    accentColor = TvCyanPrimary,
                    testTagName = "gemini_send_button"
                )
            }
        }
    }
}

@Composable
private fun GlassPromptPill(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Box(
        modifier = Modifier
            .liquidGlass(
                shape = RoundedCornerShape(50),
                accentColor = TvVioletSecondary,
                isFocused = isFocused,
                glassAlpha = 0.15f,
                cornerRadiusDp = 50.dp
            )
            .focusable(interactionSource = interactionSource)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("ai_prompt_chip")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = if (isFocused) Color.White else TvCyanPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = TvTextPrimary
            )
        }
    }
}

@Composable
private fun GlassChatBubble(
    message: AiChatMessage
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        GlassPanel(
            modifier = Modifier.widthIn(max = 680.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (message.isUser) 20.dp else 6.dp,
                bottomEnd = if (message.isUser) 6.dp else 20.dp
            ),
            accentColor = when {
                message.isError -> TvCrimsonLive
                message.isUser -> TvCyanPrimary
                else -> TvVioletSecondary
            },
            isSelected = !message.isUser,
            glassAlpha = if (message.isUser) 0.20f else 0.14f
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!message.isUser) {
                        Icon(
                            imageVector = if (message.isError) Icons.Default.ErrorOutline else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (message.isError) TvCrimsonLive else TvCyanPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = if (message.isUser) "You" else if (message.isError) "Gemini Error" else "Gemini AI",
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            message.isError -> TvCrimsonLive
                            message.isUser -> TvCyanPrimary
                            else -> Color(0xFFD8C4FF)
                        },
                        fontWeight = FontWeight.Bold
                    )
                    if (message.isStreaming) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = TvCyanPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (message.text.isEmpty() && message.isStreaming) {
                        "Thinking..."
                    } else {
                        message.text
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = TvTextPrimary
                )
            }
        }
    }
}
