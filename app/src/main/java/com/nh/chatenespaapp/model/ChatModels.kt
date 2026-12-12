package com.nh.chatenespaapp.model

enum class SpanishLevel(val label: String, val cefr: String) {
    BASICO("Básico", "A1–A2"),
    INTERMEDIO("Intermedio", "B1–B2"),
    AVANZADO("Avanzado", "C1–C2");

    companion object {
        fun fromName(name: String): SpanishLevel =
            entries.firstOrNull { it.name == name } ?: INTERMEDIO
    }
}

enum class ChatCategory(val label: String) {
    PRACTICA("Práctica"),
    CAFE("Café"),
    VIAJES("Viajes"),
    CULTURA("Cultura"),
    TRABAJO("Trabajo");

    companion object {
        fun fromName(name: String): ChatCategory =
            entries.firstOrNull { it.name == name } ?: PRACTICA
    }
}

data class ChatMessage(
    val id: String,
    val senderIsUser: Boolean,
    val text: String,
    val translation: String = "",
    val grammarTip: String = "",
    val timestampMillis: Long = System.currentTimeMillis()
)

data class Conversation(
    val id: String,
    val title: String,
    val partnerName: String,
    val partnerRole: String,
    val category: ChatCategory,
    val level: SpanishLevel,
    val isPinned: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val lastMessagePreview: String
        get() = messages.lastOrNull()?.text ?: "Toca para comenzar a chatear"
}

data class SpanishPhrase(
    val id: String,
    val spanish: String,
    val english: String,
    val note: String,
    val category: ChatCategory,
    val level: SpanishLevel,
    val isFavorite: Boolean = false
)

data class UserPreferences(
    val userName: String = "Viajero",
    val isDarkMode: Boolean = false,
    val preferredLevel: SpanishLevel = SpanishLevel.INTERMEDIO,
    val autoShowTranslations: Boolean = false,
    val totalMessagesSent: Int = 0
)

data class ChatPartnerTemplate(
    val id: String,
    val title: String,
    val partnerName: String,
    val partnerRole: String,
    val category: ChatCategory,
    val welcomeMessage: String,
    val welcomeTranslation: String,
    val welcomeTip: String
)
