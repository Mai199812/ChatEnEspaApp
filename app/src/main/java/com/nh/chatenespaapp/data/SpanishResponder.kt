package com.nh.chatenespaapp.data

import com.nh.chatenespaapp.model.ChatCategory
import com.nh.chatenespaapp.model.SpanishLevel
import java.util.Locale

data class SpanishReply(
    val text: String,
    val translation: String,
    val grammarTip: String,
    val quickReplies: List<String>
)

object SpanishResponder {

    fun generateReply(
        userText: String,
        category: ChatCategory,
        level: SpanishLevel,
        partnerName: String,
        userName: String
    ): SpanishReply {
        val normalized = userText.lowercase(Locale.ROOT).trim()

        return when {
            containsAny(normalized, "hola", "buenos días", "buenas tardes", "buenas noches", "qué tal", "que tal") ->
                greetingReply(category, level, partnerName, userName)

            containsAny(normalized, "café", "cafe", "comer", "comida", "tapa", "menú", "menu", "cuenta", "beber", "agua") ->
                cafeReply(level)

            containsAny(normalized, "hotel", "aeropuerto", "tren", "calle", "dónde", "donde", "llegar", "billete", "viaje", "ciudad") ->
                travelReply(level)

            containsAny(normalized, "trabajo", "reunión", "reunion", "proyecto", "entrevista", "oficina", "equipo") ->
                workReply(level)

            containsAny(normalized, "gracias", "muchas gracias", "genial", "perfecto", "vale", "bien") ->
                appreciationReply(category, level)

            containsAny(normalized, "adiós", "adios", "hasta luego", "nos vemos", "chao") ->
                farewellReply(level, userName)

            normalized.contains("?") || normalized.contains("¿") ->
                questionReply(category, level)

            else ->
                contextualFallback(category, level)
        }
    }

    fun defaultQuickReplies(category: ChatCategory): List<String> = when (category) {
        ChatCategory.CAFE -> listOf("¿Qué me recomiendas?", "Un café con leche, por favor.", "¿Cuánto cuesta?")
        ChatCategory.VIAJES -> listOf("¿Dónde está la estación?", "¿A qué hora sale el tren?", "Gracias por tu ayuda.")
        ChatCategory.CULTURA -> listOf("¿Qué música te gusta?", "Cuéntame sobre esa tradición.", "¡Qué interesante!")
        ChatCategory.TRABAJO -> listOf("¿Cuándo es la reunión?", "Estoy listo para empezar.", "Podemos revisar el proyecto.")
        ChatCategory.PRACTICA -> listOf("¡Hola! ¿Cómo estás hoy?", "¿Puedes hablar más despacio?", "¿Cómo se dice esto en español?")
    }

