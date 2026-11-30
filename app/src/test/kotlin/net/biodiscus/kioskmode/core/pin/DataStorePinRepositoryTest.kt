package net.biodiscus.kioskmode.core.pin

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
internal class DataStorePinRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun TestScope.createRepository(): DataStorePinRepository {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(temporaryFolder.root, "pin.preferences_pb") },
        )
        return DataStorePinRepository(dataStore, PinHasher())
    }

    @Test
    fun `has no pin before one was chosen`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()

        assertFalse(repository.isPinSet.first())
    }

    @Test
    fun `has a pin once one was chosen`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()

        repository.setPin("1234")

        assertTrue(repository.isPinSet.first())
    }

    @Test
    fun `has no pin after it was cleared`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()
        repository.setPin("1234")

        repository.clearPin()

        assertFalse(repository.isPinSet.first())
    }

    @Test
    fun `accepts the pin that was chosen`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()
        repository.setPin("1234")

        assertTrue(repository.isCorrect("1234"))
    }

    @Test
    fun `rejects another pin than the one that was chosen`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()
        repository.setPin("1234")

        assertFalse(repository.isCorrect("4321"))
    }

    @Test
    fun `refuses to store a pin that is not valid`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository()

        val result = runCatching { repository.setPin("12") }

        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }
}
