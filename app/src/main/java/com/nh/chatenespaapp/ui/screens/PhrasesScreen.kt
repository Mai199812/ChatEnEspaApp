package com.nh.chatenespaapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.nh.chatenespaapp.model.ChatCategory
import com.nh.chatenespaapp.model.SpanishPhrase
import com.nh.chatenespaapp.ui.components.CategoryBadge
import com.nh.chatenespaapp.ui.components.EditorialCard
import com.nh.chatenespaapp.ui.components.categoryIconTint
import com.nh.chatenespaapp.ui.components.categoryTileBg
import com.nh.chatenespaapp.ui.theme.LocalEditorialPalette
import com.nh.chatenespaapp.viewmodel.ChatUiState

@Composable
fun PhrasesScreen(
    uiState: ChatUiState,
    onToggleFavorite: (String) -> Unit,
    onUsePhraseInChat: (SpanishPhrase) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorialPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ChatCategory?>(null) }
    var onlyFavorites by remember { mutableStateOf(false) }

    val filteredPhrases = remember(uiState.phrases, searchQuery, selectedCategory, onlyFavorites) {
        uiState.phrases.filter { phrase ->
            val matchesQuery = searchQuery.isBlank() ||
                phrase.spanish.contains(searchQuery, ignoreCase = true) ||
                phrase.english.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == null || phrase.category == selectedCategory
            val matchesFav = !onlyFavorites || phrase.isFavorite
            matchesQuery && matchesCategory && matchesFav
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Frases esenciales",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.textPrimary
            )
            Text(
                text = "Expresiones útiles para usar directamente en tus chats",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Buscar en español o inglés...") },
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
                    selected = selectedCategory == null && !onlyFavorites,
                    onClick = {
                        selectedCategory = null
                        onlyFavorites = false
                    },
                    label = { Text("Todas") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.navPill,
                        selectedLabelColor = palette.terracotta
                    )
                )
            }
            item {
                FilterChip(
                    selected = onlyFavorites,
                    onClick = { onlyFavorites = !onlyFavorites },
                    label = { Text("Favoritas") },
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

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredPhrases, key = { it.id }) { phrase ->
                PhraseCard(
                    phrase = phrase,
                    onToggleFavorite = { onToggleFavorite(phrase.id) },
                    onUseInChat = { onUsePhraseInChat(phrase) }
                )
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun PhraseCard(
    phrase: SpanishPhrase,
    onToggleFavorite: () -> Unit,
    onUseInChat: () -> Unit
) {
    val palette = LocalEditorialPalette.current
    EditorialCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = phrase.spanish,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (phrase.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorita",
                        tint = if (phrase.isFavorite) palette.terracotta else palette.textSecondary
                    )
                }
            }

            Text(
                text = phrase.english,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )

            Text(
                text = phrase.note,
                style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                color = palette.forestTealStart
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CategoryBadge(
                        label = phrase.category.label,
                        backgroundColor = categoryTileBg(phrase.category, palette.isDark),
                        textColor = categoryIconTint(phrase.category, palette.isDark)
                    )
                    CategoryBadge(
                        label = phrase.level.label,
                        backgroundColor = palette.navPill,
                        textColor = palette.terracotta
                    )
                }

                TextButton(
                    onClick = onUseInChat,
                    colors = ButtonDefaults.textButtonColors(contentColor = palette.terracotta),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChatBubbleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Usar en chat",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
