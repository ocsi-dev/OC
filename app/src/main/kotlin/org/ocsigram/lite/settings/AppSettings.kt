package org.ocsigram.lite.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.ocsigram.lite.BuildConfig

private val Context.analyticsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "ocsigram-settings",
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

enum class SwipeAction {
    PIN,
    READ,
    ARCHIVE,
    MUTE,
    DELETE,
    FOLDERS,
}

class AppSettings(context: Context) {
    private val dataStore = context.applicationContext.analyticsDataStore
    private val analyticsEnabledKey = booleanPreferencesKey("analytics_enabled")
    private val welcomeShownKey = booleanPreferencesKey("welcome_shown")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val leftSwipeActionKey = stringPreferencesKey("left_swipe_action")
    private val rightSwipeActionKey = stringPreferencesKey("right_swipe_action")

    val analyticsEnabled: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[analyticsEnabledKey] ?: BuildConfig.ANALYTICS_DEFAULT_ENABLED
    }
    val welcomeShown: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[welcomeShownKey] ?: false
    }
    val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        when (preferences[themeModeKey]) {
            "LIGHT" -> ThemeMode.LIGHT
            "DARK" -> ThemeMode.DARK
            else -> ThemeMode.SYSTEM
        }
    }
    val leftSwipeAction: Flow<SwipeAction> = dataStore.data.map { preferences ->
        SwipeAction.entries.firstOrNull { it.name == preferences[leftSwipeActionKey] }
            ?: SwipeAction.ARCHIVE
    }
    val rightSwipeAction: Flow<SwipeAction> = dataStore.data.map { preferences ->
        SwipeAction.entries.firstOrNull { it.name == preferences[rightSwipeActionKey] }
            ?: SwipeAction.PIN
    }

    suspend fun setAnalyticsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[analyticsEnabledKey] = enabled
        }
    }

    suspend fun setWelcomeShown(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[welcomeShownKey] = enabled
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[themeModeKey] = mode.name
        }
    }

    suspend fun setSwipeActions(left: SwipeAction, right: SwipeAction) {
        dataStore.edit { preferences ->
            preferences[leftSwipeActionKey] = left.name
            preferences[rightSwipeActionKey] = right.name
        }
    }
}
