package net.biodiscus.kioskmode.core.pin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import java.security.MessageDigest
import java.util.Base64
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

internal class DataStorePinRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val pinHasher: PinHasher,
) : PinRepository {

    override val isPinSet: Flow<Boolean> = dataStore.data.map { preferences -> PIN_HASH_KEY in preferences }

    override suspend fun setPin(pin: String) {
        require(isValidPin(pin)) { "A PIN must be $MIN_PIN_LENGTH to $MAX_PIN_LENGTH digits" }
        val salt = pinHasher.createSalt()
        val hash = hashOffMainThread(pin, salt)
        dataStore.edit { preferences ->
            preferences[PIN_SALT_KEY] = Base64.getEncoder().encodeToString(salt)
            preferences[PIN_HASH_KEY] = Base64.getEncoder().encodeToString(hash)
        }
    }

    override suspend fun clearPin() {
        dataStore.edit { preferences ->
            preferences.remove(PIN_SALT_KEY)
            preferences.remove(PIN_HASH_KEY)
        }
    }

    override suspend fun isCorrect(pin: String): Boolean {
        val preferences = dataStore.data.first()
        val storedSalt = checkNotNull(preferences[PIN_SALT_KEY]) { "No PIN has been set" }
        val storedHash = checkNotNull(preferences[PIN_HASH_KEY]) { "No PIN has been set" }
        val enteredHash = hashOffMainThread(pin, Base64.getDecoder().decode(storedSalt))
        return MessageDigest.isEqual(enteredHash, Base64.getDecoder().decode(storedHash))
    }

    private suspend fun hashOffMainThread(pin: String, salt: ByteArray): ByteArray =
        withContext(Dispatchers.Default) { pinHasher.hash(pin, salt) }

    private companion object {
        val PIN_SALT_KEY = stringPreferencesKey("pin_salt")
        val PIN_HASH_KEY = stringPreferencesKey("pin_hash")
    }
}
