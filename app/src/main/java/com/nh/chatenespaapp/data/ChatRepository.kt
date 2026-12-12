package com.nh.chatenespaapp.data

import com.nh.chatenespaapp.model.ChatCategory
import com.nh.chatenespaapp.model.ChatMessage
import com.nh.chatenespaapp.model.ChatPartnerTemplate
import com.nh.chatenespaapp.model.Conversation
import com.nh.chatenespaapp.model.SpanishLevel
import com.nh.chatenespaapp.model.SpanishPhrase
import com.nh.chatenespaapp.model.UserPreferences
import java.util.UUID

class ChatRepository(private val storage: ChatStorage) {

    fun ensureSeeded() {
        if (!storage.hasSeedData()) {
            storage.saveConversations(defaultConversations())
            storage.savePhrases(defaultPhrases())
            storage.savePreferences(UserPreferences())
            storage.markSeeded()
        }
    }

    fun getConversations(): List<Conversation> =
        storage.loadConversations().sortedWith(
            compareByDescending<Conversation> { it.isPinned }
                .thenByDescending { it.updatedAtMillis }
        )

    fun saveConversations(conversations: List<Conversation>) {
        storage.saveConversations(conversations)
    }

    fun getPhrases(): List<SpanishPhrase> = storage.loadPhrases()

    fun savePhrases(phrases: List<SpanishPhrase>) {
        storage.savePhrases(phrases)
    }

    fun getPreferences(): UserPreferences = storage.loadPreferences()

    fun savePreferences(preferences: UserPreferences) {
        storage.savePreferences(preferences)
    }

    fun resetAllData() {
        storage.clearAll()
        ensureSeeded()
    }

    fun getPartnerTemplates(): List<ChatPartnerTemplate> = listOf(
        ChatPartnerTemplate(
            id = "tpl_tutor",
            title = "Tutora de Español",
            partnerName = "Sofía",
            partnerRole = "Profesora nativa",
            category = ChatCategory.PRACTICA,
            welcomeMessage = "¡Hola! Soy Sofía. Estoy aquí para practicar español contigo sin prisas. ¿Cómo va tu día?",
            welcomeTranslation = "Hi! I'm Sofía. I'm here to practice Spanish with you without rushing. How is your day going?",
            welcomeTip = "'Sin prisas' means 'without rushing / take your time'."
        ),
        ChatPartnerTemplate(
            id = "tpl_cafe",
            title = "Café en Madrid",
            partnerName = "Mateo",
            partnerRole = "Barista local",
            category = ChatCategory.CAFE,
            welcomeMessage = "¡Buenos días! Bienvenido a nuestra cafetería. ¿Qué te apetece tomar hoy?",
            welcomeTranslation = "Good morning! Welcome to our coffee shop. What would you like to have today?",
            welcomeTip = "In Spain, 'tomar' is commonly used for ordering food or drinks."
        ),
        ChatPartnerTemplate(
            id = "tpl_viajes",
            title = "Guía de Viajes",
            partnerName = "Lucía",
            partnerRole = "Guía turística",
            category = ChatCategory.VIAJES,
            welcomeMessage = "¡Hola, viajero! ¿Necesitas ayuda con direcciones, trenes o recomendaciones por la ciudad?",
            welcomeTranslation = "Hello, traveler! Do you need help with directions, trains, or recommendations around the city?",
            welcomeTip = "'Por la ciudad' means 'around the city'."
        ),
        ChatPartnerTemplate(
            id = "tpl_cultura",
            title = "Cultura y Cine",
            partnerName = "Diego",
            partnerRole = "Amigo cinéfilo",
            category = ChatCategory.CULTURA,
            welcomeMessage = "¡Qué tal! Estaba leyendo sobre cine y música en español. ¿Tienes alguna película o canción favorita?",
            welcomeTranslation = "How's it going! I was reading about Spanish cinema and music. Do you have a favorite movie or song?",
            welcomeTip = "'¿Qué tal?' is a friendly, everyday way to ask 'How's it going?'."
        ),
        ChatPartnerTemplate(
            id = "tpl_trabajo",
            title = "Entrevista y Oficina",
            partnerName = "Carmen",
            partnerRole = "Mentora profesional",
            category = ChatCategory.TRABAJO,
            welcomeMessage = "Buenos días. Practiquemos español profesional para tus reuniones y entrevistas. ¿Empezamos?",
            welcomeTranslation = "Good morning. Let's practice professional Spanish for your meetings and interviews. Shall we begin?",
            welcomeTip = "'¿Empezamos?' (Shall we start?) is concise and natural."
        )
    )

