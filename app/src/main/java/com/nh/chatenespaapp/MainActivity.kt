package com.nh.chatenespaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nh.chatenespaapp.navigation.AppNavigation
import com.nh.chatenespaapp.ui.theme.ChatEnEspaTheme
import com.nh.chatenespaapp.viewmodel.ChatViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val chatViewModel: ChatViewModel = viewModel()
            val uiState by chatViewModel.uiState.collectAsState()
            ChatEnEspaTheme(darkTheme = uiState.preferences.isDarkMode) {
                AppNavigation(viewModel = chatViewModel)
            }
        }
    }
}
