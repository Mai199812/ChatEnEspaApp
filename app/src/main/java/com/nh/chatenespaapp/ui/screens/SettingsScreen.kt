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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nh.chatenespaapp.model.SpanishLevel
import com.nh.chatenespaapp.ui.components.EditorialCard
import com.nh.chatenespaapp.ui.theme.LocalEditorialPalette
import com.nh.chatenespaapp.ui.theme.PastelPeachTile
import com.nh.chatenespaapp.ui.theme.PastelTealTile
import com.nh.chatenespaapp.ui.theme.PureWhite
import com.nh.chatenespaapp.ui.components.PastelIconTile
import com.nh.chatenespaapp.viewmodel.ChatUiState

@Composable
fun SettingsScreen(
    uiState: ChatUiState,
    onUpdateUserName: (String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateLevel: (SpanishLevel) -> Unit,
    onToggleAutoTranslate: (Boolean) -> Unit,
    onResetData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalEditorialPalette.current
    var nameDraft by remember(uiState.preferences.userName) {
        mutableStateOf(uiState.preferences.userName)
    }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Ajustes",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "Personaliza tu perfil y estilo de práctica",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            }
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PastelIconTile(
                            icon = Icons.Rounded.Person,
                            tint = palette.forestTealStart,
                            backgroundColor = if (palette.isDark) palette.background else PastelTealTile
                        )
                        Column {
                            Text(
                                text = "Tu perfil",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${uiState.preferences.totalMessagesSent} mensajes enviados · ${uiState.phrases.count { it.isFavorite }} frases guardadas",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { nameDraft = it },
                            label = { Text("Nombre") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.forestTealStart,
                                unfocusedBorderColor = palette.hairline
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onUpdateUserName(nameDraft) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.forestTealStart,
                                contentColor = PureWhite
                            )
                        ) {
                            Text("Guardar")
                        }
                    }
                }
            }
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PastelIconTile(
                                icon = Icons.Rounded.DarkMode,
                                tint = palette.terracotta,
                                backgroundColor = if (palette.isDark) palette.background else PastelPeachTile
                            )
                            Column {
                                Text(
                                    text = "Modo oscuro",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Cambia entre Papel Cálido y Nocturno",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Switch(
                            checked = uiState.preferences.isDarkMode,
                            onCheckedChange = onToggleDarkMode,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = palette.terracotta
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PastelIconTile(
                                icon = Icons.Rounded.Translate,
                                tint = palette.forestTealStart,
                                backgroundColor = if (palette.isDark) palette.background else PastelTealTile
                            )
                            Column {
                                Text(
                                    text = "Traducciones automáticas",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "Mostrar inglés y notas por defecto",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        Switch(
                            checked = uiState.preferences.autoShowTranslations,
                            onCheckedChange = onToggleAutoTranslate,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = palette.forestTealStart
                            )
                        )
                    }
                }
            }
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PastelIconTile(
                            icon = Icons.Rounded.School,
                            tint = palette.forestTealStart,
                            backgroundColor = if (palette.isDark) palette.background else PastelTealTile
                        )
                        Column {
                            Text(
                                text = "Nivel de español",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Ajusta el vocabulario de los nuevos chats",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SpanishLevel.entries.forEach { level ->
                            FilterChip(
                                selected = uiState.preferences.preferredLevel == level,
                                onClick = { onUpdateLevel(level) },
                                label = { Text("${level.label} (${level.cefr})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = palette.navPill,
                                    selectedLabelColor = palette.terracotta
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            EditorialCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        PastelIconTile(
                            icon = Icons.Rounded.RestartAlt,
                            tint = palette.terracotta,
                            backgroundColor = if (palette.isDark) palette.background else PastelPeachTile
                        )
                        Column {
                            Text(
                                text = "Restablecer datos",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Volver a las conversaciones iniciales",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Reiniciar", color = palette.terracotta)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = palette.cardSurface,
            title = {
                Text(
                    text = "¿Restablecer todos los datos?",
                    color = palette.textPrimary
                )
            },
            text = {
                Text(
                    text = "Se restaurarán las conversaciones de ejemplo, frases y preferencias iniciales.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.terracotta,
                        contentColor = PureWhite
                    )
                ) {
                    Text("Restablecer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancelar", color = palette.textSecondary)
                }
            }
        )
    }
}
