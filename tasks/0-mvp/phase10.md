# Phase 10: Profile

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 홈탭 우상단 프로필 아이콘 → 온보딩 정보 수정
- `docs/prd.md` — 온보딩 (프로필 아이콘으로 수정 가능)
- `docs/data-schema.md` — UserProfile 스키마

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/ui/onboarding/OnboardingScreen.kt` — 온보딩 UI 참고
- `app/src/main/java/com/mofit/app/ui/onboarding/OnboardingViewModel.kt` — 로직 참고
- `app/src/main/java/com/mofit/app/data/repository/UserRepository.kt` — 프로필 CRUD
- `app/src/main/java/com/mofit/app/ui/navigation/NavGraph.kt` — Profile route
- `app/src/main/java/com/mofit/app/ui/home/HomeScreen.kt` — 프로필 아이콘 네비게이션

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. ProfileViewModel

`app/src/main/java/com/mofit/app/ui/profile/ProfileViewModel.kt`:

- `@HiltViewModel`
- init에서 UserRepository.getProfile()로 현재 프로필 로드
- State: gender, height, weight, bodyType, goal (온보딩과 동일 필드)
- Actions: 각 필드 setter + `saveProfile()` (UserRepository.saveProfile)
- 저장 완료 콜백 (네비게이션 pop)

### 2. ProfileScreen

`app/src/main/java/com/mofit/app/ui/profile/ProfileScreen.kt`:

**단일 스크롤 화면 (온보딩 스텝을 펼쳐놓은 형태):**

- 상단: "프로필 수정" + 뒤로가기 아이콘
- 성별 선택 (2개 카드, 현재값 선택됨)
- 키 입력 (Slider, 현재값)
- 몸무게 입력 (Slider, 현재값)
- 체형 선택 (4개 카드, 현재값 선택됨)
- 목표 선택 (4개 카드, 현재값 선택됨)
- [저장] Green 버튼

**온보딩과 UI 컴포넌트를 재사용하라:**
- 성별 카드, 체형 카드, 목표 카드, Slider 등은 온보딩에서 사용한 것과 동일
- 공통 Composable을 추출하여 재사용하거나, 온보딩 패키지에서 직접 import

### 3. NavGraph 연결

- `Screen.Profile` route에 ProfileScreen 연결 (이미 route 정의는 되어 있을 것)

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 10 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- 온보딩 화면(OnboardingScreen)의 로직을 변경하지 마라.
- 프로필 저장 시 updatedAt 타임스탬프를 갱신해야 한다.
- 프로필이 없는 상태에서 이 화면에 접근하면 안 된다 (온보딩 완료 후에만 접근 가능). 방어 코드 불필요 — NavGraph에서 이미 제어됨.
- 공통 컴포넌트 추출 시 온보딩 기존 코드가 깨지지 않도록 주의하라.
