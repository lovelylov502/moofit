package com.mofit.app.ui.tracking

import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.pose.Pose
import com.mofit.app.tracking.pose.PoseDetectorManager

class PoseAnalyzer(
    private val poseDetectorManager: PoseDetectorManager,
    private val onPoseDetected: (Pose?) -> Unit,
) : ImageAnalysis.Analyzer {

    @androidx.camera.core.ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        poseDetectorManager.analyze(imageProxy, onPoseDetected)
    }
}
