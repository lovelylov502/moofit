package com.mofit.app.tracking.pose

import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark

fun SquatCounter.onPoseDetected(pose: Pose) {
    val leftHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP) ?: return
    val leftKnee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE) ?: return
    val leftAnkle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE) ?: return
    val rightHip = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP) ?: return
    val rightKnee = pose.getPoseLandmark(PoseLandmark.RIGHT_KNEE) ?: return
    val rightAnkle = pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE) ?: return

    val leftAngle = SquatCounter.calculateKneeAngle(
        leftHip.position.x, leftHip.position.y,
        leftKnee.position.x, leftKnee.position.y,
        leftAnkle.position.x, leftAnkle.position.y,
    )
    val rightAngle = SquatCounter.calculateKneeAngle(
        rightHip.position.x, rightHip.position.y,
        rightKnee.position.x, rightKnee.position.y,
        rightAnkle.position.x, rightAnkle.position.y,
    )
    val avgAngle = (leftAngle + rightAngle) / 2.0
    processAngle(avgAngle)
}

fun GestureDetector.onPoseDetected(pose: Pose) {
    val leftWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST) ?: return
    val rightWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST) ?: return
    val nose = pose.getPoseLandmark(PoseLandmark.NOSE) ?: return

    processPositions(leftWrist.position.y, rightWrist.position.y, nose.position.y)
}
