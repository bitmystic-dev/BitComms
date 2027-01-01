package com.sosauce.cinnamon.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.sosauce.cinnamon.core.ui.decodeUiCustomizations
import com.sosauce.cinnamon.core.utils.CutePaletteStyle
import com.sosauce.cinnamon.core.utils.CuteTheme
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private const val TRANSFER_FORMAT = "bitcomms-settings"
private const val TRANSFER_VERSION = 1
private const val THEME_TRANSFER = "theme"
private const val SETTINGS_TRANSFER = "settings"
private val themePreferenceNames = setOf(
    "theme",
    "use_sys_font",
    "PALETTE_STYLE",
    "UI_CUSTOMIZATIONS"
)
private val preferenceTypeNames = mapOf(
    PreferencesKeys.THEME.name to "string",
    PreferencesKeys.USE_SYSTEM_FONT.name to "boolean",
    PreferencesKeys.PALETTE_STYLE.name to "string",
    PreferencesKeys.CUSTOM_PALETTE_COLOR.name to "string",
    PreferencesKeys.UI_CUSTOMIZATIONS.name to "string",
    PreferencesKeys.SPAM_THREADS.name to "string_set",
    PreferencesKeys.TRASHED_THREADS.name to "string_set",
    PreferencesKeys.TRUSTED_SENDERS.name to "string_set",
    PreferencesKeys.SPAM_KEYWORDS.name to "string_set",
    PreferencesKeys.ROUTE_UNKNOWN_TO_SPAM.name to "boolean",
    PreferencesKeys.OTP_MESSAGES.name to "string_set",
    PreferencesKeys.PINNED_CONVOS.name to "string_set",
    PreferencesKeys.ARCHIVED_CONVOS.name to "string_set",
    PreferencesKeys.MMS_MAX_SIZE_LIMIT.name to "long",
    PreferencesKeys.DEFAULT_MESSAGES_SIM.name to "int",
    PreferencesKeys.DEFAULT_PHONE_HANDLE_ID.name to "string",
    PreferencesKeys.SEND_LONG_AS_MMS.name to "boolean",
    PreferencesKeys.SHOW_CHAR_COUNT.name to "boolean",
    PreferencesKeys.SEND_GROUP_AS_MMS.name to "boolean",
    PreferencesKeys.ENABLE_DELIVERY_REPORTS.name to "boolean",
    PreferencesKeys.MAX_MESSAGES_PER_NOTIFICATION.name to "int",
    PreferencesKeys.NOTIFICATION_ACTIONS.name to "string_set",
    PreferencesKeys.DEFAULT_TAB.name to "int",
    PreferencesKeys.CALL_CONFIRMATION_MODE.name to "string",
    PreferencesKeys.GROUP_SUBSEQUENT_CALLS.name to "boolean",
    PreferencesKeys.SORT_CONVERSATIONS_ASCENDING.name to "boolean",
    PreferencesKeys.SORT_CONTACTS_ASCENDING.name to "boolean",
    PreferencesKeys.ENABLE_T9_DIALING.name to "boolean",
    PreferencesKeys.SORT_LOGS_ASCENDING.name to "boolean",
    PreferencesKeys.INCOMING_CALL_FULLSCREEN.name to "boolean",
    PreferencesKeys.SWIPE_TO_RESPOND.name to "boolean",
    PreferencesKeys.PROXIMITY_SENSOR_IN_CALL.name to "boolean",
    PreferencesKeys.ENABLE_PINCH_TO_ZOOM.name to "boolean",
    PreferencesKeys.CHAT_ZOOM_SCALE.name to "float",
    PreferencesKeys.LAST_CRASH_LOG.name to "string",
    PreferencesKeys.SEARCH_MESSAGE_CONTENT.name to "boolean",
    PreferencesKeys.SETUP_COMPLETED.name to "boolean",
    PreferencesKeys.SPEED_DIALS.name to "string_set",
    PreferencesKeys.CONVERSATION_SWIPE_RIGHT.name to "string",
    PreferencesKeys.CONVERSATION_SWIPE_LEFT.name to "string",
    PreferencesKeys.CONTACT_SWIPE_RIGHT.name to "string",
    PreferencesKeys.CONTACT_SWIPE_LEFT.name to "string",
    PreferencesKeys.CALL_LOG_SWIPE_RIGHT.name to "string",
    PreferencesKeys.CALL_LOG_SWIPE_LEFT.name to "string",
    PreferencesKeys.APP_LOCK_ENABLED.name to "boolean",
    PreferencesKeys.APP_LOCK_PIN_HASH.name to "string",
    PreferencesKeys.APP_LOCK_PIN_SALT.name to "string",
    PreferencesKeys.APP_LOCK_TIMEOUT.name to "long",
    PreferencesKeys.APP_LOCK_USE_BIOMETRICS.name to "boolean",
    PreferencesKeys.APP_LOCK_FAILED_ATTEMPTS.name to "int",
    PreferencesKeys.APP_LOCK_LOCKOUT_UNTIL.name to "long"
)

