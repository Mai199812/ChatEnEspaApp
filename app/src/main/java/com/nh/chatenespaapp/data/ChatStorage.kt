package com.nh.chatenespaapp.data

import android.content.Context
import android.content.SharedPreferences
import com.nh.chatenespaapp.model.ChatCategory
import com.nh.chatenespaapp.model.ChatMessage
import com.nh.chatenespaapp.model.Conversation
import com.nh.chatenespaapp.model.SpanishLevel
import com.nh.chatenespaapp.model.SpanishPhrase
import com.nh.chatenespaapp.model.UserPreferences
import org.json.JSONArray
import org.json.JSONObject

class ChatStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasSeedData(): Boolean = prefs.getBoolean(KEY_SEEDED, false)

    fun markSeeded() {
        prefs.edit().putBoolean(KEY_SEEDED, true).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    fun loadConversations(): List<Conversation> {
        val raw = prefs.getString(KEY_CONVERSATIONS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(parseConversation(obj))
                }
            }
        }.getOrElse { emptyList() }
    }

    fun saveConversations(conversations: List<Conversation>) {
        val array = JSONArray()
        conversations.forEach { array.put(serializeConversation(it)) }
        prefs.edit().putString(KEY_CONVERSATIONS, array.toString()).apply()
    }

    fun loadPhrases(): List<SpanishPhrase> {
        val raw = prefs.getString(KEY_PHRASES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        SpanishPhrase(
                            id = obj.optString(KEY_ID, ""),
                            spanish = obj.optString(KEY_SPANISH, ""),
                            english = obj.optString(KEY_ENGLISH, ""),
                            note = obj.optString(KEY_NOTE, ""),
                            category = ChatCategory.fromName(obj.optString(KEY_CATEGORY, "")),
                            level = SpanishLevel.fromName(obj.optString(KEY_LEVEL, "")),
                            isFavorite = obj.optBoolean(KEY_FAVORITE, false)
                        )
                    )
                }
            }
        }.getOrElse { emptyList() }
    }

    fun savePhrases(phrases: List<SpanishPhrase>) {
        val array = JSONArray()
        phrases.forEach { phrase ->
            val obj = JSONObject().apply {
                put(KEY_ID, phrase.id)
                put(KEY_SPANISH, phrase.spanish)
                put(KEY_ENGLISH, phrase.english)
                put(KEY_NOTE, phrase.note)
                put(KEY_CATEGORY, phrase.category.name)
                put(KEY_LEVEL, phrase.level.name)
                put(KEY_FAVORITE, phrase.isFavorite)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_PHRASES, array.toString()).apply()
    }

    fun loadPreferences(): UserPreferences {
        val raw = prefs.getString(KEY_PREFERENCES, null) ?: return UserPreferences()
        return runCatching {
            val obj = JSONObject(raw)
            UserPreferences(
                userName = obj.optString(KEY_USER_NAME, "Viajero").ifBlank { "Viajero" },
                isDarkMode = obj.optBoolean(KEY_DARK_MODE, false),
                preferredLevel = SpanishLevel.fromName(obj.optString(KEY_LEVEL, "")),
                autoShowTranslations = obj.optBoolean(KEY_AUTO_TRANSLATE, false),
                totalMessagesSent = obj.optInt(KEY_TOTAL_SENT, 0)
            )
        }.getOrElse { UserPreferences() }
    }

    fun savePreferences(preferences: UserPreferences) {
        val obj = JSONObject().apply {
            put(KEY_USER_NAME, preferences.userName)
            put(KEY_DARK_MODE, preferences.isDarkMode)
            put(KEY_LEVEL, preferences.preferredLevel.name)
            put(KEY_AUTO_TRANSLATE, preferences.autoShowTranslations)
            put(KEY_TOTAL_SENT, preferences.totalMessagesSent)
        }
        prefs.edit().putString(KEY_PREFERENCES, obj.toString()).apply()
    }

    private fun parseConversation(obj: JSONObject): Conversation {
        val messagesArray = obj.optJSONArray(KEY_MESSAGES) ?: JSONArray()
        val messages = buildList {
            for (j in 0 until messagesArray.length()) {
                val msgObj = messagesArray.optJSONObject(j) ?: continue
                add(
                    ChatMessage(
                        id = msgObj.optString(KEY_ID, ""),
                        senderIsUser = msgObj.optBoolean(KEY_SENDER_USER, false),
                        text = msgObj.optString(KEY_TEXT, ""),
                        translation = msgObj.optString(KEY_TRANSLATION, ""),
                        grammarTip = msgObj.optString(KEY_GRAMMAR_TIP, ""),
                        timestampMillis = msgObj.optLong(KEY_TIMESTAMP, 0L)
                    )
                )
            }
        }
        return Conversation(
            id = obj.optString(KEY_ID, ""),
            title = obj.optString(KEY_TITLE, "Conversación"),
            partnerName = obj.optString(KEY_PARTNER_NAME, "Sofía"),
            partnerRole = obj.optString(KEY_PARTNER_ROLE, "Compañera de español"),
            category = ChatCategory.fromName(obj.optString(KEY_CATEGORY, "")),
            level = SpanishLevel.fromName(obj.optString(KEY_LEVEL, "")),
            isPinned = obj.optBoolean(KEY_PINNED, false),
            messages = messages,
            updatedAtMillis = obj.optLong(KEY_UPDATED_AT, System.currentTimeMillis())
        )
    }

    private fun serializeConversation(conv: Conversation): JSONObject {
        val messagesArray = JSONArray()
        conv.messages.forEach { msg ->
            messagesArray.put(
                JSONObject().apply {
                    put(KEY_ID, msg.id)
                    put(KEY_SENDER_USER, msg.senderIsUser)
                    put(KEY_TEXT, msg.text)
                    put(KEY_TRANSLATION, msg.translation)
                    put(KEY_GRAMMAR_TIP, msg.grammarTip)
                    put(KEY_TIMESTAMP, msg.timestampMillis)
                }
            )
        }
        return JSONObject().apply {
            put(KEY_ID, conv.id)
            put(KEY_TITLE, conv.title)
            put(KEY_PARTNER_NAME, conv.partnerName)
            put(KEY_PARTNER_ROLE, conv.partnerRole)
            put(KEY_CATEGORY, conv.category.name)
            put(KEY_LEVEL, conv.level.name)
            put(KEY_PINNED, conv.isPinned)
            put(KEY_MESSAGES, messagesArray)
            put(KEY_UPDATED_AT, conv.updatedAtMillis)
        }
    }

    companion object {
        private const val PREFS_NAME = "chat_en_espa_prefs"
        private const val KEY_SEEDED = "seeded_v1"
        private const val KEY_CONVERSATIONS = "conversations_json"
        private const val KEY_PHRASES = "phrases_json"
        private const val KEY_PREFERENCES = "preferences_json"

        private const val KEY_ID = "id"
        private const val KEY_TITLE = "title"
        private const val KEY_PARTNER_NAME = "partner_name"
        private const val KEY_PARTNER_ROLE = "partner_role"
        private const val KEY_CATEGORY = "category"
        private const val KEY_LEVEL = "level"
        private const val KEY_PINNED = "pinned"
        private const val KEY_MESSAGES = "messages"
        private const val KEY_UPDATED_AT = "updated_at"

        private const val KEY_SENDER_USER = "sender_user"
        private const val KEY_TEXT = "text"
        private const val KEY_TRANSLATION = "translation"
        private const val KEY_GRAMMAR_TIP = "grammar_tip"
        private const val KEY_TIMESTAMP = "timestamp"

        private const val KEY_SPANISH = "spanish"
        private const val KEY_ENGLISH = "english"
        private const val KEY_NOTE = "note"
        private const val KEY_FAVORITE = "favorite"

        private const val KEY_USER_NAME = "user_name"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_AUTO_TRANSLATE = "auto_translate"
        private const val KEY_TOTAL_SENT = "total_sent"
    }
}
