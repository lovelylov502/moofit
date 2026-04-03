package com.mofit.app.tracking.pose

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class GestureDetectorTest {

    private var gestureTriggered: Boolean = false
    private lateinit var detector: GestureDetector

    @Before
    fun setup() {
        gestureTriggered = false
        detector = GestureDetector(
            holdDurationMs = 2000L,
            onGestureDetected = { gestureTriggered = true },
        )
    }

    @Test
    fun `triggers after 2 seconds hold`() {
        val startTime = 1000L

        // Both hands above nose, hold for 2 seconds
        detector.processPositions(50f, 50f, 200f, startTime)
        assertEquals(false, gestureTriggered)

        detector.processPositions(50f, 50f, 200f, startTime + 1000L)
        assertEquals(false, gestureTriggered)

        detector.processPositions(50f, 50f, 200f, startTime + 2000L)
        assertEquals(true, gestureTriggered)
        assertEquals(1f, detector.progress)
    }

    @Test
    fun `resets when hands drop mid-hold`() {
        val startTime = 1000L

        // Start holding
        detector.processPositions(50f, 50f, 200f, startTime)
        detector.processPositions(50f, 50f, 200f, startTime + 1000L)
        assertEquals(false, gestureTriggered)
        assertTrue(detector.progress > 0f)

        // Drop hands (wrist y > nose y)
        detector.processPositions(300f, 300f, 200f, startTime + 1200L)
        assertEquals(0f, detector.progress)
        assertEquals(false, gestureTriggered)

        // Raise again — timer restarts
        detector.processPositions(50f, 50f, 200f, startTime + 1500L)
        detector.processPositions(50f, 50f, 200f, startTime + 3000L)
        assertEquals(false, gestureTriggered) // only 1500ms elapsed since re-raise

        detector.processPositions(50f, 50f, 200f, startTime + 3500L)
        assertEquals(true, gestureTriggered)
    }

    @Test
    fun `does not trigger with only one hand raised`() {
        val startTime = 1000L

        // Only left hand up
        detector.processPositions(50f, 300f, 200f, startTime)
        detector.processPositions(50f, 300f, 200f, startTime + 3000L)
        assertEquals(false, gestureTriggered)
        assertEquals(0f, detector.progress)

        // Only right hand up
        detector.processPositions(300f, 50f, 200f, startTime + 4000L)
        detector.processPositions(300f, 50f, 200f, startTime + 7000L)
        assertEquals(false, gestureTriggered)
        assertEquals(0f, detector.progress)
    }

    @Test
    fun `cooldown prevents double trigger without dropping hands`() {
        val startTime = 1000L

        // Trigger once
        detector.processPositions(50f, 50f, 200f, startTime)
        detector.processPositions(50f, 50f, 200f, startTime + 2000L)
        assertEquals(true, gestureTriggered)

        // Reset flag to detect second trigger
        gestureTriggered = false

        // Keep holding — should not trigger again
        detector.processPositions(50f, 50f, 200f, startTime + 4000L)
        assertEquals(false, gestureTriggered)
    }

    @Test
    fun `reset clears all state`() {
        detector.processPositions(50f, 50f, 200f, 1000L)
        detector.processPositions(50f, 50f, 200f, 3000L)
        assertEquals(true, gestureTriggered)

        detector.reset()
        assertEquals(0f, detector.progress)

        gestureTriggered = false
        detector.processPositions(50f, 50f, 200f, 5000L)
        assertEquals(false, gestureTriggered)
    }

    @Test
    fun `progress reports correctly during hold`() {
        detector.processPositions(50f, 50f, 200f, 0L)
        assertEquals(0f, detector.progress)

        detector.processPositions(50f, 50f, 200f, 1000L)
        assertEquals(0.5f, detector.progress)

        detector.processPositions(50f, 50f, 200f, 1500L)
        assertEquals(0.75f, detector.progress)
    }
}
