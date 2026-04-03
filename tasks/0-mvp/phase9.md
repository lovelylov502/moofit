# Phase 9: Record

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 기록탭 (캘린더/리스트 뷰, 수동 입력/수정, 빈 상태)
- `docs/data-schema.md` — WorkoutRecord, SetRecord 스키마
- `docs/code-architecture.md` — ui/record/ 구조

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/ui/navigation/` — NavGraph, MainScreen (기록탭 Placeholder)
- `app/src/main/java/com/mofit/app/data/repository/WorkoutRepository.kt` — 기록 CRUD
- `app/src/main/java/com/mofit/app/domain/model/WorkoutRecord.kt`
- `app/src/main/java/com/mofit/app/ui/theme/` — 색상, 테마
- `app/src/main/java/com/mofit/app/ui/home/HomeScreen.kt` — 참고용 (카드 스타일)

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. RecordViewModel

`app/src/main/java/com/mofit/app/ui/record/RecordViewModel.kt`:

- `@HiltViewModel`
- State:
  - `viewMode`: CALENDAR | LIST (토글)
  - `selectedDate`: String (yyyy-MM-dd)
  - `records`: List<WorkoutRecord> (선택 날짜 기록)
  - `allRecords`: List<WorkoutRecord> (리스트 뷰용, 최신순)
  - `workoutDates`: Set<String> (운동한 날짜 목록, 캘린더 점 표시용)
- Actions: `toggleViewMode()`, `selectDate(date)`, `deleteRecord(id)`, `loadMonthData(yearMonth)`

### 2. RecordScreen

`app/src/main/java/com/mofit/app/ui/record/RecordScreen.kt`:

**상단:**
- "기록" 제목
- 뷰 모드 토글 (아이콘 버튼 또는 SegmentedButton): 캘린더 ↔ 리스트

**캘린더 뷰:**
- 월 단위 캘린더 그리드 (일~토)
- 좌우 화살표로 월 이동
- 운동한 날짜에 그린 점(#4CD964) 표시
- 날짜 탭 → 해당 날짜 기록 표시 (하단)
- 선택된 날짜는 그린 배경 원형

**리스트 뷰:**
- 전체 기록을 최신순으로 LazyColumn 표시
- 각 항목: 날짜 + 운동종류 + 세트 x 횟수 + 중량

**기록 카드 (캘린더 뷰 하단 or 리스트 각 항목):**
- Surface 카드 (#1E1E1E)
- 운동 종류, 세트 수, 총 횟수, 중량, 운동시간
- 탭 시 상세 보기 (같은 화면 내 확장 또는 다이얼로그)
- [수정] [삭제] 버튼

**빈 상태:**
- 해당 날짜에 기록 없을 때: "이 날은 쉬었어요" (보조 텍스트)

**하단 FAB:**
- FloatingActionButton (Green) "+" → 수동 입력 화면으로 이동

### 3. ManualInputScreen

`app/src/main/java/com/mofit/app/ui/record/ManualInputScreen.kt`:

- 새 route 추가 필요: `Screen.ManualInput`
- 기록 추가 / 기록 수정 겸용 (workoutId 유무로 판별)

**입력 필드:**
- 운동 종류: "스쿼트" 고정 (MVP, 선택 UI는 있되 스쿼트만)
- 날짜: 선택된 날짜 기본, 변경 가능 (DatePicker)
- 총 세트 수: 숫자 입력 (1~20)
- 세트당 횟수: 숫자 입력 (1~100)
- 중량(kg): 숫자 입력 (0~300, 0=맨몸)

**저장:**
- WorkoutRecord(isManual=true) + SetRecords(모든 세트 동일 횟수) 생성
- WorkoutRepository.save()로 저장
- 저장 완료 → 뒤로가기 (popBackStack)

**수정:**
- workoutId로 기존 기록 로드
- 수정 후 WorkoutRepository.save() (기존 삭제 + 새로 저장)

### 4. MainScreen 업데이트

- 기록탭 Placeholder를 RecordScreen으로 교체
- NavGraph에 ManualInput route 추가

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 9 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- 캘린더는 외부 라이브러리 없이 직접 구현하라. LazyVerticalGrid로 7열 그리드면 충분하다.
- 캘린더에서 월 이동 시 해당 월의 운동 날짜를 다시 조회해야 한다.
- 수동 입력의 durationSec, restSec은 0으로 저장 (트래킹이 아니므로).
- 기록 삭제 시 확인 다이얼로그를 띄워라.
- 홈탭(HomeScreen)을 수정하지 마라.
