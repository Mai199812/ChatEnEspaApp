package com.nh.chatenespaapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nh.chatenespaapp.data.SpanishResponder
import com.nh.chatenespaapp.model.ChatMessage
import com.nh.chatenespaapp.model.Conversation
import com.nh.chatenespaapp.ui.components.CategoryBadge
import com.nh.chatenespaapp.ui.theme.LocalEditorialPalette
import com.nh.chatenespaapp.ui.theme.PureWhite

@Composable
fun ChatDetailScreen(
    conversation: Conversation?,
    composerDraft: String,
    isPartnerTyping: Boolean,
    autoShowTranslations: Boolean,
    quickReplies: List<String>,
    onDraftChange: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onTogglePin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorialPalette.current

    if (conversation == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(palette.background),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Conversación no encontrada",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary
            )
        }
        return
    }

    val listState = rememberLazyListState()
    LaunchedEffect(conversation.messages.size, isPartnerTyping) {
        val total = conversation.messages.size + if (isPartnerTyping) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    val effectiveQuickReplies = quickReplies.ifEmpty {
        SpanishResponder.defaultQuickReplies(conversation.category)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .imePadding()
    ) {
        Surface(
            color = palette.cardSurface,
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, palette.hairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Volver",
                        tint = palette.textPrimary
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${conversation.partnerName} · ${conversation.partnerRole}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        CategoryBadge(
                            label = conversation.level.label,
                            backgroundColor = palette.navPill,
                            textColor = palette.terracotta
                        )
                    }
                }
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Fijar",
                        tint = if (conversation.isPinned) palette.terracotta else palette.textSecondary
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(conversation.messages, key = { it.id }) { msg ->
                MessageBubble(
                    message = msg,
                    autoShowTranslation = autoShowTranslations
                )
            }
            if (isPartnerTyping) {
                item {
                    TypingIndicatorBubble(partnerName = conversation.partnerName)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(effectiveQuickReplies) { suggestion ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = palette.cardSurface,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onSendMessage(suggestion) }
                ) {
                    Text(
                        text = suggestion,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.forestTealStart,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Surface(
            color = palette.cardSurface,
            border = BorderStroke(1.dp, palette.hairline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = composerDraft,
                    onValueChange = onDraftChange,
                    placeholder = { Text("Escribe en español...") },
                    maxLines = 4,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.background,
                        unfocusedContainerColor = palette.background,
                        focusedBorderColor = palette.forestTealStart,
                        unfocusedBorderColor = palette.hairline
                    ),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSendMessage(composerDraft) },
                    enabled = composerDraft.isNotBlank(),
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            if (composerDraft.isNotBlank()) palette.terracotta
                            else palette.hairline
                        )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Enviar",
                        tint = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatMessage,
    autoShowTranslation: Boolean
) {
    val palette = LocalEditorialPalette.current
    var showDetails by remember(message.id, autoShowTranslation) {
        mutableStateOf(autoShowTranslation)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.senderIsUser) Arrangement.End else Arrangement.Start
    ) {
        if (message.senderIsUser) {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp),
                color = palette.forestTealStart,
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.hairline),
                shadowElevation = if (palette.isDark) 1.dp else 2.dp,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textPrimary
                    )
                    if (message.translation.isNotBlank() || message.grammarTip.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showDetails = !showDetails }
                                .padding(vertical = 2.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                tint = palette.terracotta,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (showDetails) "Ocultar traducción" else "Ver traducción y nota",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.terracotta
                            )
                        }

                        androidx.compose.animation.AnimatedVisibility(visible = showDetails) {
                            Column(
                                modifier = Modifier
                                    .padding(top = 6.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.background)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (message.translation.isNotBlank()) {
                                    Text(
                                        text = message.translation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textSecondary
                                    )
                                }
                                if (message.grammarTip.isNotBlank()) {
                                    Text(
                                        text = "Nota: ${message.grammarTip}",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = palette.forestTealStart
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingIndicatorBubble(partnerName: String) {
    val palette = LocalEditorialPalette.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.hairline)
    ) {
        Text(
            text = "$partnerName está escribiendo...",
            style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
            color = palette.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