suspend fun exportSettingsJson(context: Context, themeOnly: Boolean): String {
    val preferences = context.dataStore.data.first().asMap()
    val type = if (themeOnly) THEME_TRANSFER else SETTINGS_TRANSFER
    val values = JSONObject()
    preferences.forEach { (key, value) ->
        if (!themeOnly || key.name in themePreferenceNames) {
            values.put(key.name, valueToJson(value))
        }
    }
    if (themeOnly) {
        val defaults = mapOf(
            PreferencesKeys.THEME.name to (preferences[PreferencesKeys.THEME] ?: CuteTheme.SYSTEM),
            PreferencesKeys.USE_SYSTEM_FONT.name to (preferences[PreferencesKeys.USE_SYSTEM_FONT] ?: false),
            PreferencesKeys.PALETTE_STYLE.name to
                (preferences[PreferencesKeys.PALETTE_STYLE] ?: CutePaletteStyle.TONAL_SPOT),
            PreferencesKeys.UI_CUSTOMIZATIONS.name to
                (preferences[PreferencesKeys.UI_CUSTOMIZATIONS] ?: "")
        )
        defaults.forEach { (key, value) ->
            if (!values.has(key)) values.put(key, valueToJson(value))
        }
    }
    return JSONObject()
        .put("format", TRANSFER_FORMAT)
        .put("version", TRANSFER_VERSION)
        .put("type", type)
        .put("preferences", values)
        .toString(2)
}

suspend fun importSettingsJson(context: Context, json: String, themeOnly: Boolean) {
    val root = JSONObject(json)
    require(root.getString("format") == TRANSFER_FORMAT) { "This is not a BitComms settings file." }
    require(root.getInt("version") == TRANSFER_VERSION) { "This settings file version is not supported." }
    val requiredType = if (themeOnly) THEME_TRANSFER else SETTINGS_TRANSFER
    require(root.getString("type") == requiredType) {
        if (themeOnly) "Choose a theme export file." else "Choose a full settings export file."
    }

    val encoded = root.getJSONObject("preferences")
    val restoredValues = mutableListOf<Pair<String, Any>>()
    encoded.keys().forEach { key ->
        if (themeOnly) require(key in themePreferenceNames) { "Theme file contains an unsupported preference." }
        val value = encoded.getJSONObject(key)
        require(preferenceTypeNames[key] == value.getString("type")) {
            "Settings file contains an unsupported preference or value type."
        }
        val parsedValue = valueFromJson(value)
        validateImportedPreference(key, parsedValue)
        restoredValues += key to parsedValue
    }
    if (themeOnly) {
        require(restoredValues.any { it.first == "PALETTE_STYLE" }) {
            "Theme file does not contain a palette."
        }
    } else {
        require(restoredValues.isNotEmpty()) { "Settings file contains no preferences." }
    }

    context.dataStore.edit { preferences ->
        if (!themeOnly) preferences.clear()
        restoredValues.forEach { (name, value) ->
            when (value) {
                is Boolean -> preferences[booleanPreferencesKey(name)] = value
                is String -> preferences[stringPreferencesKey(name)] = value
                is Int -> preferences[intPreferencesKey(name)] = value
                is Long -> preferences[longPreferencesKey(name)] = value
                is Float -> preferences[floatPreferencesKey(name)] = value
                is Set<*> -> {
                    require(value.all { it is String }) { "Settings contain an invalid string set." }
                    preferences[stringSetPreferencesKey(name)] = value.filterIsInstance<String>().toSet()
                }
                else -> error("Unsupported preference value.")
            }
        }
    }
}

private fun validateImportedPreference(name: String, value: Any) {
    when (name) {
        PreferencesKeys.THEME.name -> {
            val theme = value as? String
                ?: error("Settings file contains an invalid theme.")
            require(theme in setOf(
                CuteTheme.SYSTEM,
                CuteTheme.DARK,
                CuteTheme.LIGHT,
                CuteTheme.AMOLED
            )) { "Settings file contains an invalid theme." }
        }
        PreferencesKeys.PALETTE_STYLE.name -> {
            val palette = value as? String
                ?: error("Settings file contains an invalid palette.")
            require(palette in setOf(
                CutePaletteStyle.TONAL_SPOT,
                CutePaletteStyle.EXPRESSIVE,
                CutePaletteStyle.VIBRANT,
                CutePaletteStyle.FIDELITY,
                CutePaletteStyle.NEUTRAL,
                CutePaletteStyle.MONOCHROME,
                CutePaletteStyle.FRUIT_SALAD
            )) { "Settings file contains an invalid palette." }
        }
        PreferencesKeys.CUSTOM_PALETTE_COLOR.name -> {
            val color = value as String
            require(color.length == 7 && color.first() == '#' && color.drop(1).all { it.digitToIntOrNull(16) != null }) {
                "Settings file contains an invalid palette color."
            }
        }
        PreferencesKeys.UI_CUSTOMIZATIONS.name -> {
            val customizations = decodeUiCustomizations(value as String)
            require(customizations.elements.values.all { style ->
                style.colorHex == null || style.colorOrNull() != null
            }) { "Settings file contains an invalid UI color." }
        }
    }
}

private fun valueToJson(value: Any): JSONObject = when (value) {
    is Boolean -> JSONObject().put("type", "boolean").put("value", value)
    is String -> JSONObject().put("type", "string").put("value", value)
    is Int -> JSONObject().put("type", "int").put("value", value)
    is Long -> JSONObject().put("type", "long").put("value", value)
    is Float -> JSONObject().put("type", "float").put("value", value.toDouble())
    is Set<*> -> {
        require(value.all { it is String }) { "Unsupported preference set." }
        JSONObject().put("type", "string_set").put("value", JSONArray(value.toList()))
    }
    else -> error("Unsupported preference value.")
}

private fun valueFromJson(value: JSONObject): Any =
    when (value.getString("type")) {
        "boolean" -> value.getBoolean("value")
        "string" -> value.getString("value")
        "int" -> value.getInt("value")
        "long" -> value.getLong("value")
        "float" -> value.getDouble("value").toFloat()
        "string_set" -> {
            val array = value.getJSONArray("value")
            buildSet {
                for (index in 0 until array.length()) add(array.getString(index))
            }
        }
        else -> error("Settings file contains an unsupported preference type.")
    }
