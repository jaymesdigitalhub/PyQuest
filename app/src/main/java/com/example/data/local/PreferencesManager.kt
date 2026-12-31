package com.example.data.local

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.NavTab
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pyQuestDataStore: DataStore<Preferences> by preferencesDataStore(name = "pyquest_prefs")

@Immutable
data class UserSettings(
    val soundEffects: Boolean = true,
    val backgroundMusic: Boolean = false, // Must be OFF by default
    val notifications: Boolean = true,
    val dailyReminders: Boolean = true,
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val BACKGROUND_MUSIC = booleanPreferencesKey("background_music")
        val NOTIFICATIONS = booleanPreferencesKey("notifications")
        val DAILY_REMINDERS = booleanPreferencesKey("daily_reminders")
        val LAST_ACTIVE_TAB = stringPreferencesKey("last_active_tab")
    }

    val settingsFlow: Flow<UserSettings> = context.pyQuestDataStore.data.map { prefs ->
        UserSettings(
            soundEffects = prefs[Keys.SOUND_EFFECTS] ?: true,
            backgroundMusic = prefs[Keys.BACKGROUND_MUSIC] ?: false,
            notifications = prefs[Keys.NOTIFICATIONS] ?: true,
            dailyReminders = prefs[Keys.DAILY_REMINDERS] ?: true,
        )
    }

    val lastActiveTabFlow: Flow<NavTab> = context.pyQuestDataStore.data.map { prefs ->
        val raw = prefs[Keys.LAST_ACTIVE_TAB] ?: NavTab.HOME.name
        NavTab.entries.firstOrNull { it.name == raw } ?: NavTab.HOME
    }

    suspend fun setSoundEffects(enabled: Boolean) {
        context.pyQuestDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setBackgroundMusic(enabled: Boolean) {
        context.pyQuestDataStore.edit { it[Keys.BACKGROUND_MUSIC] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.pyQuestDataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    suspend fun setDailyReminders(enabled: Boolean) {
        context.pyQuestDataStore.edit { it[Keys.DAILY_REMINDERS] = enabled }
    }

    suspend fun setLastActiveTab(tab: NavTab) {
        context.pyQuestDataStore.edit { it[Keys.LAST_ACTIVE_TAB] = tab.name }
    }

    suspend fun resetPreferences() {
        context.pyQuestDataStore.edit { it.clear() }
    }
}
