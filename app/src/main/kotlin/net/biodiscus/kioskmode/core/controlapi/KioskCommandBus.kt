package net.biodiscus.kioskmode.core.controlapi

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

private const val COMMAND_BUFFER_SIZE = 8

internal enum class ScreenCommand {
    WAKE,
    DARKEN,
}

@Singleton
internal class KioskCommandBus @Inject constructor() {

    private val screenCommandFlow = MutableSharedFlow<ScreenCommand>(extraBufferCapacity = COMMAND_BUFFER_SIZE)
    private val reloadRequestFlow = MutableSharedFlow<Unit>(extraBufferCapacity = COMMAND_BUFFER_SIZE)

    val screenCommands: Flow<ScreenCommand> = screenCommandFlow
    val reloadRequests: Flow<Unit> = reloadRequestFlow

    suspend fun send(command: ScreenCommand) = screenCommandFlow.emit(command)

    suspend fun requestReload() = reloadRequestFlow.emit(Unit)
}
