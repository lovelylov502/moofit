# Phase 4: Home

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 홈탭 상세 (오늘 기록 요약, 운동 카드, 프로필 아이콘)
- `docs/prd.md` — 탭 구성, 핵심 작동 흐름
- `docs/code-architecture.md` — ui/home/ 구조

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/ui/theme/` — 색상, 테마
- `app/src/main/java/com/mofit/app/ui/navigation/` — NavGraph, MainScreen, Screen routes
- `app/src/main/java/com/mofit/app/data/repository/WorkoutRepository.kt` — 오늘 기록 조회
- `app/src/main/java/com/mofit/app/domain/model/WorkoutRecord.kt` — 도메인 모델

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. HomeViewModel

`app/src/main/java/com/mofit/app/ui/home/HomeViewModel.kt`:

- `@HiltViewModel`
- State: todayRecord(WorkoutRecord?), userName(없음, 프로필에서 불필요)
- init에서 오늘 날짜(yyyy-MM-dd)로 WorkoutRepository.getByDate() 구독
- 오늘 기록에서: totalSets, totalReps, weightKg, durationSec, restSec 추출

### 2. HomeScreen

`app/src/main/java/com/mofit/app/ui/home/HomeScreen.kt`:

**상단:**
- 좌측: "모핏" 앱 타이틀 (headlineLarge, White)
- 우측: 프로필 아이콘 (IconButton, Icons.Default.Person) → Profile 화면으로 이동

**오늘의 기록 카드 (Surface 카드, #1E1E1E):**
- 기록 있을 때: 세트 수, 총 횟수, 중량(kg), 운동시간(mm:ss), 휴식시간(mm:ss) 표시
  - 각 항목은 라벨(보조 텍스트 #8E8E93) + 값(흰색 큰 텍스트) 쌍
- 기록 없을 때: "오늘 아직 운동 기록이 없어요" (보조 텍스트)

**운동 선택 영역:**
- "운동 선택" 섹션 제목
- 카드 목록:
  - "스쿼트" — 활성, Surface 카드, 탭 가능
  - "벤치프레스", "데드리프트" — 비활성, 회색 텍스트 + "준비 중" 뱃지
- 카드는 텍스트만 (아이콘 없음, PRD 명시)

**하단:**
- "운동 시작하기" 그린 버튼 (FilledTonalButton 또는 Button, 전체 너비)
- 스쿼트 선택 상태에서만 활성화
- 탭 시 Tracking 화면으로 이동

### 3. MainScreen 업데이트

- 홈탭의 Placeholder를 HomeScreen으로 교체
- 기록탭은 Placeholder 유지
- HomeScreen에 navController를 전달하여 Tracking, Profile로 이동 가능하게

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 4 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- 기록탭(RecordScreen)을 구현하지 마라. Placeholder 유지.
- Tracking, Profile 화면을 구현하지 마라. 네비게이션 연결만.
- 운동 시작 시 중량 입력은 Phase 7(tracking-ui)에서 구현한다. 여기서는 Tracking route로 이동만.
- 시간 표시는 초(durationSec)를 mm:ss 형식으로 변환하라. util/DateUtils.kt에 헬퍼를 추가해도 좋다.
- 빈 상태 문구는 간결하게. Phase 11(polish)에서 동기부여 멘트를 추가한다.
