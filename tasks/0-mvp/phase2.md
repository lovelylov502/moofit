# Phase 2: Theme & Navigation

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/prd.md` — 디자인 원칙 (다크 모드 고정, 색상 팔레트)
- `docs/flow.md` — 탭 구성 (홈, 기록)
- `docs/code-architecture.md` — ui/theme/, ui/navigation/ 구조
- `docs/adr.md` — ADR-006 (다크 모드 고정)

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/src/main/java/com/mofit/app/MainActivity.kt`
- `app/build.gradle.kts` — Compose, Navigation 의존성

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. 테마 정의

`app/src/main/java/com/mofit/app/ui/theme/` 에 생성:

**Color.kt:**
```kotlin
val Green = Color(0xFF4CD964)      // 포인트
val Red = Color(0xFFFF3B30)        // 경고/종료
val Background = Color(0xFF121212) // 배경
val Surface = Color(0xFF1E1E1E)    // 카드
val OnSurface = Color(0xFFFFFFFF)  // 텍스트 (주)
val OnSurfaceVariant = Color(0xFF8E8E93) // 텍스트 (보조)
```

**Type.kt:**
- Material3 Typography 커스텀. 기본 폰트 사용 (별도 폰트 임포트 없음).
- headlineLarge, titleLarge, bodyLarge, bodyMedium, labelMedium 정도만 정의.

**Theme.kt:**
- `MofitTheme` Composable: `darkColorScheme()` 기반
- `primary = Green`, `error = Red`, `background = Background`, `surface = Surface`, `onSurface = OnSurface`, `onSurfaceVariant = OnSurfaceVariant`
- **라이트 테마 없음. 다크 모드 고정.** `isSystemInDarkTheme()` 무시.
- 시스템 바(상태바, 네비게이션 바)도 다크 배경으로 설정.

### 2. Navigation 구조

**NavGraph.kt** (`app/src/main/java/com/mofit/app/ui/navigation/`):

```kotlin
sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object Main : Screen("main")
    object Tracking : Screen("tracking")
    object Summary : Screen("summary/{workoutId}") // argument
    object Profile : Screen("profile")
}
```

NavHost 정의:
- startDestination: 프로필 존재 여부에 따라 `Onboarding` 또는 `Main`
- `onboarding` → 완료 시 `main`으로 이동 (popUpTo로 백스택 제거)
- `main` → 하단탭 내부 네비게이션 (홈, 기록)
- `main` → `tracking` (운동 시작)
- `tracking` → `summary/{workoutId}` (운동 종료)
- `summary` → `main` (홈으로, popUpTo로 tracking/summary 백스택 제거)
- `main` → `profile` (프로필 수정)

### 3. MainScreen (하단 탭)

**MainScreen.kt** (`app/src/main/java/com/mofit/app/ui/navigation/`):

- `Scaffold` + `NavigationBar` (하단탭)
- 탭 2개: 홈(아이콘: Home), 기록(아이콘: DateRange 또는 CalendarMonth)
- 탭 선택 시 내부 NavHost로 화면 전환
- 각 탭 화면은 빈 Placeholder Composable (Text로 "홈", "기록" 표시)

### 4. MainActivity 업데이트

- `setContent`에서 `MofitTheme { NavGraph() }` 호출
- 기존 임시 Text 제거

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 2 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- Room Entity, DAO 등 데이터 레이어를 수정하지 마라.
- 온보딩, 홈, 기록 등 실제 화면 구현은 하지 마라. Placeholder만 만들어라.
- 라이트 테마를 만들지 마라. 다크 모드 고정이다.
- NavGraph에서 startDestination 결정을 위해 UserRepository.hasProfile()을 사용해야 한다. Hilt로 주입받아라.
- Material3의 NavigationBar를 사용하라 (BottomNavigation이 아님).
