package com.nh.chatenespaapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nh.chatenespaapp.model.ChatCategory
import com.nh.chatenespaapp.model.ChatPartnerTemplate
import com.nh.chatenespaapp.model.Conversation
import com.nh.chatenespaapp.model.SpanishLevel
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
fun ChatsScreen(
    uiState: ChatUiState,
    onOpenConversation: (String) -> Unit,
    onCreateConversation: (ChatPartnerTemplate, String, SpanishLevel) -> Unit,
    onTogglePin: (String) -> Unit,
    onDeleteConversation: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorialPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ChatCategory?>(null) }
    var onlyPinned by remember { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filteredConversations = remember(uiState.conversations, searchQuery, selectedCategory, onlyPinned) {
        uiState.conversations.filter { conv ->
            val matchesQuery = searchQuery.isBlank() ||
                conv.title.contains(searchQuery, ignoreCase = true) ||
                conv.partnerName.contains(searchQuery, ignoreCase = true) ||
                conv.lastMessagePreview.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || conv.category == selectedCategory
            val matchesPin = !onlyPinned || conv.isPinned
            matchesQuery && matchesCategory && matchesPin
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Conversaciones",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "${uiState.conversations.size} salas activas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
            Button(
                onClick = { showCreateDialog = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.terracotta,
                    contentColor = PureWhite
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Nuevo", style = MaterialTheme.typography.labelLarge)
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar conversaciones o temas...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.textSecondary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.cardSurface,
                unfocusedContainerColor = palette.cardSurface,
                focusedBorderColor = palette.forestTealStart,
                unfocusedBorderColor = palette.hairline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null && !onlyPinned,
                    onClick = {
                        selectedCategory = null
                        onlyPinned = false
                    },
                    label = { Text("Todos") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.navPill,
                        selectedLabelColor = palette.terracotta
                    )
                )
            }
            item {
                FilterChip(
                    selected = onlyPinned,
                    onClick = { onlyPinned = !onlyPinned },
                    label = { Text("Fijados") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.navPill,
                        selectedLabelColor = palette.terracotta
                    )
                )
            }
            items(ChatCategory.entries) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = {
                        selectedCategory = if (selectedCategory == category) null else category
                    },
                    label = { Text(category.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.navPill,
                        selectedLabelColor = palette.terracotta
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredConversations.isEmpty()) {
            EditorialCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "No hay conversaciones que coincidan",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Prueba otra búsqueda o crea una nueva sala en español.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredConversations, key = { it.id }) { conversation ->
                    ConversationListItem(
                        conversation = conversation,
                        onClick = { onOpenConversation(conversation.id) },
                        onTogglePin = { onTogglePin(conversation.id) },
                        onDelete = { onDeleteConversation(conversation.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }

    if (showCreateDialog && uiState.templates.isNotEmpty()) {
        NewConversationDialog(
            templates = uiState.templates,
            defaultLevel = uiState.preferences.preferredLevel,
            onDismiss = { showCreateDialog = false },
            onCreate = { template, title, level ->
                showCreateDialog = false
                onCreateConversation(template, title, level)
            }
        )
    }
}

@Composable
private fun ConversationListItem(
    conversation: Conversation,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit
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
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                Text(
                    text = conversation.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${conversation.partnerName} · ${conversation.partnerRole}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.terracotta,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = conversation.lastMessagePreview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryBadge(
                        label = conversation.level.label,
                        backgroundColor = palette.navPill,
                        textColor = palette.terracotta
                    )
                    CategoryBadge(
                        label = "${conversation.messages.size} msgs",
                        backgroundColor = categoryTileBg(conversation.category, palette.isDark),
                        textColor = categoryIconTint(conversation.category, palette.isDark)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = "Fijar",
                        tint = if (conversation.isPinned) palette.terracotta else palette.textSecondary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar",
                        tint = palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun NewConversationDialog(
    templates: List<ChatPartnerTemplate>,
    defaultLevel: SpanishLevel,
    onDismiss: () -> Unit,
    onCreate: (ChatPartnerTemplate, String, SpanishLevel) -> Unit
) {
    val palette = LocalEditorialPalette.current
    var selectedTemplate by remember { mutableStateOf(templates.first()) }
    var customTitle by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf(defaultLevel) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.cardSurface,
        title = {
            Text(
                text = "Nuevo chat en español",
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text("Título (opcional)") },
                    placeholder = { Text(selectedTemplate.title) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Elige un compañero:",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    templates.forEach { tpl ->
                        val selected = tpl.id == selectedTemplate.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) palette.navPill else palette.background)
                                .clickable { selectedTemplate = tpl }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = tpl.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${tpl.partnerName} · ${tpl.category.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                }
                Text(
                    text = "Nivel:",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpanishLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text(lvl.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(selectedTemplate, customTitle, selectedLevel) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.terracotta,
                    contentColor = PureWhite
                )
            ) {
                Text("Crear chat")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = palette.textSecondary)
            }
        }
    )
}
