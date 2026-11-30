package net.biodiscus.kioskmode.core.pin

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test

internal class PinHasherTest {

    private val pinHasher = PinHasher()

    @Test
    fun `gives the same hash for the same pin and salt`() {
        val salt = pinHasher.createSalt()

        assertArrayEquals(pinHasher.hash("1234", salt), pinHasher.hash("1234", salt))
    }

    @Test
    fun `gives a different hash for a different pin`() {
        val salt = pinHasher.createSalt()

        assertFalse(pinHasher.hash("1234", salt).contentEquals(pinHasher.hash("1235", salt)))
    }

    @Test
    fun `gives a different hash for a different salt`() {
        val hashWithFirstSalt = pinHasher.hash("1234", pinHasher.createSalt())
        val hashWithSecondSalt = pinHasher.hash("1234", pinHasher.createSalt())

        assertFalse(hashWithFirstSalt.contentEquals(hashWithSecondSalt))
    }
}
