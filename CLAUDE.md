# MoFit (모핏→moofit) — AI Fitness Trainer MVP

## 프로젝트 상태
- 설계 9단계 완료 (구현 가능성 검증 → 최종 문서 생성)
- 구현 준비 중 — plan-and-build 스킬로 MVP 구현 예정

## 완료된 작업
1. **설계 문서 작성 완료** — `docs/` 폴더에 5개 파일
   - `prd.md` — 제품 요구사항, 철학, 디자인 원칙, 제약조건
   - `flow.md` — 사용자 흐름 (온보딩~AI코칭)
   - `adr.md` — 아키텍처 결정 기록 8개
   - `data-schema.md` — Room DB 스키마 5테이블 + Claude API 설계
   - `code-architecture.md` — Kotlin/Compose MVVM 구조, 스쿼트/제스처 로직
2. **자동화 인프라 구축** — mofit-ios 레포에서 가져옴
   - `.claude/skills/plan-and-build/SKILL.md` — 구현 스킬
   - `prompts/task-create.md` — task/phase 생성 규격
   - `scripts/run-phases.py` + `scripts/_utils.py` — phase 자동 실행 러너
3. **개발 환경 셋업**
   - ✅ Android Studio 설치 (Java 21, Android SDK API 36)
   - ✅ Git 초기화 (`git init` 완료)
   - ✅ Git 사용자 설정 (lovelylov / lovelylov502@gmail.com)
   - ❌ GitHub CLI (gh) 미설치 — https://cli.github.com 에서 설치 필요
   - ❌ GitHub 레포 미생성 — `moofit` 이름으로 생성 필요
   - ❌ Claude API 키 미확인

## 다음 단계
1. gh CLI 설치 + `gh auth login`
2. GitHub에 `moofit` 레포 생성 + remote 연결
3. Claude API 키 확인
4. plan-and-build 스킬로 구현 계획 확정 + phase 파일 생성
5. `python3 scripts/run-phases.py 0-mvp` 실행

## 구현 계획 초안 (13 phases)
| Phase | 이름 | 내용 |
|-------|------|------|
| 0 | project-setup | Gradle 프로젝트, 의존성, Hilt 초기화 |
| 1 | data-layer | Room DB Entity/DAO/Database + Repository |
| 2 | theme-navigation | 테마 + Compose Navigation + 탭 구조 |
| 3 | onboarding | 온보딩 4단계 UI + ViewModel |
| 4 | home | 홈탭 UI |
| 5 | tracking-camera | CameraX + ML Kit Pose Detection + 관절 오버레이 |
| 6 | tracking-logic | SquatCounter + GestureDetector + 상태 머신 |
| 7 | tracking-ui | 트래킹 화면 UI |
| 8 | summary | 운동 요약 + 기록 저장 |
| 9 | record | 기록탭 (캘린더/리스트, 수동 입력) |
| 10 | coaching | AI 코칭탭 (Claude API, 카드형 UI) |
| 11 | profile | 프로필 수정 화면 |
| 12 | polish | 빈 상태, 카메라 권한, 동기부여 멘트 |

## 기술 스택
Kotlin · Jetpack Compose · MVVM · Hilt · CameraX · ML Kit Pose Detection · Room · Retrofit+OkHttp · Coroutines+Flow · Compose Navigation

## 디자인
- 다크 모드 고정
- 그린(#4CD964) + 레드(#FF3B30) + 무채색(#121212, #1E1E1E, #FFFFFF, #8E8E93)

## 주요 결정사항
- Android 네이티브 (iOS는 검증 후)
- MediaPipe 제거 → ML Kit Pose 단일 사용 (양손 위치 제스처)
- Claude Haiku API 키 하드코딩 (MVP 한정)
- 서버 없음, 로컬 Room DB만
- 앱 이름 moofit으로 변경
