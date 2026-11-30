package net.biodiscus.kioskmode.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<KioskSettings> = dataStore.data.map(::toSettings)

    override suspend fun save(settings: KioskSettings) {
        dataStore.edit { preferences ->
            preferences[START_URL_KEY] = settings.startUrl
            preferences[ORIENTATION_KEY] = settings.orientation.name
            preferences[BRIGHTNESS_PERCENT_KEY] = settings.brightnessPercent
            preferences[DARK_DELAY_SECONDS_KEY] = settings.darkDelaySeconds
            preferences[PRESENCE_ENABLED_KEY] = settings.isPresenceEnabled
            preferences[NIGHT_MODE_ENABLED_KEY] = settings.isNightModeEnabled
            preferences[NIGHT_MODE_START_KEY] = settings.nightModeStart.toString()
            preferences[NIGHT_MODE_END_KEY] = settings.nightModeEnd.toString()
            preferences[NIGHT_BRIGHTNESS_PERCENT_KEY] = settings.nightBrightnessPercent
            preferences[API_ENABLED_KEY] = settings.isApiEnabled
            preferences[API_PORT_KEY] = settings.apiPort
        }
    }

    private fun toSettings(preferences: Preferences): KioskSettings {
        val defaults = KioskSettings()
        val storedOrientation = preferences[ORIENTATION_KEY]
        val storedNightModeStart = preferences[NIGHT_MODE_START_KEY]
        val storedNightModeEnd = preferences[NIGHT_MODE_END_KEY]
        return KioskSettings(
            startUrl = preferences[START_URL_KEY] ?: defaults.startUrl,
            orientation = storedOrientation?.let(ScreenOrientation::valueOf) ?: defaults.orientation,
            brightnessPercent = preferences[BRIGHTNESS_PERCENT_KEY] ?: defaults.brightnessPercent,
            darkDelaySeconds = preferences[DARK_DELAY_SECONDS_KEY] ?: defaults.darkDelaySeconds,
            isPresenceEnabled = preferences[PRESENCE_ENABLED_KEY] ?: defaults.isPresenceEnabled,
            isNightModeEnabled = preferences[NIGHT_MODE_ENABLED_KEY] ?: defaults.isNightModeEnabled,
            nightModeStart = storedNightModeStart?.let(LocalTime::parse) ?: defaults.nightModeStart,
            nightModeEnd = storedNightModeEnd?.let(LocalTime::parse) ?: defaults.nightModeEnd,
            nightBrightnessPercent = preferences[NIGHT_BRIGHTNESS_PERCENT_KEY] ?: defaults.nightBrightnessPercent,
            isApiEnabled = preferences[API_ENABLED_KEY] ?: defaults.isApiEnabled,
            apiPort = preferences[API_PORT_KEY] ?: defaults.apiPort,
        )
    }

    private companion object {
        val START_URL_KEY = stringPreferencesKey("start_url")
        val ORIENTATION_KEY = stringPreferencesKey("orientation")
        val BRIGHTNESS_PERCENT_KEY = intPreferencesKey("brightness_percent")
        val DARK_DELAY_SECONDS_KEY = intPreferencesKey("dark_delay_seconds")
        val PRESENCE_ENABLED_KEY = booleanPreferencesKey("presence_enabled")
        val NIGHT_MODE_ENABLED_KEY = booleanPreferencesKey("night_mode_enabled")
        val NIGHT_MODE_START_KEY = stringPreferencesKey("night_mode_start")
        val NIGHT_MODE_END_KEY = stringPreferencesKey("night_mode_end")
        val NIGHT_BRIGHTNESS_PERCENT_KEY = intPreferencesKey("night_brightness_percent")
        val API_ENABLED_KEY = booleanPreferencesKey("api_enabled")
        val API_PORT_KEY = intPreferencesKey("api_port")
    }
}
