package net.biodiscus.kioskmode.core.presence

import kotlin.time.Duration

internal class FrameThrottle(private val interval: Duration) {

    private var lastAnalyzedTimestampNanos: Long? = null

    fun shouldAnalyze(frameTimestampNanos: Long): Boolean {
        val lastTimestampNanos = lastAnalyzedTimestampNanos
        val isDue = lastTimestampNanos == null ||
            frameTimestampNanos - lastTimestampNanos >= interval.inWholeNanoseconds
        if (!isDue) return false

        lastAnalyzedTimestampNanos = frameTimestampNanos
        return true
    }
}
