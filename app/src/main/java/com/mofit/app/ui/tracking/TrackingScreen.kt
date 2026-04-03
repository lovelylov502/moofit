package com.mofit.app.ui.tracking

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import com.mofit.app.tracking.camera.CameraManager
import com.mofit.app.tracking.overlay.PoseOverlay
import com.mofit.app.tracking.pose.PoseDetectorManager
import com.mofit.app.tracking.pose.SquatCounter
import com.mofit.app.ui.theme.Background
import com.mofit.app.ui.theme.Green
import com.mofit.app.ui.theme.OnSurface
import com.mofit.app.ui.theme.OnSurfaceVariant
import com.mofit.app.ui.theme.Red
import com.mofit.app.ui.theme.Surface
import com.mofit.app.util.formatSecondsToMmSs

@Composable
fun TrackingScreen(
    viewModel: TrackingViewModel = hiltViewModel(),
    onNavigateToSummary: (Long) -> Unit = {},
    onNavigateBack: () -> Unit = {},
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) permissionDenied = true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (hasCameraPermission) {
        TrackingContent(viewModel = viewModel, onNavigateToSummary = onNavigateToSummary)
    } else if (permissionDenied) {
        CameraPermissionDeniedScreen(
            onGoToSettings = {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            },
            onGoBack = onNavigateBack,
        )
    } else {
        Box(Modifier.fillMaxSize().background(Background), contentAlignment = Alignment.Center) {
            Text("카메라 권한 확인 중...", color = OnSurfaceVariant)
        }
    }
}

@Composable
private fun CameraPermissionDeniedScreen(
    onGoToSettings: () -> Unit,
    onGoBack: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Text(
                text = "카메라 권한이 필요합니다",
                color = OnSurface,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "스쿼트 자세를 감지하기 위해\n카메라가 필요해요",
                color = OnSurfaceVariant,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onGoToSettings,
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("설정으로 이동", color = Background, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onGoBack,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("돌아가기", color = OnSurface, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun TrackingContent(
    viewModel: TrackingViewModel,
    onNavigateToSummary: (Long) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraManager = remember { CameraManager() }
    val poseDetectorManager = remember { PoseDetectorManager() }
    val uiState by viewModel.uiState.collectAsState()

    var currentPose by remember { mutableStateOf<Pose?>(null) }
    var imageWidth by remember { mutableIntStateOf(640) }
    var imageHeight by remember { mutableIntStateOf(480) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            cameraManager.stopCamera()
            poseDetectorManager.close()
        }
    }

    if (cameraError != null) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Background),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "카메라를 시작할 수 없습니다\n$cameraError",
                color = OnSurfaceVariant,
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        // Layer 1: Camera preview
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { previewView ->
                    try {
                        val analyzer = PoseAnalyzer(poseDetectorManager) { pose ->
                            currentPose = pose
                            if (pose != null) {
                                processPose(pose, uiState.trackingState, viewModel)
                            }
                        }
                        cameraManager.startCamera(lifecycleOwner, previewView, analyzer)
                    } catch (e: Exception) {
                        cameraError = e.localizedMessage ?: "알 수 없는 오류"
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Layer 2: Pose overlay
        PoseOverlay(
            pose = currentPose,
            imageWidth = imageWidth,
            imageHeight = imageHeight,
            isFrontCamera = true,
            modifier = Modifier.fillMaxSize(),
        )

        // Layer 3: UI overlay
        TrackingOverlay(
            uiState = uiState,
            onConfirmWeight = { viewModel.confirmWeight(it) },
            onEndSet = { viewModel.endSet() },
            onTogglePause = { viewModel.togglePause() },
            onEndWorkout = { viewModel.endWorkout(onNavigateToSummary) },
        )
    }
}

private fun processPose(pose: Pose, state: TrackingState, viewModel: TrackingViewModel) {
    when (state) {
        TrackingState.WAITING, TrackingState.RESTING, TrackingState.DETECTING -> {
            val leftWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)
            val rightWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)
            val nose = pose.getPoseLandmark(PoseLandmark.NOSE)
            if (leftWrist != null && rightWrist != null && nose != null) {
                viewModel.gestureDetector.processPositions(
                    leftWristY = leftWrist.position.y,
                    rightWristY = rightWrist.position.y,
                    noseY = nose.position.y,
                )
                viewModel.onGestureProgress(viewModel.gestureDetector.progress)
            }
        }
        TrackingState.COUNTING -> {
            val leftHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
            val leftKnee = pose.getPoseLandmark(PoseLandmark.LEFT_KNEE)
            val leftAnkle = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)
            if (leftHip != null && leftKnee != null && leftAnkle != null) {
                val angle = SquatCounter.calculateKneeAngle(
                    leftHip.position.x, leftHip.position.y,
                    leftKnee.position.x, leftKnee.position.y,
                    leftAnkle.position.x, leftAnkle.position.y,
                )
                viewModel.squatCounter.processAngle(angle)
            }
        }
        TrackingState.PAUSED -> {
            val leftWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)
            val rightWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)
            val nose = pose.getPoseLandmark(PoseLandmark.NOSE)
            if (leftWrist != null && rightWrist != null && nose != null) {
                val bothUp = leftWrist.position.y < nose.position.y && rightWrist.position.y < nose.position.y
                if (bothUp) viewModel.togglePause()
            }
        }
        else -> {}
    }
}

