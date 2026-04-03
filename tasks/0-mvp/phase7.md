# Phase 7: Tracking UI

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 운동 트래킹 상세 (6개 상태, 중량 입력, 하단 버튼)
- `docs/prd.md` — 핵심 작동 흐름
- `docs/code-architecture.md` — ui/tracking/ 구조

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/tracking/camera/CameraManager.kt`
- `app/src/main/java/com/mofit/app/tracking/pose/PoseDetectorManager.kt`
- `app/src/main/java/com/mofit/app/tracking/pose/SquatCounter.kt`
- `app/src/main/java/com/mofit/app/tracking/pose/GestureDetector.kt`
- `app/src/main/java/com/mofit/app/tracking/overlay/PoseOverlay.kt`
- `app/src/main/java/com/mofit/app/ui/tracking/TrackingScreen.kt` (Phase 5 임시 화면)
- `app/src/main/java/com/mofit/app/ui/tracking/PoseAnalyzer.kt`
- `app/src/main/java/com/mofit/app/data/repository/WorkoutRepository.kt`

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

Phase 5의 임시 TrackingScreen을 완전히 교체한다.

### 1. TrackingViewModel

`app/src/main/java/com/mofit/app/ui/tracking/TrackingViewModel.kt`:

**상태:**
```kotlin
enum class TrackingState {
    WEIGHT_INPUT,  // 중량 입력 (진입 시)
    WAITING,       // 대기 — "양손을 머리 위로 올려 시작하세요"
    DETECTING,     // 감지 중 — 2초 원형 프로그레스
    COUNTDOWN,     // 카운트다운 — 3, 2, 1
    COUNTING,      // 카운팅 — 스쿼트 진행 중
    RESTING,       // 휴식 — 세트 사이
    PAUSED         // 일시중지
}
```

**State 필드:**
- `trackingState: TrackingState`
- `weightKg: Double` (기본 0.0 = 맨몸)
- `currentSet: Int` (1부터)
- `currentReps: Int` (현재 세트 횟수)
- `totalReps: Int` (전체 합산)
- `elapsedSeconds: Int` (운동 시간)
- `restSeconds: Int` (휴식 시간)
- `countdownValue: Int` (3, 2, 1)
- `gestureProgress: Float` (0~1)
- `sets: List<SetData>` (완료된 세트 기록)

**SetData:**
```kotlin
data class SetData(val setNumber: Int, val reps: Int, val durationSec: Int, val restSec: Int)
```

**상태 전환 로직:**
1. `WEIGHT_INPUT` → 중량 확인 → `WAITING`
2. `WAITING` → GestureDetector 트리거 → `DETECTING`
3. `DETECTING` → 2초 완료 → `COUNTDOWN`
4. `DETECTING` → 손 내림 → `WAITING`
5. `COUNTDOWN` → 3초 완료 → `COUNTING`
6. `COUNTING` → [세트 종료] 버튼 → `RESTING` (세트 기록 저장)
7. `RESTING` → GestureDetector 트리거 → `DETECTING` → `COUNTDOWN` → `COUNTING`
8. `COUNTING` or `RESTING` → [운동 종료] 버튼 → Summary로 이동
9. `COUNTING` → [일시중지] 또는 화면 터치 → `PAUSED`
10. `PAUSED` → 터치 또는 양손 → `COUNTING` 재개

**타이머:**
- 운동 시간: COUNTING 상태에서만 증가 (1초 간격 코루틴)
- 휴식 시간: RESTING 상태에서만 증가
- 카운트다운: 3초 카운트

**SquatCounter/GestureDetector 연결:**
- PoseAnalyzer의 콜백에서 둘 다 호출
- 상태에 따라 활성 로직 선택 (COUNTING일 때만 SquatCounter, WAITING/RESTING일 때 GestureDetector)

### 2. TrackingScreen (전면 교체)

`app/src/main/java/com/mofit/app/ui/tracking/TrackingScreen.kt`:

**전체 레이아웃**: Box (풀스크린)
- 최하층: CameraX PreviewView (전면 카메라)
- 중간층: PoseOverlay (관절 오버레이)
- 최상층: UI 오버레이 (상태별 텍스트, 버튼 등)

**상태별 UI 오버레이:**

| 상태 | 중앙 | 상단 | 하단 |
|------|------|------|------|
| WEIGHT_INPUT | 중량 피커 다이얼로그 (0~200kg, 5kg 단위) | — | [확인] 버튼 |
| WAITING | "양손을 머리 위로\n올려 시작하세요" (큰 텍스트) | 세트 번호 | — |
| DETECTING | 원형 프로그레스 (gestureProgress, 그린) | 세트 번호 | — |
| COUNTDOWN | "3" / "2" / "1" (매우 큰 텍스트, 그린) | 세트 번호 | — |
| COUNTING | 횟수 (매우 큰 숫자, 그린) | "세트 N · 00:00" | [세트 종료] [일시중지] [운동 종료] |
| RESTING | 휴식 타이머 "mm:ss" (큰 텍스트) + "양손을 올려 다음 세트 시작" | "휴식 중" | [운동 종료] |
| PAUSED | "일시중지" + "터치하여 재개" | — | [운동 종료] |

**하단 버튼:**
- [세트 종료]: 흰색 OutlinedButton
- [일시중지]: 흰색 OutlinedButton
- [운동 종료]: 빨간색(#FF3B30) Button

### 3. 운동 종료 처리

- [운동 종료] 시: 현재 세트가 진행 중이면 자동으로 세트 종료 처리
- WorkoutRecord + SetRecords를 WorkoutRepository.save()로 저장
- 저장된 workoutId를 인자로 Summary 화면으로 이동

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 7 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- Phase 5에서 만든 임시 TrackingScreen 코드를 완전히 교체하라. 임시 코드를 남기지 마라.
- PoseAnalyzer, CameraManager, PoseDetectorManager, PoseOverlay 등 Phase 5의 인프라 코드는 유지/활용하라. 필요시 인터페이스를 약간 조정해도 좋다.
- SquatCounter와 GestureDetector는 Phase 6에서 만든 것을 그대로 사용하라. 인터페이스를 변경하지 마라.
- 중량 피커는 단순하게 구현하라. NumberPicker나 Slider + 텍스트 표시로 충분하다.
- 타이머는 `LaunchedEffect` + `delay(1000)` 패턴으로 구현하라. ViewModel의 viewModelScope.launch도 가능.
- 운동 종료 시 Summary 이동은 navController.navigate("summary/{workoutId}")로. workoutId는 save() 반환값.