    private fun defaultConversations(): List<Conversation> {
        val now = System.currentTimeMillis()
        return listOf(
            Conversation(
                id = "conv_1",
                title = "Charla diaria con Sofía",
                partnerName = "Sofía",
                partnerRole = "Profesora nativa",
                category = ChatCategory.PRACTICA,
                level = SpanishLevel.INTERMEDIO,
                isPinned = true,
                updatedAtMillis = now - 60_000L,
                messages = listOf(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        senderIsUser = false,
                        text = "¡Hola! Soy Sofía. Hoy podemos practicar conversación cotidiana en español. ¿Cómo te sientes hoy?",
                        translation = "Hi! I'm Sofía. Today we can practice everyday Spanish conversation. How are you feeling today?",
                        grammarTip = "'¿Cómo te sientes?' uses the reflexive verb 'sentirse' (to feel).",
                        timestampMillis = now - 120_000L
                    ),
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        senderIsUser = true,
                        text = "¡Hola Sofía! Estoy muy bien, con ganas de aprender.",
                        timestampMillis = now - 90_000L
                    ),
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        senderIsUser = false,
                        text = "¡Me encanta esa actitud! Tener ganas de aprender es la clave. ¿Qué hiciste esta mañana?",
                        translation = "I love that attitude! Being eager to learn is the key. What did you do this morning?",
                        grammarTip = "'Tener ganas de + infinitive' means 'to feel like / to be eager to'.",
                        timestampMillis = now - 60_000L
                    )
                )
            ),
            Conversation(
                id = "conv_2",
                title = "Café de la mañana",
                partnerName = "Mateo",
                partnerRole = "Barista en Madrid",
                category = ChatCategory.CAFE,
                level = SpanishLevel.BASICO,
                isPinned = false,
                updatedAtMillis = now - 3_600_000L,
                messages = listOf(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        senderIsUser = false,
                        text = "¡Buenos días! ¿Qué te pongo hoy? Tenemos café recién hecho y cruasanes.",
                        translation = "Good morning! What can I get you today? We have freshly made coffee and croissants.",
                        grammarTip = "'¿Qué te pongo?' is an idiomatic waiter phrase meaning 'What can I get you?'.",
                        timestampMillis = now - 3_600_000L
                    )
                )
            ),
            Conversation(
                id = "conv_3",
                title = "Rumbo a Sevilla",
                partnerName = "Lucía",
                partnerRole = "Guía turística",
                category = ChatCategory.VIAJES,
                level = SpanishLevel.INTERMEDIO,
                isPinned = false,
                updatedAtMillis = now - 7_200_000L,
                messages = listOf(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        senderIsUser = false,
                        text = "¡Hola! Si vas a viajar por Andalucía, puedo darte consejos sobre trenes, horarios y tapas.",
                        translation = "Hello! If you're going to travel around Andalusia, I can give you tips on trains, schedules, and tapas.",
                        grammarTip = "'Ir a + infinitive' expresses near-future plans ('going to travel').",
                        timestampMillis = now - 7_200_000L
                    )
                )
            )
        )
    }

    private fun defaultPhrases(): List<SpanishPhrase> = listOf(
        SpanishPhrase(
            id = "phr_1",
            spanish = "¿Qué tal? ¿Cómo te va?",
            english = "How's it going? How are things?",
            note = "Natural, warm greeting with friends or peers.",
            category = ChatCategory.PRACTICA,
            level = SpanishLevel.BASICO,
            isFavorite = true
        ),
        SpanishPhrase(
            id = "phr_2",
            spanish = "¿Me puedes hablar un poco más despacio?",
            english = "Can you speak a little slower for me?",
            note = "Essential polite request when listening to native speakers.",
            category = ChatCategory.PRACTICA,
            level = SpanishLevel.BASICO,
            isFavorite = true
        ),
        SpanishPhrase(
            id = "phr_3",
            spanish = "Un café con leche y una tostada, por favor.",
            english = "A coffee with milk and a toast, please.",
            note = "Classic Spanish breakfast order.",
            category = ChatCategory.CAFE,
            level = SpanishLevel.BASICO,
            isFavorite = false
        ),
        SpanishPhrase(
            id = "phr_4",
            spanish = "¿Nos trae la cuenta cuando pueda?",
            english = "Could you bring us the check when you have a moment?",
            note = "Polite phrasing using 'cuando pueda' (subjunctive).",
            category = ChatCategory.CAFE,
            level = SpanishLevel.INTERMEDIO,
            isFavorite = false
        ),
        SpanishPhrase(
            id = "phr_5",
            spanish = "Disculpa, ¿cómo llego a la estación de tren?",
            english = "Excuse me, how do I get to the train station?",
            note = "'Disculpa' (informal) or 'Disculpe' (formal) gets attention politely.",
            category = ChatCategory.VIAJES,
            level = SpanishLevel.BASICO,
            isFavorite = true
        ),
        SpanishPhrase(
            id = "phr_6",
            spanish = "¿A qué hora sale el próximo autobús?",
            english = "What time does the next bus leave?",
            note = "Use '¿A qué hora...?' for scheduled departure times.",
            category = ChatCategory.VIAJES,
            level = SpanishLevel.BASICO,
            isFavorite = false
        ),
        SpanishPhrase(
            id = "phr_7",
            spanish = "Me encantaría conocer el casco antiguo.",
            english = "I would love to visit the old town.",
            note = "'Casco antiguo' refers to the historic city center.",
            category = ChatCategory.CULTURA,
            level = SpanishLevel.INTERMEDIO,
            isFavorite = false
        ),
        SpanishPhrase(
            id = "phr_8",
            spanish = "¡Qué buena pinta tiene esto!",
            english = "This looks delicious / amazing!",
            note = "Very common colloquial compliment for food or plans.",
            category = ChatCategory.CULTURA,
            level = SpanishLevel.AVANZADO,
            isFavorite = false
        ),
        SpanishPhrase(
            id = "phr_9",
            spanish = "Quedo a tu disposición para cualquier duda.",
            english = "I remain at your disposal for any questions.",
            note = "Polite closing for work emails and professional chats.",
            category = ChatCategory.TRABAJO,
            level = SpanishLevel.AVANZADO,
            isFavorite = false
        ),
        SpanishPhrase(
            id = "phr_10",
            spanish = "¿Podemos agendar una breve llamada mañana?",
            english = "Can we schedule a brief call tomorrow?",
            note = "'Agendar' is widely used across Spanish-speaking workplaces.",
            category = ChatCategory.TRABAJO,
            level = SpanishLevel.INTERMEDIO,
            isFavorite = false
        )
    )
}
