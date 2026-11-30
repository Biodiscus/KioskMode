package net.biodiscus.kioskmode.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import net.biodiscus.kioskmode.core.presence.PresenceDetector

internal class FakePresenceDetector : PresenceDetector {

    private val sightings = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    var isCameraOn = false
        private set

    override fun faceSightings(): Flow<Unit> = sightings
        .onStart { isCameraOn = true }
        .onCompletion { isCameraOn = false }

    fun seeFace() {
        sightings.tryEmit(Unit)
    }
}
