# Phase 5: Tracking — Camera & Pose Detection

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/code-architecture.md` — tracking/ 구조 (camera/, pose/, overlay/)
- `docs/adr.md` — ADR-002 (ML Kit Pose Detection 단일 사용)
- `docs/flow.md` — 운동 트래킹 진입 (카메라 권한)
- `docs/prd.md` — 제약조건, 리스크 (다크 환경)

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/build.gradle.kts` — CameraX, ML Kit Pose 의존성 확인
- `app/src/main/AndroidManifest.xml` — CAMERA 권한
- `app/src/main/java/com/mofit/app/ui/theme/` — 색상

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

이 phase에서는 카메라 표시 + 포즈 감지 + 관절 오버레이만 구현한다. 스쿼트 카운팅/제스처 감지는 Phase 6에서, UI 상태 전환은 Phase 7에서 구현한다.

### 1. CameraManager

`app/src/main/java/com/mofit/app/tracking/camera/CameraManager.kt`:

- CameraX를 사용하여 **전면 카메라** 프리뷰를 설정하는 클래스
- `startCamera(lifecycleOwner, previewView, imageAnalyzer)`: Preview + ImageAnalysis UseCase 바인딩
- `stopCamera()`: ProcessCameraProvider unbindAll
- ImageAnalysis: `STRATEGY_KEEP_ONLY_LATEST`, 해상도 640x480 정도
- 전면 카메라: `CameraSelector.DEFAULT_FRONT_CAMERA`

### 2. PoseDetectorManager

`app/src/main/java/com/mofit/app/tracking/pose/PoseDetectorManager.kt`:

- ML Kit PoseDetector 초기화 (번들 모델: `PoseDetection.getClient(AccuratePoseDetectorOptions)`)
- `analyze(imageProxy: ImageProxy, onResult: (Pose?) -> Unit)`: ImageProxy를 InputImage로 변환 후 PoseDetector.process() 호출
- 결과 Pose 객체에서 33개 관절(PoseLandmark) 좌표 추출 가능
- ImageProxy는 반드시 close() 호출 (finally 블록에서)

### 3. PoseAnalyzer (ImageAnalysis.Analyzer)

`app/src/main/java/com/mofit/app/ui/tracking/PoseAnalyzer.kt`:

- `ImageAnalysis.Analyzer` 구현
- `analyze(imageProxy)` 에서 PoseDetectorManager.analyze() 호출
- 결과 Pose를 콜백으로 전달 (UI에서 오버레이 + 로직에서 카운팅/제스처에 사용)

### 4. PoseOverlay

`app/src/main/java/com/mofit/app/tracking/overlay/PoseOverlay.kt`:

- Compose Canvas 기반 오버레이 Composable
- `PoseOverlay(pose: Pose?, imageWidth: Int, imageHeight: Int, isFrontCamera: Boolean)`
- 관절 포인트: 작은 원(Green #4CD964)으로 표시
- 관절 연결선: 주요 연결만 (어깨-팔꿈치-손목, 엉덩이-무릎-발목, 어깨-엉덩이)
- **좌표 변환 중요**: 전면 카메라이므로 x좌표를 미러링해야 한다. `translatedX = viewWidth - (landmark.position.x * scaleFactor)`
- scaleFactor: 이미지 크기와 뷰 크기 비율로 계산

### 5. 테스트용 임시 화면

Phase 7에서 본격 UI를 만들지만, 이 phase의 AC 검증을 위해 간단한 테스트 Composable을 만들어라:

`app/src/main/java/com/mofit/app/ui/tracking/TrackingScreen.kt` (임시):
- CameraX Preview 표시
- PoseOverlay를 Preview 위에 오버레이
- 포즈 감지 결과를 상태로 관리
- NavGraph의 `Screen.Tracking` route에 연결

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 5 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- 스쿼트 카운팅 로직을 넣지 마라. Phase 6에서 구현한다.
- 제스처 감지(양손 올리기)를 넣지 마라. Phase 6에서 구현한다.
- 카메라 권한 요청 UI는 Phase 11(polish)에서 다듬는다. 이 phase에서는 `rememberLauncherForActivityResult`로 기본 권한 요청만.
- ML Kit Pose Detection은 반드시 **번들 모델**을 사용하라 (`com.google.mlkit:pose-detection`, 다운로드 모델인 `pose-detection-accurate`가 아님).
- ImageProxy를 close하지 않으면 카메라가 멈춘다. 반드시 finally에서 close.
- 전면 카메라 미러링 처리를 빠뜨리지 마라.
