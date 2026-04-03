# Phase 1: Data Layer

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/data-schema.md` — Room DB 스키마 5테이블
- `docs/code-architecture.md` — 프로젝트 구조 (data/, domain/)
- `docs/adr.md` — ADR-005 (Room 로컬 DB)

그리고 이전 phase의 작업물을 반드시 확인하라:

- `app/build.gradle.kts` — Room, Hilt 의존성 확인
- `app/src/main/java/com/mofit/app/di/AppModule.kt` — Hilt 모듈
- `app/src/main/java/com/mofit/app/MofitApp.kt` — Application 클래스

이전 phase에서 만들어진 코드를 꼼꼼히 읽고, 설계 의도를 이해한 뒤 작업하라.

## 작업 내용

### 1. Entity 클래스 (5개)

`app/src/main/java/com/mofit/app/data/local/entity/` 에 생성:

- **UserProfileEntity.kt**: `@Entity(tableName = "user_profile")`. id(PK, 항상 1), gender(String), height(Int), weight(Int), bodyType(String), goal(String), createdAt(Long), updatedAt(Long)
- **WorkoutRecordEntity.kt**: `@Entity(tableName = "workout_record")`. id(PK autoGenerate), date(String, yyyy-MM-dd), exerciseType(String), totalSets(Int), totalReps(Int), weightKg(Double), durationSec(Int), restSec(Int), isManual(Boolean), createdAt(Long)
- **SetRecordEntity.kt**: `@Entity(tableName = "set_record", foreignKeys = [...])`. id(PK autoGenerate), workoutId(FK → workout_record.id, onDelete CASCADE), setNumber(Int), reps(Int), durationSec(Int), restSec(Int)
- **CoachingRecordEntity.kt**: `@Entity(tableName = "coaching_record")`. id(PK autoGenerate), date(String), type(String, "pre"|"post"), content(String), createdAt(Long)
- **DailyCoachingCountEntity.kt**: `@Entity(tableName = "daily_coaching_count")`. date(String, PK), preCount(Int, default 0), postCount(Int, default 0)

### 2. DAO 인터페이스 (5개)

`app/src/main/java/com/mofit/app/data/local/dao/` 에 생성:

- **UserProfileDao.kt**: `getProfile(): Flow<UserProfileEntity?>`, `upsert(profile: UserProfileEntity)`, `exists(): Boolean`
- **WorkoutRecordDao.kt**: `getByDate(date: String): Flow<List<WorkoutRecordEntity>>`, `getRecent(days: Int): Flow<List<WorkoutRecordEntity>>`, `getAll(): Flow<List<WorkoutRecordEntity>>`, `insert(record: WorkoutRecordEntity): Long`, `update(record: WorkoutRecordEntity)`, `delete(id: Long)`
- **SetRecordDao.kt**: `getByWorkoutId(workoutId: Long): Flow<List<SetRecordEntity>>`, `insertAll(sets: List<SetRecordEntity>)`, `deleteByWorkoutId(workoutId: Long)`
- **CoachingRecordDao.kt**: `getAll(): Flow<List<CoachingRecordEntity>>`, `getByDate(date: String): Flow<List<CoachingRecordEntity>>`, `insert(record: CoachingRecordEntity)`
- **DailyCoachingCountDao.kt**: `getByDate(date: String): DailyCoachingCountEntity?`, `upsert(count: DailyCoachingCountEntity)`

### 3. Database

`app/src/main/java/com/mofit/app/data/local/MofitDatabase.kt`:
- `@Database(entities = [모든 Entity], version = 1, exportSchema = false)`
- abstract fun으로 5개 DAO 노출
- 데이터베이스 이름: `"mofit.db"`

### 4. Domain Model (4개)

`app/src/main/java/com/mofit/app/domain/model/` 에 생성:
- **UserProfile.kt**: data class. Entity와 동일 필드, id 제외.
- **WorkoutRecord.kt**: data class. sets: List<SetRecord> 포함.
- **SetRecord.kt**: data class.
- **CoachingRecord.kt**: data class.

### 5. Repository (3개)

`app/src/main/java/com/mofit/app/data/repository/` 에 생성:

- **UserRepository.kt**: interface + Impl. `getProfile(): Flow<UserProfile?>`, `saveProfile(profile: UserProfile)`, `hasProfile(): Boolean`. Entity ↔ Domain 변환 포함.
- **WorkoutRepository.kt**: interface + Impl. `getByDate(date: String): Flow<List<WorkoutRecord>>`, `getRecent(days: Int): Flow<List<WorkoutRecord>>`, `save(record: WorkoutRecord): Long` (WorkoutRecord + SetRecord 함께 저장), `delete(id: Long)`, `getTotalWorkoutDays(): Flow<Int>`, `getAverageVolume(): Flow<Double>`. Entity ↔ Domain 변환 포함.
- **CoachingRepository.kt**: interface + Impl. `getAll(): Flow<List<CoachingRecord>>`, `save(record: CoachingRecord)`, `canRequestCoaching(date: String, type: String): Boolean`. DailyCoachingCount 조회 포함.

### 6. Hilt Module 업데이트

`AppModule.kt`에 추가:
- `@Provides @Singleton` MofitDatabase
- `@Provides` 각 DAO (database에서 추출)
- `@Binds` 각 Repository interface → Impl

Repository 바인딩은 별도 `@Module` (RepositoryModule.kt)로 분리해도 좋다.

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 빌드 성공.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 1 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- UI 코드를 만들지 마라. 데이터 레이어만 작업.
- Entity 필드명은 `docs/data-schema.md`의 컬럼명과 정확히 일치시켜라 (camelCase).
- UserProfile의 id는 항상 1로 고정 (upsert 시 id=1 강제).
- WorkoutRecord 저장 시 SetRecord도 함께 트랜잭션으로 저장해야 한다 (`@Transaction`).
- `exportSchema = false`로 설정하라 (MVP에서 마이그레이션 불필요).
