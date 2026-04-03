# MoFit — Data Schema

## Database: Room (SQLite)

### UserProfile (항상 1행)
```
id          INTEGER PK (=1)
gender      TEXT        -- 남성/여성
height      INTEGER     -- cm
weight      INTEGER     -- kg
bodyType    TEXT        -- 마른 체형/보통/근육질/과체중
goal        TEXT        -- 체중 감량/근력 증가/체력 향상/바디라인 개선
createdAt   INTEGER     -- timestamp
updatedAt   INTEGER     -- timestamp
```

### WorkoutRecord
```
id              INTEGER PK AUTO
date            TEXT        -- yyyy-MM-dd
exerciseType    TEXT        -- squat 등
totalSets       INTEGER
totalReps       INTEGER     -- 전체 합산
weightKg        REAL
durationSec     INTEGER     -- 운동 시간 (초)
restSec         INTEGER     -- 휴식 시간 (초)
isManual        INTEGER     -- 0=트래킹, 1=수동입력
createdAt       INTEGER     -- timestamp
```

### SetRecord
```
id              INTEGER PK AUTO
workoutId       INTEGER FK  -- → WorkoutRecord.id
setNumber       INTEGER
reps            INTEGER
durationSec     INTEGER     -- 해당 세트 운동 시간
restSec         INTEGER     -- 해당 세트 후 휴식 시간
```

### CoachingRecord
```
id              INTEGER PK AUTO
date            TEXT        -- yyyy-MM-dd
type            TEXT        -- pre|post
content         TEXT        -- AI 응답 내용
createdAt       INTEGER     -- timestamp
```

### DailyCoachingCount
```
date            TEXT PK     -- yyyy-MM-dd
preCount        INTEGER     -- 0 or 1
postCount       INTEGER     -- 0 or 1
```

## API (Claude Haiku)

유일한 외부 API. `https://api.anthropic.com/v1/messages`

**컨텍스트 구성:**
- 프로필 (성별, 키, 몸무게, 체형, 목표)
- 전체 기간 요약 통계 (총 운동일수, 평균 볼륨, 중량 변화 추이)
- 최근 14일 상세 기록

| 타입 | 추가 데이터 | 응답 | 길이 |
|------|------------|------|------|
| pre (운동 전) | — | 추천 세트/횟수/중량 | 3-5문장 |
| post (운동 후) | 오늘 운동 결과 | 볼륨/성장 추이 피드백 | 3-5문장 |

API 키: BuildConfig 하드코딩 (MVP 한정, ADR-003 참조)
