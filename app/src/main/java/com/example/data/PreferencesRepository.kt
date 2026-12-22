package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.offerWorldPrefs by preferencesDataStore(name = "offer_world_prefs")

data class UserPrefs(
    val displayName: String = "Offer Explorer",
    val language: String = "en",
    val city: String = "Nationwide",
    val detectedArea: String = "",
    val locationMode: String = "NEAR_ME",
    val notificationsEnabled: Boolean = true,
    val lastSyncMillis: Long = 0L,
    val metaGraphToken: String = "",
    val socialPageIds: String = ""
)

class PreferencesRepository(private val context: Context) {
    private val keyDisplayName = stringPreferencesKey("display_name")
    private val keyLanguage = stringPreferencesKey("preferred_language")
    private val keyCity = stringPreferencesKey("preferred_city")
    private val keyArea = stringPreferencesKey("detected_area")
    private val keyLocationMode = stringPreferencesKey("location_filter_mode")
    private val keyNotifications = booleanPreferencesKey("notifications_enabled")
    private val keyLastSync = longPreferencesKey("last_live_sync_millis")
    private val keyMetaToken = stringPreferencesKey("meta_graph_token")
    private val keySocialPageIds = stringPreferencesKey("social_page_ids")

    val prefsFlow: Flow<UserPrefs> = context.offerWorldPrefs.data.map { prefs ->
        UserPrefs(
            displayName = prefs[keyDisplayName]?.takeIf { it.isNotBlank() } ?: "Offer Explorer",
            language = prefs[keyLanguage] ?: "en",
            city = prefs[keyCity] ?: "Nationwide",
            detectedArea = prefs[keyArea].orEmpty(),
            locationMode = prefs[keyLocationMode] ?: "NEAR_ME",
            notificationsEnabled = prefs[keyNotifications] ?: true,
            lastSyncMillis = prefs[keyLastSync] ?: 0L,
            metaGraphToken = prefs[keyMetaToken].orEmpty(),
            socialPageIds = prefs[keySocialPageIds].orEmpty()
        )
    }

    suspend fun setDisplayName(name: String) {
        val cleaned = name.trim().ifBlank { "Offer Explorer" }.take(60)
        context.offerWorldPrefs.edit { it[keyDisplayName] = cleaned }
    }

    suspend fun setLanguage(language: String) {
        val safe = if (language == "bn") "bn" else "en"
        context.offerWorldPrefs.edit { it[keyLanguage] = safe }
    }

    suspend fun setCity(city: String, area: String = "") {
        context.offerWorldPrefs.edit {
            it[keyCity] = city.ifBlank { "Nationwide" }
            it[keyArea] = area.trim().take(80)
        }
    }

    suspend fun setLocationMode(mode: String) {
        val safe = if (mode in setOf("NEAR_ME", "LOCAL_ONLY", "ALL_ONLINE")) mode else "NEAR_ME"
        context.offerWorldPrefs.edit { it[keyLocationMode] = safe }
    }

    suspend fun setLastSyncMillis(millis: Long) {
        context.offerWorldPrefs.edit { it[keyLastSync] = millis }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.offerWorldPrefs.edit { it[keyNotifications] = enabled }
    }

    suspend fun saveSocialApiConfig(token: String, pageIds: String) {
        context.offerWorldPrefs.edit {
            it[keyMetaToken] = token.trim().take(512)
            it[keySocialPageIds] = pageIds.trim().take(512)
        }
    }
}
