package net.biodiscus.kioskmode.feature.settings

import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

internal class TapSequenceDetectorTest {

    private val timeSource = TestTimeSource()
    private val detector = TapSequenceDetector(
        requiredTapCount = 3,
        maxTimeBetweenTaps = 500.milliseconds,
        timeSource = timeSource,
    )

    @Test
    fun `completes the sequence on the last required tap`() {
        assertFalse(detector.registerTapCompletesSequence())
        assertFalse(detector.registerTapCompletesSequence())

        assertTrue(detector.registerTapCompletesSequence())
    }

    @Test
    fun `starts over when the taps are too far apart`() {
        detector.registerTapCompletesSequence()
        detector.registerTapCompletesSequence()
        timeSource += 1.seconds

        assertFalse(detector.registerTapCompletesSequence())
    }

    @Test
    fun `needs a full new sequence after one completed`() {
        repeat(3) { detector.registerTapCompletesSequence() }

        assertFalse(detector.registerTapCompletesSequence())
    }

    @Test
    fun `keeps counting while each tap follows the previous one in time`() {
        detector.registerTapCompletesSequence()
        timeSource += 400.milliseconds
        detector.registerTapCompletesSequence()
        timeSource += 400.milliseconds

        assertTrue(detector.registerTapCompletesSequence())
    }
}
