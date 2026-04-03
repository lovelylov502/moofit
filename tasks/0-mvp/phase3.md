# Phase 3: Onboarding

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/flow.md` — 온보딩 4단계 상세 (성별, 키/몸무게, 체형, 목표)
- `docs/prd.md` — 온보딩 요구사항 (중간 이탈 시 이어서, 프로필 수정)
- `docs/data-schema.md` — UserProfile 스키마
- `docs/code-architecture.md` — ui/onboarding/ 구조

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/ui/theme/` — 테마, 색상
- `app/src/main/java/com/mofit/app/ui/navigation/NavGraph.kt` — 네비게이션 (onboarding route)
- `app/src/main/java/com/mofit/app/data/repository/UserRepository.kt` — 프로필 저장/조회
- `app/src/main/java/com/mofit/app/data/local/entity/UserProfileEntity.kt` — 필드 확인

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. OnboardingViewModel

`app/src/main/java/com/mofit/app/ui/onboarding/OnboardingViewModel.kt`:

- `@HiltViewModel`
- State: currentStep(0~3), gender, height(기본 170), weight(기본 70), bodyType, goal
- Actions: `selectGender(gender)`, `setHeight(height)`, `setWeight(weight)`, `selectBodyType(type)`, `selectGoal(goal)`, `nextStep()`, `prevStep()`, `saveProfile()`
- `saveProfile()`: UserRepository.saveProfile() 호출, 완료 콜백으로 네비게이션 트리거
- 유효성: 각 단계에서 필수 항목 선택 전까지 "다음" 비활성화

### 2. OnboardingScreen

`app/src/main/java/com/mofit/app/ui/onboarding/OnboardingScreen.kt`:

단일 Composable, step에 따라 내부 콘텐츠 전환 (HorizontalPager 또는 단순 when 분기).

**공통 레이아웃:**
- 상단: 진행바 (LinearProgressIndicator, step/4, 그린 색상)
- 상단 좌측: 뒤로가기 아이콘 (step 0에서는 숨김)
- 하단: "다음" 버튼 (step 3에서는 "시작하기")
- 배경: Background (#121212)

**Step 0 — 성별:**
- "성별을 선택해주세요" 제목
- 2개 카드: "남성", "여성"
- 선택 시 그린(#4CD964) 테두리, 미선택은 Surface(#1E1E1E) 카드

**Step 1 — 키/몸무게:**
- "신체 정보를 입력해주세요" 제목
- 키: 숫자 피커 또는 스크롤 선택 (100~250cm, 기본 170)
- 몸무게: 숫자 피커 또는 스크롤 선택 (30~200kg, 기본 70)
- 스크롤 피커 구현이 복잡하면 Slider + 숫자 표시로 대체 가능

**Step 2 — 체형:**
- "체형을 선택해주세요" 제목
- 4개 카드: "마른 체형", "보통", "근육질", "과체중"
- 선택 스타일은 성별과 동일 (그린 테두리)

**Step 3 — 목표:**
- "운동 목표를 선택해주세요" 제목
- 4개 카드: "체중 감량", "근력 증가", "체력 향상", "바디라인 개선"
- 선택 스타일 동일

### 3. NavGraph 연결

- `Screen.Onboarding` route에 OnboardingScreen 연결
- 온보딩 완료 시 `navController.navigate(Screen.Main.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } }`

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 3 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- 홈, 기록 등 다른 탭 화면을 수정하지 마라.
- 이전 phase에서 만든 Placeholder를 제거하지 마라 (MainScreen의 Placeholder는 유지).
- 온보딩 데이터는 반드시 Room을 통해 저장하라. SharedPreferences 사용 금지.
- 키/몸무게 입력은 UX가 중요하지만 MVP이므로 Slider로 충분하다. 너무 복잡한 커스텀 피커를 만들지 마라.
- "중간 이탈 시 이어서 진행" 기능: 앱 재실행 시 프로필이 없으면 온보딩으로 이동하는 것으로 충분 (단계별 중간 저장까지는 불필요).
