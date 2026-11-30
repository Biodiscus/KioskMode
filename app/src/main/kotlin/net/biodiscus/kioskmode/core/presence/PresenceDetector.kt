package net.biodiscus.kioskmode.core.presence

import kotlinx.coroutines.flow.Flow

internal interface PresenceDetector {
    /** Emits each time someone is seen. Collecting turns the camera on, cancelling the collection turns it off. */
    fun faceSightings(): Flow<Unit>
}
