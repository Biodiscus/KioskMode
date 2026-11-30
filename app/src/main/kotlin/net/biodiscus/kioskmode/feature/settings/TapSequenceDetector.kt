package net.biodiscus.kioskmode.feature.settings

import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

private const val REQUIRED_TAP_COUNT = 5
private val MAX_TIME_BETWEEN_TAPS = 1.seconds

internal class TapSequenceDetector(
    private val requiredTapCount: Int = REQUIRED_TAP_COUNT,
    private val maxTimeBetweenTaps: Duration = MAX_TIME_BETWEEN_TAPS,
    private val timeSource: TimeSource = TimeSource.Monotonic,
) {
    private var tapCount = 0
    private var previousTapMark: TimeMark? = null

    fun registerTapCompletesSequence(): Boolean {
        tapCount = if (isContinuingSequence()) tapCount + 1 else 1
        previousTapMark = timeSource.markNow()

        if (tapCount < requiredTapCount) return false
        tapCount = 0
        return true
    }

    private fun isContinuingSequence(): Boolean {
        val previousMark = previousTapMark ?: return false
        return previousMark.elapsedNow() <= maxTimeBetweenTaps
    }
}
