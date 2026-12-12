package com.nh.chatenespaapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nh.chatenespaapp.data.ChatRepository
import com.nh.chatenespaapp.data.ChatStorage
import com.nh.chatenespaapp.data.SpanishResponder
import com.nh.chatenespaapp.model.ChatMessage
import com.nh.chatenespaapp.model.ChatPartnerTemplate
import com.nh.chatenespaapp.model.Conversation
import com.nh.chatenespaapp.model.SpanishLevel
import com.nh.chatenespaapp.model.SpanishPhrase
import com.nh.chatenespaapp.model.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ChatUiState(
    val conversations: List<Conversation> = emptyList(),
    val phrases: List<SpanishPhrase> = emptyList(),
    val templates: List<ChatPartnerTemplate> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val quickRepliesByConvId: Map<String, List<String>> = emptyMap(),
    val typingConvId: String? = null,
    val composerDraft: String = ""
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChatRepository(ChatStorage(application))

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        repository.ensureSeeded()
        loadAll()
    }

    private fun loadAll() {
        val conversations = repository.getConversations()
        val phrases = repository.getPhrases()
        val preferences = repository.getPreferences()
        val templates = repository.getPartnerTemplates()
        val quickReplies = conversations.associate { conv ->
            conv.id to SpanishResponder.defaultQuickReplies(conv.category)
        }
        _uiState.value = ChatUiState(
            conversations = conversations,
            phrases = phrases,
            templates = templates,
            preferences = preferences,
            quickRepliesByConvId = quickReplies
        )
    }

    fun setComposerDraft(text: String) {
        _uiState.update { it.copy(composerDraft = text) }
    }

    fun sendMessage(conversationId: String, rawText: String) {
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) return

        val currentConv = _uiState.value.conversations.firstOrNull { it.id == conversationId } ?: return
        val now = System.currentTimeMillis()
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            senderIsUser = true,
            text = trimmed,
            timestampMillis = now
        )

        val updatedPrefs = _uiState.value.preferences.copy(
            totalMessagesSent = _uiState.value.preferences.totalMessagesSent + 1
        )
        repository.savePreferences(updatedPrefs)

        val updatedWithUser = _uiState.value.conversations.map { conv ->
            if (conv.id == conversationId) {
                conv.copy(
                    messages = conv.messages + userMsg,
                    updatedAtMillis = now
                )
            } else {
                conv
            }
        }.sortedWith(
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { it.updatedAtMillis }
        )
        repository.saveConversations(updatedWithUser)

        _uiState.update {
            it.copy(
                conversations = updatedWithUser,
                preferences = updatedPrefs,
                typingConvId = conversationId,
                composerDraft = ""
            )
        }

        viewModelScope.launch {
            delay(420L)
            val reply = SpanishResponder.generateReply(
                userText = trimmed,
                category = currentConv.category,
                level = currentConv.level,
                partnerName = currentConv.partnerName,
                userName = updatedPrefs.userName
            )
            val replyNow = System.currentTimeMillis()
            val partnerMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                senderIsUser = false,
                text = reply.text,
                translation = reply.translation,
                grammarTip = reply.grammarTip,
                timestampMillis = replyNow
            )

            val updatedWithReply = _uiState.value.conversations.map { conv ->
                if (conv.id == conversationId) {
                    conv.copy(
                        messages = conv.messages + partnerMsg,
                        updatedAtMillis = replyNow
                    )
                } else {
                    conv
                }
            }.sortedWith(
                compareByDescending<Conversation> { it.isPinned }
                    .thenByDescending { it.updatedAtMillis }
            )
            repository.saveConversations(updatedWithReply)

            _uiState.update { state ->
                state.copy(
                    conversations = updatedWithReply,
                    typingConvId = if (state.typingConvId == conversationId) null else state.typingConvId,
                    quickRepliesByConvId = state.quickRepliesByConvId + (conversationId to reply.quickReplies)
                )
            }
        }
    }

    fun createConversation(
        template: ChatPartnerTemplate,
        customTitle: String,
        level: SpanishLevel
    ): String {
        val id = "conv_${UUID.randomUUID().toString().take(8)}"
        val now = System.currentTimeMillis()
        val newConv = Conversation(
            id = id,
            title = customTitle.trim().ifBlank { template.title },
            partnerName = template.partnerName,
            partnerRole = template.partnerRole,
            category = template.category,
            level = level,
            isPinned = false,
            updatedAtMillis = now,
            messages = listOf(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    senderIsUser = false,
                    text = template.welcomeMessage,
                    translation = template.welcomeTranslation,
                    grammarTip = template.welcomeTip,
                    timestampMillis = now
                )
            )
        )
        val updated = listOf(newConv) + _uiState.value.conversations
        repository.saveConversations(updated)
        _uiState.update { state ->
            state.copy(
                conversations = updated.sortedWith(
                    compareByDescending<Conversation> { it.isPinned }
                        .thenByDescending { it.updatedAtMillis }
                ),
                quickRepliesByConvId = state.quickRepliesByConvId + (
                    id to SpanishResponder.defaultQuickReplies(template.category)
                    )
            )
        }
        return id
    }

    fun prepareChatWithPhrase(phrase: SpanishPhrase): String {
        val existing = _uiState.value.conversations.firstOrNull { it.category == phrase.category }
        val targetId = existing?.id ?: run {
            val template = _uiState.value.templates.firstOrNull { it.category == phrase.category }
                ?: _uiState.value.templates.first()
            createConversation(
                template = template,
                customTitle = template.title,
                level = _uiState.value.preferences.preferredLevel
            )
        }
        _uiState.update { it.copy(composerDraft = phrase.spanish) }
        return targetId
    }

    fun togglePin(conversationId: String) {
        val updated = _uiState.value.conversations.map { conv ->
            if (conv.id == conversationId) conv.copy(isPinned = !conv.isPinned) else conv
        }.sortedWith(
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { it.updatedAtMillis }
        )
        repository.saveConversations(updated)
        _uiState.update { it.copy(conversations = updated) }
    }

    fun deleteConversation(conversationId: String) {
        val updated = _uiState.value.conversations.filterNot { it.id == conversationId }
        repository.saveConversations(updated)
        _uiState.update { it.copy(conversations = updated) }
    }

    fun togglePhraseFavorite(phraseId: String) {
        val updated = _uiState.value.phrases.map { phrase ->
            if (phrase.id == phraseId) phrase.copy(isFavorite = !phrase.isFavorite) else phrase
        }
        repository.savePhrases(updated)
        _uiState.update { it.copy(phrases = updated) }
    }

    fun updateUserName(name: String) {
        val clean = name.trim().ifBlank { "Viajero" }
        val updated = _uiState.value.preferences.copy(userName = clean)
        repository.savePreferences(updated)
        _uiState.update { it.copy(preferences = updated) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        val updated = _uiState.value.preferences.copy(isDarkMode = enabled)
        repository.savePreferences(updated)
        _uiState.update { it.copy(preferences = updated) }
    }

    fun updatePreferredLevel(level: SpanishLevel) {
        val updated = _uiState.value.preferences.copy(preferredLevel = level)
        repository.savePreferences(updated)
        _uiState.update { it.copy(preferences = updated) }
    }

    fun toggleAutoShowTranslations(enabled: Boolean) {
        val updated = _uiState.value.preferences.copy(autoShowTranslations = enabled)
        repository.savePreferences(updated)
        _uiState.update { it.copy(preferences = updated) }
    }

    fun resetAllData() {
        repository.resetAllData()
        loadAll()
    }
}
