package com.mofit.app.tracking.pose

import kotlin.math.abs
import kotlin.math.atan2

enum class SquatState { STANDING, SQUATTING }

class SquatCounter(
    private val onRepCount: (Int) -> Unit = {},
) {
    var repCount: Int = 0
        private set

    private var currentState: SquatState = SquatState.STANDING
    private var pendingState: SquatState = SquatState.STANDING
    private var consecutiveFrames: Int = 0

    fun processAngle(kneeAngle: Double) {
        val detectedState = when {
            kneeAngle > STANDING_THRESHOLD -> SquatState.STANDING
            kneeAngle < SQUATTING_THRESHOLD -> SquatState.SQUATTING
            else -> currentState
        }

        if (detectedState == pendingState) {
            consecutiveFrames++
        } else {
            pendingState = detectedState
            consecutiveFrames = 1
        }

        if (consecutiveFrames >= REQUIRED_FRAMES && pendingState != currentState) {
            val previousState = currentState
            currentState = pendingState
            if (previousState == SquatState.SQUATTING && currentState == SquatState.STANDING) {
                repCount++
                onRepCount(repCount)
            }
        }
    }

    fun reset() {
        repCount = 0
        currentState = SquatState.STANDING
        pendingState = SquatState.STANDING
        consecutiveFrames = 0
    }

    companion object {
        private const val STANDING_THRESHOLD = 160.0
        private const val SQUATTING_THRESHOLD = 100.0
        private const val REQUIRED_FRAMES = 3

        fun calculateKneeAngle(
            hipX: Float, hipY: Float,
            kneeX: Float, kneeY: Float,
            ankleX: Float, ankleY: Float,
        ): Double {
            val angle = Math.toDegrees(
                atan2((ankleY - kneeY).toDouble(), (ankleX - kneeX).toDouble()) -
                    atan2((hipY - kneeY).toDouble(), (hipX - kneeX).toDouble())
            )
            var result = abs(angle)
            if (result > 180) result = 360 - result
            return result
        }
    }
}
