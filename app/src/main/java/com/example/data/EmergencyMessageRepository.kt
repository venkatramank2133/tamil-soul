package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tamil_soul_os_prefs")

class EmergencyMessageRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val SAVED_MESSAGES = stringPreferencesKey("saved_messages_json")
        val SHIELD_ENABLED = booleanPreferencesKey("shield_enabled")
        val PMR_CHANNEL = stringPreferencesKey("pmr_channel")
    }

    val messagesFlow: Flow<List<EmergencyMessage>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.SAVED_MESSAGES]
        if (raw.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching { json.decodeFromString<List<EmergencyMessage>>(raw) }
                .getOrDefault(emptyList())
        }
    }

    val shieldEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.SHIELD_ENABLED] ?: false
    }

    val selectedChannelFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.PMR_CHANNEL]?.toIntOrNull()?.coerceIn(1, 16) ?: 8
    }

    suspend fun saveMessage(text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_MESSAGES]?.let { raw ->
                runCatching { json.decodeFromString<List<EmergencyMessage>>(raw) }.getOrNull()
            } ?: emptyList()

            val updated = listOf(
                EmergencyMessage(
                    id = UUID.randomUUID().toString(),
                    text = trimmed,
                    timestampMillis = System.currentTimeMillis()
                )
            ) + current
            prefs[Keys.SAVED_MESSAGES] = json.encodeToString(updated)
        }
    }

    suspend fun deleteMessage(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_MESSAGES]?.let { raw ->
                runCatching { json.decodeFromString<List<EmergencyMessage>>(raw) }.getOrNull()
            } ?: emptyList()
            val updated = current.filterNot { it.id == id }
            prefs[Keys.SAVED_MESSAGES] = json.encodeToString(updated)
        }
    }

    suspend fun setShieldEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SHIELD_ENABLED] = enabled
        }
    }

    suspend fun setSelectedChannel(channel: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PMR_CHANNEL] = channel.coerceIn(1, 16).toString()
        }
    }
}
