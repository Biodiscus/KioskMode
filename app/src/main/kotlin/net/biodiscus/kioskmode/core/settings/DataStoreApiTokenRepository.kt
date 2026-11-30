package net.biodiscus.kioskmode.core.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.security.SecureRandom
import javax.inject.Inject

private const val TOKEN_BYTE_COUNT = 16

internal class DataStoreApiTokenRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ApiTokenRepository {

    override suspend fun getToken(): String {
        val preferences = dataStore.edit { preferences ->
            if (API_TOKEN_KEY !in preferences) preferences[API_TOKEN_KEY] = generateToken()
        }
        return checkNotNull(preferences[API_TOKEN_KEY])
    }

    private fun generateToken(): String {
        val bytes = ByteArray(TOKEN_BYTE_COUNT)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }

    private companion object {
        val API_TOKEN_KEY = stringPreferencesKey("api_token")
    }
}
