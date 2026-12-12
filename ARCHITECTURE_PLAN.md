# ARCHITECTURE_PLAN.md — Chat En Espa App

## 1. App Identity & Build Config
- **App Name**: Chat En Espa App
- **Package ID**: `com.nh.chatenespaapp`
- **Min / Target / Compile SDK**: `26` / `35` / `35`
- **Toolchain**: JDK 17, Gradle 8.7, AGP 8.5.2, Kotlin 2.0.21, Compose BOM `2024.10.01`, `org.jetbrains.kotlin.plugin.compose`
- **Dependencies**:
  - `androidx.core:core-ktx:1.13.1`
  - `androidx.lifecycle:lifecycle-runtime-ktx:2.8.6`
  - `androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6`
  - `androidx.activity:activity-compose:1.9.3`
  - `androidx.fragment:fragment-ktx:1.8.4`
  - `androidx.navigation:navigation-compose:2.8.3`
  - `androidx.compose.material:material-icons-extended`
  - `androidx.compose.ui`, `ui-graphics`, `ui-tooling-preview`, `material3` (via Compose BOM)

## 2. Theme Palette (Warm Paper & Teal — Editorial Light + Dark Mode)
- **Editorial Light**:
  - Background (Warm Paper): `#FAF8F4`
  - Card Surface (Pure White): `#FFFFFF`
  - Hairline Border: `#E7E2D8`
  - Primary Hero / Forest-Teal Gradient: `#0E4D3B` -> `#156951`
  - Accent (Terracotta): `#D96B27`
  - Active Nav Pill (Soft Peach): `#FCE5D6`
  - Text Primary: `#1C2420`, Text Secondary: `#5C6660`
- **Editorial Dark** (persisted toggle in Ajustes):
  - Background: `#111715`
  - Card Surface: `#1A2320`
  - Hairline Border: `#2A3631`
  - Primary Hero Gradient: `#0E4D3B` -> `#156951`
  - Accent (Terracotta): `#E88344`
  - Active Nav Pill: `#3A281E`

## 3. Navigation Routes
- Bottom Navigation Bar (4 destinations with Soft Peach `#FCE5D6` active pill):
  - `home` — Inicio (`Icons.Rounded.Home`)
  - `chats` — Chats (`Icons.Rounded.Forum`)
  - `phrases` — Frases (`Icons.Rounded.Translate`)
  - `settings` — Ajustes (`Icons.Rounded.Settings`)
- Detail Route (hides bottom bar for full-screen chat focus):
  - `chat/{conversationId}` — Conversación activa

## 4. Data Models & Offline Storage (`org.json.JSONObject` / `JSONArray` in `SharedPreferences`)
- `SpanishLevel` (`BASICO`, `INTERMEDIO`, `AVANZADO`)
- `ChatCategory` (`TODOS`, `PRACTICA`, `VIAJES`, `CULTURA`, `CAFE`)
- `ChatMessage` (`id`, `senderIsUser`, `text`, `translation`, `grammarTip`, `timestampMillis`)
- `Conversation` (`id`, `title`, `partnerName`, `partnerRole`, `category`, `level`, `isPinned`, `messages`, `updatedAtMillis`)
- `SpanishPhrase` (`id`, `spanish`, `english`, `note`, `category`, `level`, `isFavorite`)
- `UserPreferences` (`userName`, `isDarkMode`, `preferredLevel`, `autoShowTranslations`, `totalMessagesSent`)
- `ChatStorage`: `SharedPreferences` (`chat_en_espa_prefs`) using `org.json.JSONObject` / `JSONArray` with `optString`, `optInt`, `optLong`, `optBoolean`.
- `SpanishResponder`: Offline contextual Spanish conversation engine generating natural Spanish responses, translations, grammar tips, and quick-reply suggestions tailored to `SpanishLevel` and `ChatCategory`.
- `ChatRepository`: Single source of truth managing conversations, phrases, and user preferences.

## 5. ViewModels
- `ChatViewModel` (`AndroidViewModel`): Exposes `StateFlow<ChatUiState>` with all conversations, active conversation, filtered lists, phrases, preferences, and actions (send message, create conversation, toggle pin, delete conversation, toggle phrase favorite, update settings, reset data).

## 6. Package & File Map (Bottom-Up)
1. `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, `app/build.gradle.kts`, `app/proguard-rules.pro`
2. `app/src/main/AndroidManifest.xml`, `app/src/main/res/values/*`, `app/src/main/res/drawable/*`, `app/src/main/res/mipmap-anydpi-v26/*`
3. `com.nh.chatenespaapp.model.ChatModels.kt`
4. `com.nh.chatenespaapp.data.ChatStorage.kt`
5. `com.nh.chatenespaapp.data.SpanishResponder.kt`
6. `com.nh.chatenespaapp.data.ChatRepository.kt`
7. `com.nh.chatenespaapp.viewmodel.ChatViewModel.kt`
8. `com.nh.chatenespaapp.ui.theme.Color.kt`, `Theme.kt`, `Type.kt`
9. `com.nh.chatenespaapp.ui.components.EditorialComponents.kt`
10. `com.nh.chatenespaapp.ui.screens.HomeScreen.kt`, `ChatsScreen.kt`, `ChatDetailScreen.kt`, `PhrasesScreen.kt`, `SettingsScreen.kt`
11. `com.nh.chatenespaapp.navigation.AppNavigation.kt`
12. `com.nh.chatenespaapp.MainActivity.kt`
