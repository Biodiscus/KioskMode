package net.biodiscus.kioskmode.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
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
        }
    }

    private fun toSettings(preferences: Preferences): KioskSettings {
        val defaults = KioskSettings()
        val storedOrientation = preferences[ORIENTATION_KEY]
        return KioskSettings(
            startUrl = preferences[START_URL_KEY] ?: defaults.startUrl,
            orientation = storedOrientation?.let(ScreenOrientation::valueOf) ?: defaults.orientation,
        )
    }

    private companion object {
        val START_URL_KEY = stringPreferencesKey("start_url")
        val ORIENTATION_KEY = stringPreferencesKey("orientation")
    }
}
