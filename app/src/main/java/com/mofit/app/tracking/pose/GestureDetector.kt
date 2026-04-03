package com.mofit.app.tracking.pose

class GestureDetector(
    private val holdDurationMs: Long = 2000L,
    private val onGestureDetected: () -> Unit,
) {
    @Volatile
    var progress: Float = 0f
        private set

    private var holdStartTime: Long = 0L
    private var isHolding: Boolean = false
    private var triggered: Boolean = false

    fun processPositions(
        leftWristY: Float,
        rightWristY: Float,
        noseY: Float,
        currentTimeMs: Long = System.currentTimeMillis(),
    ) {
        val bothHandsUp = leftWristY < noseY && rightWristY < noseY

        if (!bothHandsUp) {
            isHolding = false
            holdStartTime = 0L
            progress = 0f
            triggered = false
            return
        }

        if (triggered) {
            progress = 1f
            return
        }

        if (!isHolding) {
            isHolding = true
            holdStartTime = currentTimeMs
        }

        val elapsed = currentTimeMs - holdStartTime
        progress = (elapsed.toFloat() / holdDurationMs).coerceIn(0f, 1f)

        if (elapsed >= holdDurationMs) {
            triggered = true
            progress = 1f
            onGestureDetected()
        }
    }

    fun reset() {
        isHolding = false
        holdStartTime = 0L
        progress = 0f
        triggered = false
    }
}
