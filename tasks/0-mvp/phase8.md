# Phase 8: Summary

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 운동 요약 (세트/총횟수/중량/운동시간/휴식시간 + 공유/홈으로)
- `docs/code-architecture.md` — ui/summary/ 구조

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/ui/navigation/NavGraph.kt` — Summary route + argument
- `app/src/main/java/com/mofit/app/data/repository/WorkoutRepository.kt` — 기록 조회
- `app/src/main/java/com/mofit/app/domain/model/WorkoutRecord.kt` — 도메인 모델
- `app/src/main/java/com/mofit/app/domain/model/SetRecord.kt`
- `app/src/main/java/com/mofit/app/ui/theme/` — 색상, 테마

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. SummaryScreen

`app/src/main/java/com/mofit/app/ui/summary/SummaryScreen.kt`:

- Navigation argument로 `workoutId: Long`을 받음
- ViewModel(또는 Screen 내부)에서 workoutId로 WorkoutRecord + SetRecords 조회

**레이아웃:**

상단: "운동 완료!" 헤딩 (headlineLarge, Green)

**요약 카드 (Surface #1E1E1E, 라운드):**
- 총 세트 수
- 총 횟수
- 중량 (kg)
- 운동 시간 (mm:ss)
- 휴식 시간 (mm:ss)

각 항목은 라벨(보조 텍스트) + 값(큰 흰색 텍스트) 쌍으로, 2열 그리드 또는 리스트로 표시.

**세트별 상세 (선택):**
- 각 세트의 횟수, 운동시간을 간단히 나열 (세트 1: 12회 · 45초, ...)

**하단 버튼:**
- [공유하기] — OutlinedButton, UI만 표시 (탭 시 아무 동작 없음 또는 Toast "준비 중")
- [홈으로] — Green Button, 전체 너비
  - 탭 시 `navController.navigate(Screen.Main.route) { popUpTo(Screen.Main.route) { inclusive = true } }` — tracking + summary를 백스택에서 제거

### 2. NavGraph 업데이트

- Summary route에 SummaryScreen 연결
- workoutId argument 파싱: `navArgument("workoutId") { type = NavType.LongType }`

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 8 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- [공유하기]는 UI만 만들어라. 실제 공유 기능을 구현하지 마라.
- WorkoutRecord 조회 시 SetRecord도 함께 가져와야 한다 (WorkoutRepository의 기존 메서드 활용).
- 홈으로 돌아갈 때 백스택을 깔끔하게 정리하라. 뒤로가기로 Summary나 Tracking으로 돌아가면 안 된다.
- 시간 표시는 Phase 4에서 만든 DateUtils 헬퍼가 있다면 재사용하라.