    private fun greetingReply(
        category: ChatCategory,
        level: SpanishLevel,
        partnerName: String,
        userName: String
    ): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "¡Hola, $userName! Soy $partnerName. Estoy muy bien, ¿y tú? ¿De qué quieres hablar hoy?",
            translation = "Hello, $userName! I'm $partnerName. I'm very well, and you? What do you want to talk about today?",
            grammarTip = "Use '¿y tú?' (and you?) for informal friendly conversations.",
            quickReplies = listOf("Estoy muy bien, gracias.", "Quiero practicar español.", "¿Cómo está el clima?")
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "¡Hola, $userName! Qué alegría saludarte. Hoy tenemos un día estupendo para practicar ${category.label.lowercase(Locale.ROOT)}. ¿Cómo te ha ido?",
            translation = "Hello, $userName! What a joy to greet you. Today we have a great day to practice ${category.label.lowercase(Locale.ROOT)}. How have things been going for you?",
            grammarTip = "'¿Cómo te ha ido?' uses the present perfect to ask how things have been going recently.",
            quickReplies = defaultQuickReplies(category)
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "¡Buenas, $userName! Me alegra muchísimo coincidir contigo. Cuéntame, ¿qué novedades tienes o qué tema te apetece explorar hoy?",
            translation = "Hi there, $userName! I'm really glad to catch up with you. Tell me, what's new with you or what topic do you feel like exploring today?",
            grammarTip = "'Te apetece' (from apetecer) is a natural peninsular Spanish way to say 'you feel like'.",
            quickReplies = listOf("Me apetece charlar sobre cultura.", "Hoy ha sido un día intenso.", "¿Qué opinas de las costumbres locales?")
        )
    }

    private fun cafeReply(level: SpanishLevel): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "¡Claro! Aquí tenemos café con leche, té verde y tostadas con tomate. ¿Qué te gustaría pedir?",
            translation = "Of course! Here we have coffee with milk, green tea, and toast with tomato. What would you like to order?",
            grammarTip = "'¿Qué te gustaría...?' is polite for 'What would you like...?'",
            quickReplies = listOf("Un café con leche, por favor.", "¿Tienen zumo de naranja?", "La cuenta, por favor.")
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "Te recomiendo el cortado de la casa y unas tostadas con aceite de oliva. Si prefieres algo frío, el café con hielo está buenísimo.",
            translation = "I recommend the house cortado and some toast with olive oil. If you prefer something cold, the iced coffee is delicious.",
            grammarTip = "Notice 'está buenísimo' uses 'estar' because it describes how the food tastes right now.",
            quickReplies = listOf("Me quedo con el cortado.", "¿Me traes un vaso de agua?", "¿Cuánto es en total?")
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "Hoy acabamos de moler un grano de tueste medio espectacular. ¿Lo prefieres solo, cortado o acompañado de algún dulce artesanal?",
            translation = "Today we just ground an amazing medium-roast bean. Do you prefer it black, with a splash of milk, or paired with an artisanal pastry?",
            grammarTip = "'Acabar de + infinitive' expresses an action that just happened ('we just ground').",
            quickReplies = listOf("Solo y sin azúcar, gracias.", "¿Qué dulce me recomiendas?", "Para llevar, si es posible.")
        )
    }

    private fun travelReply(level: SpanishLevel): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "Es muy fácil llegar. Camina dos calles recto y gira a la derecha. La estación está enfrente del parque.",
            translation = "It's very easy to get there. Walk two blocks straight and turn right. The station is across from the park.",
            grammarTip = "Key direction words: 'recto' (straight), 'a la derecha' (to the right), 'enfrente de' (across from).",
            quickReplies = listOf("¡Muchas gracias!", "¿Está muy lejos a pie?", "¿Dónde compro el billete?")
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "Si vas hacia el centro, te conviene tomar el metro en la próxima parada. El trayecto dura unos diez minutos y es muy cómodo.",
            translation = "If you're heading downtown, it's best for you to take the metro at the next stop. The trip takes about ten minutes and is very comfortable.",
            grammarTip = "'Te conviene + infinitive' means 'it's in your best interest / best for you to...'",
            quickReplies = listOf("¿Qué línea debo tomar?", "¿Puedo pagar con tarjeta?", "Perfecto, voy para allá.")
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "Te sugiero que rodees la plaza mayor para evitar las obras; así aprovecharás para ver la arquitectura histórica camino a tu destino.",
            translation = "I suggest you go around the main square to avoid the construction; that way you'll take the chance to see the historic architecture on your way.",
            grammarTip = "'Te sugiero que + subjunctive (rodees)' triggers the present subjunctive after verbs of suggestion.",
            quickReplies = listOf("¡Qué buen consejo!", "¿Hay algún mirador cerca?", "Agradezco mucho tu orientación.")
        )
    }

    private fun workReply(level: SpanishLevel): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "Muy bien. La reunión empieza a las diez. ¿Tienes listos los documentos del proyecto?",
            translation = "Very good. The meeting starts at ten. Do you have the project documents ready?",
            grammarTip = "Time uses 'a las + hour' ('a las diez' = at ten o'clock).",
            quickReplies = listOf("Sí, todo está listo.", "Necesito cinco minutos más.", "¿Quién más viene?")
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "Excelente enfoque. Podemos revisar los objetivos del trimestre primero y después asignar las tareas pendientes del equipo.",
            translation = "Excellent approach. We can review the quarterly goals first and then assign the team's pending tasks.",
            grammarTip = "'Tareas pendientes' means pending tasks / to-do items.",
            quickReplies = listOf("Me parece un plan sólido.", "¿Cuál es la prioridad hoy?", "Comparto mi pantalla ahora.")
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "Coincido plenamente con tu planteamiento. Si logramos optimizar los plazos de entrega, el impacto en la productividad será notable.",
            translation = "I completely agree with your proposal. If we manage to optimize the delivery timelines, the impact on productivity will be remarkable.",
            grammarTip = "'Coincido plenamente' is a polished, professional way to say 'I completely agree'.",
            quickReplies = listOf("Propongo medirlo semanalmente.", "¿Qué riesgos deberíamos prever?", "Excelente, avancemos así.")
        )
    }

    private fun appreciationReply(category: ChatCategory, level: SpanishLevel): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "¡De nada! Lo estás haciendo muy bien. ¿Seguimos practicando?",
            translation = "You're welcome! You're doing very well. Shall we keep practicing?",
            grammarTip = "'¡De nada!' is the classic response to 'gracias'; 'Lo estás haciendo bien' means 'You're doing well'.",
            quickReplies = defaultQuickReplies(category)
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "¡No hay de qué! Tu español suena cada vez más natural. ¿Hay alguna expresión que quieras repasar?",
            translation = "Not at all! Your Spanish sounds more and more natural. Is there any expression you want to review?",
            grammarTip = "'Cada vez más' translates to 'more and more'.",
            quickReplies = defaultQuickReplies(category)
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "Un placer conversar contigo. Se nota tu soltura con el idioma; sigamos profundizando en matices cotidianos.",
            translation = "A pleasure chatting with you. Your fluency with the language shows; let's keep diving into everyday nuances.",
            grammarTip = "'Soltura' refers to ease, fluency, and naturalness when speaking.",
            quickReplies = defaultQuickReplies(category)
        )
    }

    private fun farewellReply(level: SpanishLevel, userName: String): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "¡Hasta luego, $userName! Que tengas un buen día. ¡Nos vemos pronto!",
            translation = "See you later, $userName! Have a good day. See you soon!",
            grammarTip = "'¡Que tengas un buen día!' uses the subjunctive for good wishes.",
            quickReplies = listOf("¡Igualmente! Adiós.", "Hasta mañana.", "¡Gracias por la charla!")
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "¡Nos vemos pronto, $userName! Ha sido una charla muy amena. Cuando quieras, seguimos practicando.",
            translation = "See you soon, $userName! It's been a very pleasant chat. Whenever you want, we'll keep practicing.",
            grammarTip = "'Amena' describes something pleasant, enjoyable, and engaging.",
            quickReplies = listOf("¡Hasta la próxima!", "Que descanses.", "¡Un abrazo!")
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "Que te vaya fenomenal, $userName. Ha sido un gusto intercambiar ideas contigo; aquí estaré para la próxima conversación.",
            translation = "Hope everything goes wonderfully for you, $userName. It's been a pleasure exchanging ideas with you; I'll be here for our next chat.",
            grammarTip = "'Que te vaya fenomenal' is a warm, colloquial wish for things to go great.",
            quickReplies = listOf("¡Mil gracias, hasta pronto!", "Cuídate mucho.", "Seguimos en contacto.")
        )
    }

    private fun questionReply(category: ChatCategory, level: SpanishLevel): SpanishReply = when (level) {
        SpanishLevel.BASICO -> SpanishReply(
            text = "¡Buena pregunta! En español, muchas veces podemos responder de forma sencilla y clara. ¿Quieres que veamos un ejemplo juntos?",
            translation = "Good question! In Spanish, we can often answer in a simple and clear way. Do you want us to look at an example together?",
            grammarTip = "Remember Spanish questions always open with '¿' and close with '?'.",
            quickReplies = defaultQuickReplies(category)
        )
        SpanishLevel.INTERMEDIO -> SpanishReply(
            text = "Interesante pregunta. Depende un poco del contexto, pero normalmente usamos expresiones directas y amables para resolverlo.",
            translation = "Interesting question. It depends a bit on the context, but normally we use direct and polite expressions to solve it.",
            grammarTip = "'Depende de' always pairs with the preposition 'de' (depends on).",
            quickReplies = defaultQuickReplies(category)
        )
        SpanishLevel.AVANZADO -> SpanishReply(
            text = "Qué cuestión tan interesante planteas. Si lo analizamos desde una perspectiva cultural, el matiz cambia según la región hispanohablante.",
            translation = "What an interesting point you raise. If we analyze it from a cultural perspective, the nuance changes depending on the Spanish-speaking region.",
            grammarTip = "'Hispanohablante' means Spanish-speaking (compound of hispano + hablante).",
            quickReplies = defaultQuickReplies(category)
        )
    }

    private fun contextualFallback(category: ChatCategory, level: SpanishLevel): SpanishReply = when (category) {
        ChatCategory.CAFE -> SpanishReply(
            text = if (level == SpanishLevel.BASICO) {
                "¡Qué bien! Me encanta tomar café por la mañana. ¿Prefieres café solo o con leche?"
            } else {
                "Totalmente de acuerdo. No hay nada como una buena sobremesa con café recién hecho. ¿Cómo sueles tomarlo tú?"
            },
            translation = if (level == SpanishLevel.BASICO) {
                "How nice! I love having coffee in the morning. Do you prefer black coffee or with milk?"
            } else {
                "Totally agree. There's nothing like a good after-meal chat with freshly brewed coffee. How do you usually take it?"
            },
            grammarTip = "'Sobremesa' is a beloved Spanish word for lingering at the table chatting after a meal.",
            quickReplies = defaultQuickReplies(category)
        )
        ChatCategory.VIAJES -> SpanishReply(
            text = if (level == SpanishLevel.BASICO) {
                "Viajar es maravilloso. ¿Qué ciudad de España o Latinoamérica te gustaría visitar?"
            } else {
                "¡Qué gran plan! Cada ciudad tiene su propio encanto, desde plazas históricas hasta mercados llenos de vida. ¿Cuál es tu próximo destino?"
            },
            translation = if (level == SpanishLevel.BASICO) {
                "Traveling is wonderful. Which city in Spain or Latin America would you like to visit?"
            } else {
                "What a great plan! Every city has its own charm, from historic squares to lively markets. What's your next destination?"
            },
            grammarTip = "'Encanto' means charm or appeal.",
            quickReplies = defaultQuickReplies(category)
        )
        ChatCategory.CULTURA -> SpanishReply(
            text = "La cultura hispana es riquísima: música, cine, literatura y gastronomía. ¿Qué aspecto te llama más la atención?",
            translation = "Hispanic culture is super rich: music, cinema, literature, and gastronomy. Which aspect catches your attention the most?",
            grammarTip = "'Llamar la atención' means 'to catch one's attention'.",
            quickReplies = defaultQuickReplies(category)
        )
        ChatCategory.TRABAJO -> SpanishReply(
            text = "Entendido. Mantener una comunicación clara en español te abrirá muchas puertas profesionales. ¿Quieres practicar una presentación?",
            translation = "Understood. Maintaining clear communication in Spanish will open many professional doors for you. Want to practice a presentation?",
            grammarTip = "'Abrir puertas' (to open doors) works just like the English idiom.",
            quickReplies = defaultQuickReplies(category)
        )
        ChatCategory.PRACTICA -> SpanishReply(
            text = "¡Muy bien dicho! Cada frase que escribes mejora tu fluidez. Cuéntame un poco sobre lo que hiciste hoy.",
            translation = "Very well said! Every sentence you write improves your fluency. Tell me a little about what you did today.",
            grammarTip = "'Muy bien dicho' is a great compliment meaning 'very well said'.",
            quickReplies = defaultQuickReplies(category)
        )
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean =
        keywords.any { text.contains(it) }
}
