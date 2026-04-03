package com.mofit.app.ui.tracking

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.pose.Pose
import com.mofit.app.tracking.camera.CameraManager
import com.mofit.app.tracking.overlay.PoseOverlay
import com.mofit.app.tracking.pose.PoseDetectorManager
import com.mofit.app.ui.theme.OnSurface

@Composable
fun TrackingScreen() {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasCameraPermission) {
        CameraWithOverlay()
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("카메라 권한이 필요합니다", color = OnSurface)
        }
    }
}

@Composable
private fun CameraWithOverlay() {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraManager = remember { CameraManager() }
    val poseDetectorManager = remember { PoseDetectorManager() }

    var currentPose by remember { mutableStateOf<Pose?>(null) }
    var imageWidth by remember { mutableIntStateOf(640) }
    var imageHeight by remember { mutableIntStateOf(480) }

    DisposableEffect(Unit) {
        onDispose {
            cameraManager.stopCamera()
            poseDetectorManager.close()
        }
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { previewView ->
                    val analyzer = PoseAnalyzer(poseDetectorManager) { pose ->
                        currentPose = pose
                    }
                    cameraManager.startCamera(lifecycleOwner, previewView, analyzer)
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        PoseOverlay(
            pose = currentPose,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            isFrontCamera = true,
            modifier = Modifier.fillMaxSize(),
        )
    }
}
