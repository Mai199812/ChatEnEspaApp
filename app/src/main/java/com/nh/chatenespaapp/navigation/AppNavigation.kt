package com.nh.chatenespaapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nh.chatenespaapp.ui.screens.ChatDetailScreen
import com.nh.chatenespaapp.ui.screens.ChatsScreen
import com.nh.chatenespaapp.ui.screens.HomeScreen
import com.nh.chatenespaapp.ui.screens.PhrasesScreen
import com.nh.chatenespaapp.ui.screens.SettingsScreen
import com.nh.chatenespaapp.ui.theme.LocalEditorialPalette
import com.nh.chatenespaapp.viewmodel.ChatViewModel

sealed class AppRoute(val route: String) {
    data object Home : AppRoute("home")
    data object Chats : AppRoute("chats")
    data object Phrases : AppRoute("phrases")
    data object Settings : AppRoute("settings")
    data object ChatDetail : AppRoute("chat/{conversationId}") {
        fun create(conversationId: String): String = "chat/$conversationId"
    }
}

private data class BottomNavItem(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(AppRoute.Home, "Inicio", Icons.Rounded.Home),
    BottomNavItem(AppRoute.Chats, "Chats", Icons.Rounded.Forum),
    BottomNavItem(AppRoute.Phrases, "Frases", Icons.Rounded.Translate),
    BottomNavItem(AppRoute.Settings, "Ajustes", Icons.Rounded.Settings)
)

@Composable
fun AppNavigation(viewModel: ChatViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsState()
    val palette = LocalEditorialPalette.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route?.startsWith("chat/") != true

    Scaffold(
        containerColor = palette.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = palette.cardSurface,
                    tonalElevation = 2.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route == item.route.route
                        } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label
                                )
                            },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.terracotta,
                                selectedTextColor = palette.terracotta,
                                indicatorColor = palette.navPill,
                                unselectedIconColor = palette.textSecondary,
                                unselectedTextColor = palette.textSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppRoute.Home.route) {
                HomeScreen(
                    uiState = uiState,
                    onOpenConversation = { id ->
                        navController.navigate(AppRoute.ChatDetail.create(id))
                    },
                    onStartTemplate = { template ->
                        val newId = viewModel.createConversation(
                            template = template,
                            customTitle = template.title,
                            level = uiState.preferences.preferredLevel
                        )
                        navController.navigate(AppRoute.ChatDetail.create(newId))
                    },
                    onSeeAllChats = {
                        navController.navigate(AppRoute.Chats.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(AppRoute.Chats.route) {
                ChatsScreen(
                    uiState = uiState,
                    onOpenConversation = { id ->
                        navController.navigate(AppRoute.ChatDetail.create(id))
                    },
                    onCreateConversation = { template, title, level ->
                        val newId = viewModel.createConversation(template, title, level)
                        navController.navigate(AppRoute.ChatDetail.create(newId))
                    },
                    onTogglePin = viewModel::togglePin,
                    onDeleteConversation = viewModel::deleteConversation
                )
            }

            composable(AppRoute.Phrases.route) {
                PhrasesScreen(
                    uiState = uiState,
                    onToggleFavorite = viewModel::togglePhraseFavorite,
                    onUsePhraseInChat = { phrase ->
                        val convId = viewModel.prepareChatWithPhrase(phrase)
                        navController.navigate(AppRoute.ChatDetail.create(convId))
                    }
                )
            }

            composable(AppRoute.Settings.route) {
                SettingsScreen(
                    uiState = uiState,
                    onUpdateUserName = viewModel::updateUserName,
                    onToggleDarkMode = viewModel::toggleDarkMode,
                    onUpdateLevel = viewModel::updatePreferredLevel,
                    onToggleAutoTranslate = viewModel::toggleAutoShowTranslations,
                    onResetData = viewModel::resetAllData
                )
            }

            composable(
                route = AppRoute.ChatDetail.route,
                arguments = listOf(navArgument("conversationId") { type = NavType.StringType })
            ) { backStackEntry ->
                val convId = backStackEntry.arguments?.getString("conversationId") ?: ""
                val conversation = uiState.conversations.firstOrNull { it.id == convId }
                ChatDetailScreen(
                    conversation = conversation,
                    composerDraft = uiState.composerDraft,
                    isPartnerTyping = uiState.typingConvId == convId,
                    autoShowTranslations = uiState.preferences.autoShowTranslations,
                    quickReplies = uiState.quickRepliesByConvId[convId].orEmpty(),
                    onDraftChange = viewModel::setComposerDraft,
                    onSendMessage = { text -> viewModel.sendMessage(convId, text) },
                    onTogglePin = { viewModel.togglePin(convId) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