@Composable
private fun TrackingOverlay(
    uiState: TrackingUiState,
    onConfirmWeight: (Double) -> Unit,
    onEndSet: () -> Unit,
    onTogglePause: () -> Unit,
    onEndWorkout: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        when (uiState.trackingState) {
            TrackingState.WEIGHT_INPUT -> WeightInputOverlay(onConfirmWeight)
            TrackingState.WAITING -> WaitingOverlay(uiState.currentSet)
            TrackingState.DETECTING -> DetectingOverlay(uiState.currentSet, uiState.gestureProgress)
            TrackingState.COUNTDOWN -> CountdownOverlay(uiState.currentSet, uiState.countdownValue)
            TrackingState.COUNTING -> CountingOverlay(uiState, onEndSet, onTogglePause, onEndWorkout)
            TrackingState.RESTING -> RestingOverlay(uiState, onEndWorkout)
            TrackingState.PAUSED -> PausedOverlay(onTogglePause, onEndWorkout)
        }
    }
}

@Composable
private fun WeightInputOverlay(onConfirmWeight: (Double) -> Unit) {
    var weightKg by remember { mutableStateOf(0f) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Background.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Text("중량 설정", color = OnSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(32.dp))
            Text(
                text = if (weightKg == 0f) "맨몸" else "${weightKg.toInt()}kg",
                color = Green,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(24.dp))
            Slider(
                value = weightKg,
                onValueChange = { weightKg = (it / 5).toInt() * 5f },
                valueRange = 0f..200f,
                steps = 39,
                colors = SliderDefaults.colors(
                    thumbColor = Green,
                    activeTrackColor = Green,
                    inactiveTrackColor = OnSurfaceVariant.copy(alpha = 0.3f),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("0kg", color = OnSurfaceVariant, fontSize = 12.sp)
                Text("200kg", color = OnSurfaceVariant, fontSize = 12.sp)
            }
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = { onConfirmWeight(weightKg.toDouble()) },
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text("확인", color = Background, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WaitingOverlay(currentSet: Int) {
    Box(Modifier.fillMaxSize()) {
        Text(
            text = "세트 $currentSet",
            color = OnSurface,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(
                text = "양손을 머리 위로\n올려 시작하세요",
                color = OnSurface,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "밝은 곳에서 사용하면 더 정확해요",
                color = OnSurfaceVariant,
                fontSize = 14.sp,
            )
        }
    }
}

@Composable
private fun DetectingOverlay(currentSet: Int, progress: Float) {
    Box(Modifier.fillMaxSize()) {
        Text(
            text = "세트 $currentSet",
            color = OnSurface,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp),
        )
        Box(Modifier.align(Alignment.Center)) {
            CircularProgressIndicator(
                progress = { progress },
                color = Green,
                trackColor = OnSurfaceVariant.copy(alpha = 0.3f),
                strokeWidth = 8.dp,
                modifier = Modifier.size(120.dp),
            )
        }
    }
}

@Composable
private fun CountdownOverlay(currentSet: Int, value: Int) {
    Box(Modifier.fillMaxSize()) {
        Text(
            text = "세트 $currentSet",
            color = OnSurface,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp),
        )
        Text(
            text = "$value",
            color = Green,
            fontSize = 120.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

@Composable
private fun CountingOverlay(
    uiState: TrackingUiState,
    onEndSet: () -> Unit,
    onTogglePause: () -> Unit,
    onEndWorkout: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onTogglePause() }
    ) {
        // Top: set & time
        Text(
            text = "세트 ${uiState.currentSet} · ${formatSecondsToMmSs(uiState.elapsedSeconds)}",
            color = OnSurface,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp),
        )

        // Center: rep count
        Text(
            text = "${uiState.currentReps}",
            color = Green,
            fontSize = 120.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Center),
        )

        // Bottom buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            OutlinedButton(
                onClick = onEndSet,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("세트 종료", color = OnSurface)
            }
            OutlinedButton(
                onClick = onTogglePause,
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("일시중지", color = OnSurface)
            }
            Button(
                onClick = onEndWorkout,
                colors = ButtonDefaults.buttonColors(containerColor = Red),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text("운동 종료", color = OnSurface)
            }
        }
    }
}

@Composable
private fun RestingOverlay(uiState: TrackingUiState, onEndWorkout: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Text(
            text = "휴식 중",
            color = OnSurface,
            fontSize = 18.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp),
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(
                text = formatSecondsToMmSs(uiState.restSeconds),
                color = OnSurface,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "양손을 올려 다음 세트 시작",
                color = OnSurfaceVariant,
                fontSize = 18.sp,
            )
        }

        Button(
            onClick = onEndWorkout,
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
        ) {
            Text("운동 종료", color = OnSurface)
        }
    }
}

@Composable
private fun PausedOverlay(onTogglePause: () -> Unit, onEndWorkout: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Background.copy(alpha = 0.7f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onTogglePause() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(
                text = "일시중지",
                color = OnSurface,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "터치하여 재개",
                color = OnSurfaceVariant,
                fontSize = 18.sp,
            )
        }

        Button(
            onClick = onEndWorkout,
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
        ) {
            Text("운동 종료", color = OnSurface)
        }
    }
}
