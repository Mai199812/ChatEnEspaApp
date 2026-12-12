package com.nh.chatenespaapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nh.chatenespaapp.model.ChatPartnerTemplate
import com.nh.chatenespaapp.model.Conversation
import com.nh.chatenespaapp.ui.components.CategoryBadge
import com.nh.chatenespaapp.ui.components.EditorialCard
import com.nh.chatenespaapp.ui.components.PastelIconTile
import com.nh.chatenespaapp.ui.components.categoryIcon
import com.nh.chatenespaapp.ui.components.categoryIconTint
import com.nh.chatenespaapp.ui.components.categoryTileBg
import com.nh.chatenespaapp.ui.theme.LocalEditorialPalette
import com.nh.chatenespaapp.ui.theme.PureWhite
import com.nh.chatenespaapp.viewmodel.ChatUiState

@Composable
fun HomeScreen(
    uiState: ChatUiState,
    onOpenConversation: (String) -> Unit,
    onStartTemplate: (ChatPartnerTemplate) -> Unit,
    onSeeAllChats: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorialPalette.current
    val recentConversations = uiState.conversations.take(4)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Chat En Espa",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.terracotta
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "¡Hola, ${uiState.preferences.userName}!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = palette.textPrimary
                )
            }
        }

        item {
            HeroSummaryCard(
                conversationCount = uiState.conversations.size,
                totalMessagesSent = uiState.preferences.totalMessagesSent,
                levelLabel = uiState.preferences.preferredLevel.label,
                onNewChatClick = {
                    val firstTemplate = uiState.templates.firstOrNull()
                    if (firstTemplate != null) {
                        onStartTemplate(firstTemplate)
                    } else {
                        onSeeAllChats()
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Temas para practicar",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Text(
                    text = "${uiState.templates.size} salas",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.templates, key = { it.id }) { template ->
                    TemplateQuickCard(
                        template = template,
                        onClick = { onStartTemplate(template) }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Conversaciones recientes",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary
                )
                Button(
                    onClick = onSeeAllChats,
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.terracotta),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Ver todas",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        items(recentConversations, key = { it.id }) { conversation ->
            RecentConversationCard(
                conversation = conversation,
                onClick = { onOpenConversation(conversation.id) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeroSummaryCard(
    conversationCount: Int,
    totalMessagesSent: Int,
    levelLabel: String,
    onNewChatClick: () -> Unit
) {
    val palette = LocalEditorialPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.forestTealStart, palette.forestTealEnd)
                )
            )
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "¿Listo para conversar en español?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = "Practica diálogos reales con traducciones y notas gramaticales al instante.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.86f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeroStatPill(
                    value = conversationCount.toString(),
                    label = "Chats",
                    modifier = Modifier.weight(1f)
                )
                HeroStatPill(
                    value = totalMessagesSent.toString(),
                    label = "Enviados",
                    modifier = Modifier.weight(1f)
                )
                HeroStatPill(
                    value = levelLabel,
                    label = "Nivel",
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = onNewChatClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.terracotta,
                    contentColor = PureWhite
                ),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddComment,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Iniciar nuevo chat",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PureWhite.copy(alpha = 0.8f),
            maxLines = 1
        )
    }
}

@Composable
private fun TemplateQuickCard(
    template: ChatPartnerTemplate,
    onClick: () -> Unit
) {
    val palette = LocalEditorialPalette.current
    EditorialCard(
        modifier = Modifier.width(176.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PastelIconTile(
                icon = categoryIcon(template.category),
                tint = categoryIconTint(template.category, palette.isDark),
                backgroundColor = categoryTileBg(template.category, palette.isDark)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${template.partnerName} · ${template.partnerRole}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentConversationCard(
    conversation: Conversation,
    onClick: () -> Unit
) {
    val palette = LocalEditorialPalette.current
    EditorialCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PastelIconTile(
                icon = categoryIcon(conversation.category),
                tint = categoryIconTint(conversation.category, palette.isDark),
                backgroundColor = categoryTileBg(conversation.category, palette.isDark)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = conversation.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (conversation.isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Fijado",
                            tint = palette.terracotta,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = conversation.lastMessagePreview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryBadge(
                        label = conversation.category.label,
                        backgroundColor = categoryTileBg(conversation.category, palette.isDark),
                        textColor = categoryIconTint(conversation.category, palette.isDark)
                    )
                    CategoryBadge(
                        label = conversation.level.label,
                        backgroundColor = palette.navPill,
                        textColor = palette.terracotta
                    )
                }
            }
        }
    }
}
