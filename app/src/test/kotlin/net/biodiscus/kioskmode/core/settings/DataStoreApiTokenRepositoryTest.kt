package net.biodiscus.kioskmode.core.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
internal class DataStoreApiTokenRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun TestScope.createRepository(fileName: String): DataStoreApiTokenRepository {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(temporaryFolder.root, fileName) },
        )
        return DataStoreApiTokenRepository(dataStore)
    }

    @Test
    fun `generates a token of 32 hexadecimal characters`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository("first.preferences_pb")

        val token = repository.getToken()

        assertTrue(token.matches(Regex("[0-9a-f]{32}")))
    }

    @Test
    fun `keeps giving the token it generated first`() = runTest(UnconfinedTestDispatcher()) {
        val repository = createRepository("first.preferences_pb")
        val firstToken = repository.getToken()

        assertEquals(firstToken, repository.getToken())
    }

    @Test
    fun `generates a different token for each tablet`() = runTest(UnconfinedTestDispatcher()) {
        val firstToken = createRepository("first.preferences_pb").getToken()
        val secondToken = createRepository("second.preferences_pb").getToken()

        assertNotEquals(firstToken, secondToken)
    }
}
