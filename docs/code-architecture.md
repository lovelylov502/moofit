# MoFit — Code Architecture

## Stack
Kotlin · Jetpack Compose · MVVM · Hilt · CameraX · ML Kit Pose Detection · Room · Retrofit+OkHttp · Coroutines+Flow · Compose Navigation

## Pattern
MVVM: View(Compose) → ViewModel → Repository → Data Source

## Project Structure
```
com.mofit.app/
├── di/
│   └── AppModule.kt
├── data/
│   ├── local/
│   │   ├── MofitDatabase.kt
│   │   ├── dao/{UserProfile,WorkoutRecord,SetRecord,CoachingRecord,DailyCoachingCount}Dao.kt
│   │   └── entity/{UserProfile,WorkoutRecord,SetRecord,CoachingRecord,DailyCoachingCount}Entity.kt
│   ├── remote/
│   │   └── ClaudeApiService.kt
│   └── repository/
│       ├── UserRepository.kt
│       ├── WorkoutRepository.kt
│       └── CoachingRepository.kt
├── domain/model/
│   ├── UserProfile.kt
│   ├── WorkoutRecord.kt
│   ├── SetRecord.kt
│   └── CoachingRecord.kt
├── ui/
│   ├── theme/{Color,Theme,Type}.kt
│   ├── navigation/NavGraph.kt
│   ├── onboarding/{OnboardingScreen,OnboardingViewModel}.kt
│   ├── home/{HomeScreen,HomeViewModel}.kt
│   ├── tracking/{TrackingScreen,TrackingViewModel,PoseAnalyzer}.kt
│   ├── record/{RecordScreen,RecordViewModel,ManualInputScreen}.kt
│   ├── coaching/{CoachingScreen,CoachingViewModel}.kt
│   ├── profile/{ProfileScreen,ProfileViewModel}.kt
│   └── summary/SummaryScreen.kt
├── tracking/
│   ├── camera/CameraManager.kt
│   ├── pose/
│   │   ├── PoseDetectorManager.kt
│   │   ├── SquatCounter.kt
│   │   └── GestureDetector.kt
│   └── overlay/PoseOverlay.kt
└── util/{DateUtils,Constants}.kt
```

## Core Logic

### SquatCounter
1. ML Kit 매 프레임 33관절 좌표 수신
2. 엉덩이-무릎-발목 각도 계산
3. STANDING(>160°) ↔ SQUATTING(<100°) 상태 머신
4. SQUATTING → STANDING 전환 시 +1 카운트
5. 노이즈 필터: 3프레임 연속 동일 상태여야 전환

### GestureDetector
1. 매 프레임 양손목 y좌표 vs 코(nose) y좌표 비교
2. 양손목 모두 코보다 위 → 타이머 시작
3. 2초 연속 유지 → 트리거 발동
4. 중간에 손 내리면 리셋
