# Phase 11: Polish

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 전체 흐름 (카메라 권한 거부 시 처리, 빈 상태)
- `docs/prd.md` — 리스크 (다크 환경), 제약조건

그리고 이전 phase의 모든 작업물을 확인하라. 전체 프로젝트 구조를 파악해야 한다:

- `app/src/main/java/com/mofit/app/` 전체 디렉토리 구조
- 특히:
  - `ui/tracking/TrackingScreen.kt` — 카메라 권한 처리
  - `ui/home/HomeScreen.kt` — 빈 상태
  - `ui/record/RecordScreen.kt` — 빈 상태
  - `ui/navigation/NavGraph.kt` — 네비게이션 흐름

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. 카메라 권한 다이얼로그 개선

`TrackingScreen.kt` 수정:

현재 기본 `rememberLauncherForActivityResult`만 있을 것. 이를 개선:

- 권한 거부 시: 커스텀 다이얼로그 표시
  - "카메라 권한이 필요합니다" 제목
  - "스쿼트 자세를 감지하기 위해 카메라가 필요해요" 설명
  - [설정으로 이동] 버튼 → 앱 설정 화면으로 이동 (Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
  - [돌아가기] 버튼 → 홈으로 이동 (navController.popBackStack)
- "다시 묻지 않기" 체크 후 거부한 경우도 처리 (shouldShowRequestPermissionRationale == false)

### 2. 빈 상태 UI + 동기부여 멘트

**HomeScreen — 기록 없을 때:**
- 현재: "오늘 아직 운동 기록이 없어요"
- 변경: 동기부여 멘트를 랜덤으로 표시
  - "오늘도 한 세트 어때요?"
  - "몸이 기억할 거예요, 시작해볼까요?"
  - "어제보다 나은 오늘을 만들어봐요"
  - "작은 시작이 큰 변화를 만들어요"
  - (5개 이상, 매일 또는 매번 랜덤)

**RecordScreen — 기록 없을 때:**
- 캘린더 뷰에서 선택한 날짜에 기록 없을 때: "이 날은 쉬었어요"
- 전체 기록이 하나도 없을 때: "아직 운동 기록이 없어요\n첫 운동을 시작해보세요!"

### 3. 밝은 곳 안내

TrackingScreen의 WAITING 상태에서 작은 안내 텍스트 추가:
- "밝은 곳에서 사용하면 더 정확해요" (보조 텍스트, #8E8E93)

### 4. 전체 UI 정합성 점검

모든 화면을 검토하고 다음을 확인/수정:

- **색상 일관성**: Background(#121212), Surface(#1E1E1E), Green(#4CD964), Red(#FF3B30) 외 다른 색상 사용 없는지
- **텍스트 색상**: 주 텍스트 White, 보조 텍스트 #8E8E93 일관 적용
- **카드 스타일**: 모든 카드 Surface(#1E1E1E) + RoundedCornerShape(12.dp 또는 16.dp) 통일
- **버튼 스타일**: Primary 버튼 Green, 위험 버튼 Red, 보조 버튼 Outlined/White 통일
- **Padding**: 화면 좌우 패딩 16.dp 통일
- **상태바/네비게이션바**: 다크 배경 적용 확인

### 5. 앱 크래시 방지

- TrackingScreen에서 카메라 바인딩 실패 시 graceful 처리 (try-catch → 에러 메시지 표시)
- Room DB 쿼리 실패 시 빈 리스트 반환 (Repository에서 처리)
- 네비게이션 인자 파싱 실패 시 기본값 처리

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew test
```

기존 테스트 통과.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 11 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- 새로운 기능을 추가하지 마라. 기존 기능의 품질 개선만.
- Phase 6에서 만든 단위 테스트를 깨뜨리지 마라.
- 동기부여 멘트는 한국어로 작성하라.
- UI 정합성 점검에서 기존 동작 로직을 변경하지 마라. 시각적 스타일만 통일.
- 디자인 원칙(PRD)을 벗어나는 색상이나 스타일을 추가하지 마라.
