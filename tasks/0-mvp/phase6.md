# Phase 6: Tracking Logic — SquatCounter & GestureDetector

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/code-architecture.md` — Core Logic 섹션 (SquatCounter, GestureDetector)
- `docs/adr.md` — ADR-008 (상태 머신 + 노이즈 필터), ADR-002 (양손목 y < 코 y)
- `docs/flow.md` — 운동 트래킹 상태 전환 (대기→감지중→카운트다운→카운팅→휴식)
- `docs/prd.md` — 리스크 (스쿼트 오인식 대응)

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/tracking/pose/PoseDetectorManager.kt` — Pose 결과 형태
- `app/src/main/java/com/mofit/app/tracking/overlay/PoseOverlay.kt` — 관절 좌표 접근 방식
- `app/src/main/java/com/mofit/app/tracking/camera/CameraManager.kt` — 카메라 설정

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. SquatCounter

`app/src/main/java/com/mofit/app/tracking/pose/SquatCounter.kt`:

**상태 머신:**
```
enum class SquatState { STANDING, SQUATTING }
```

**핵심 로직:**
1. ML Kit Pose에서 매 프레임 좌표 수신
2. **각도 계산**: 왼쪽(LEFT_HIP, LEFT_KNEE, LEFT_ANKLE) + 오른쪽(RIGHT_HIP, RIGHT_KNEE, RIGHT_ANKLE) 평균
3. 엉덩이-무릎-발목 3점의 각도 = atan2로 계산
4. **임계값**: STANDING > 160°, SQUATTING < 100°
5. **3프레임 필터**: 새 상태가 3프레임 연속 감지되어야 상태 전환
6. **카운트**: SQUATTING → STANDING 전환 시 +1
7. `onRepCount: (Int) -> Unit` 콜백으로 현재 카운트 전달

**인터페이스:**
```kotlin
class SquatCounter {
    var repCount: Int  // 현재 카운트 (읽기 전용 외부)
    fun onPoseDetected(pose: Pose)  // 매 프레임 호출
    fun reset()  // 새 세트 시작 시
}
```

### 2. GestureDetector

`app/src/main/java/com/mofit/app/tracking/pose/GestureDetector.kt`:

**핵심 로직:**
1. 매 프레임 양손목(LEFT_WRIST, RIGHT_WRIST) y좌표 vs 코(NOSE) y좌표 비교
2. **ML Kit 좌표계**: y좌표는 위에서 아래로 증가. 손이 코보다 위 = 손목 y < 코 y
3. 양손목 모두 코보다 위 → 타이머 시작 (System.currentTimeMillis 기준)
4. **2초(2000ms) 연속 유지** → `onGestureDetected()` 콜백 호출
5. 중간에 손 하나라도 내리면 타이머 리셋
6. 트리거 후에는 다음 트리거까지 쿨다운 (중복 방지)

**인터페이스:**
```kotlin
class GestureDetector(
    private val holdDurationMs: Long = 2000L,
    private val onGestureDetected: () -> Unit
) {
    val progress: Float  // 0.0~1.0, UI에서 원형 프로그레스에 사용
    fun onPoseDetected(pose: Pose)  // 매 프레임 호출
    fun reset()
}
```

### 3. 단위 테스트

`app/src/test/java/com/mofit/app/tracking/pose/SquatCounterTest.kt`:
- 기본 카운팅: STANDING → SQUATTING → STANDING = 1 rep
- 3프레임 필터: 2프레임만 SQUATTING이면 전환 안 됨
- reset 후 카운트 0

`app/src/test/java/com/mofit/app/tracking/pose/GestureDetectorTest.kt`:
- 2초 유지 시 트리거
- 중간에 손 내리면 리셋
- 한 손만 올리면 트리거 안 됨

테스트에서 Pose 객체를 직접 생성하기 어려우므로, SquatCounter와 GestureDetector가 Pose를 직접 받지 않고 **추출된 값(각도, 좌표)을 받는 내부 메서드**를 분리하여 테스트 가능하게 설계하라. 예:
- `SquatCounter.processAngle(kneeAngle: Double)`
- `GestureDetector.processPositions(leftWristY: Float, rightWristY: Float, noseY: Float)`

외부에서는 `onPoseDetected(pose)` → 내부에서 좌표 추출 → `processAngle()` / `processPositions()` 호출.

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew test
```

모든 단위 테스트 통과.

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 6 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- UI를 수정하지 마라. 로직만 구현.
- TrackingScreen(Phase 5에서 만든 임시 화면)에 로직을 연결하지 마라. Phase 7에서 연결한다.
- 각도 계산에서 라디안↔도 변환을 빠뜨리지 마라. `Math.toDegrees()` 사용.
- 3프레임 필터의 "프레임"은 `onPoseDetected` 호출 횟수 기준이다.
- GestureDetector의 progress는 UI 스레드에서 읽히므로 스레드 안전하게 구현하라.
