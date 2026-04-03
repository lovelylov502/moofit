package com.mofit.app.tracking.pose

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SquatCounterTest {

    private lateinit var counter: SquatCounter
    private var lastReportedCount: Int = 0

    @Before
    fun setup() {
        lastReportedCount = 0
        counter = SquatCounter(onRepCount = { lastReportedCount = it })
    }

    @Test
    fun `basic counting - STANDING to SQUATTING to STANDING equals 1 rep`() {
        // Start standing (3 frames to confirm)
        repeat(3) { counter.processAngle(170.0) }
        assertEquals(0, counter.repCount)

        // Go to squat (3 frames to confirm)
        repeat(3) { counter.processAngle(80.0) }
        assertEquals(0, counter.repCount) // no count yet, need to stand back up

        // Stand back up (3 frames to confirm)
        repeat(3) { counter.processAngle(170.0) }
        assertEquals(1, counter.repCount)
        assertEquals(1, lastReportedCount)
    }

    @Test
    fun `3-frame filter - 2 frames SQUATTING does not transition`() {
        // Confirm standing
        repeat(3) { counter.processAngle(170.0) }

        // Only 2 frames of squatting — not enough
        repeat(2) { counter.processAngle(80.0) }

        // Back to standing
        repeat(3) { counter.processAngle(170.0) }

        // Should still be 0 because squat was never confirmed
        assertEquals(0, counter.repCount)
    }

    @Test
    fun `reset sets count to 0`() {
        // Complete 1 rep
        repeat(3) { counter.processAngle(170.0) }
        repeat(3) { counter.processAngle(80.0) }
        repeat(3) { counter.processAngle(170.0) }
        assertEquals(1, counter.repCount)

        counter.reset()
        assertEquals(0, counter.repCount)
    }

    @Test
    fun `dead zone angle does not change state`() {
        repeat(3) { counter.processAngle(170.0) }

        // Dead zone (100-160) should not trigger state change
        repeat(5) { counter.processAngle(130.0) }
        repeat(3) { counter.processAngle(170.0) }

        assertEquals(0, counter.repCount)
    }

    @Test
    fun `multiple reps counted correctly`() {
        repeat(3) { counter.processAngle(170.0) }

        repeat(3) {
            repeat(3) { counter.processAngle(80.0) }
            repeat(3) { counter.processAngle(170.0) }
        }

        assertEquals(3, counter.repCount)
        assertEquals(3, lastReportedCount)
    }
}
