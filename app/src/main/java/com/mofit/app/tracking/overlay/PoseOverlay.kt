package com.mofit.app.tracking.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import com.mofit.app.ui.theme.Green

private val BODY_CONNECTIONS = listOf(
    // Left arm
    PoseLandmark.LEFT_SHOULDER to PoseLandmark.LEFT_ELBOW,
    PoseLandmark.LEFT_ELBOW to PoseLandmark.LEFT_WRIST,
    // Right arm
    PoseLandmark.RIGHT_SHOULDER to PoseLandmark.RIGHT_ELBOW,
    PoseLandmark.RIGHT_ELBOW to PoseLandmark.RIGHT_WRIST,
    // Torso
    PoseLandmark.LEFT_SHOULDER to PoseLandmark.RIGHT_SHOULDER,
    PoseLandmark.LEFT_SHOULDER to PoseLandmark.LEFT_HIP,
    PoseLandmark.RIGHT_SHOULDER to PoseLandmark.RIGHT_HIP,
    PoseLandmark.LEFT_HIP to PoseLandmark.RIGHT_HIP,
    // Left leg
    PoseLandmark.LEFT_HIP to PoseLandmark.LEFT_KNEE,
    PoseLandmark.LEFT_KNEE to PoseLandmark.LEFT_ANKLE,
    // Right leg
    PoseLandmark.RIGHT_HIP to PoseLandmark.RIGHT_KNEE,
    PoseLandmark.RIGHT_KNEE to PoseLandmark.RIGHT_ANKLE,
)

@Composable
fun PoseOverlay(
    pose: Pose?,
    imageWidth: Int,
    imageHeight: Int,
    isFrontCamera: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (pose == null) return@Canvas

        val scaleX = size.width / imageWidth
        val scaleY = size.height / imageHeight

        fun translateX(x: Float): Float =
            if (isFrontCamera) size.width - x * scaleX else x * scaleX

        fun translateY(y: Float): Float = y * scaleY

        fun landmarkOffset(landmark: PoseLandmark): Offset =
            Offset(translateX(landmark.position.x), translateY(landmark.position.y))

        // Draw connections
        for ((startType, endType) in BODY_CONNECTIONS) {
            val startLandmark = pose.getPoseLandmark(startType) ?: continue
            val endLandmark = pose.getPoseLandmark(endType) ?: continue
            drawLine(
                color = Green,
                start = landmarkOffset(startLandmark),
                end = landmarkOffset(endLandmark),
                strokeWidth = 4f,
            )
        }

        // Draw joint points
        val allLandmarks = pose.allPoseLandmarks
        for (landmark in allLandmarks) {
            drawCircle(
                color = Green,
                radius = 6f,
                center = landmarkOffset(landmark),
            )
        }
    }
}
