package net.biodiscus.kioskmode.core.pin

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject

private const val HASH_ALGORITHM = "PBKDF2WithHmacSHA256"
private const val HASH_ITERATIONS = 100_000
private const val HASH_BITS = 256
private const val SALT_BYTES = 16

internal class PinHasher @Inject constructor() {

    private val secureRandom = SecureRandom()

    fun createSalt(): ByteArray {
        val salt = ByteArray(SALT_BYTES)
        secureRandom.nextBytes(salt)
        return salt
    }

    fun hash(pin: String, salt: ByteArray): ByteArray {
        val keySpec = PBEKeySpec(pin.toCharArray(), salt, HASH_ITERATIONS, HASH_BITS)
        return SecretKeyFactory.getInstance(HASH_ALGORITHM).generateSecret(keySpec).encoded
    }
}
