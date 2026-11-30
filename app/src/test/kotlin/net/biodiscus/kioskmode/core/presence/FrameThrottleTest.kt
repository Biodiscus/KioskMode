package net.biodiscus.kioskmode.core.presence

import kotlin.time.Duration.Companion.milliseconds
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class FrameThrottleTest {

    private val throttle = FrameThrottle(interval = 500.milliseconds)

    @Test
    fun `analyzes the first frame`() {
        assertTrue(throttle.shouldAnalyze(frameTimestampNanos = 1_000_000_000))
    }

    @Test
    fun `skips a frame that arrives before the interval has passed`() {
        throttle.shouldAnalyze(frameTimestampNanos = 1_000_000_000)

        assertFalse(throttle.shouldAnalyze(frameTimestampNanos = 1_499_999_999))
    }

    @Test
    fun `analyzes a frame that arrives when the interval has passed`() {
        throttle.shouldAnalyze(frameTimestampNanos = 1_000_000_000)

        assertTrue(throttle.shouldAnalyze(frameTimestampNanos = 1_500_000_000))
    }

    @Test
    fun `counts the interval from the last analyzed frame, not from skipped ones`() {
        throttle.shouldAnalyze(frameTimestampNanos = 1_000_000_000)
        throttle.shouldAnalyze(frameTimestampNanos = 1_400_000_000)

        assertTrue(throttle.shouldAnalyze(frameTimestampNanos = 1_500_000_000))
    }
}
