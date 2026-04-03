# Phase 0: Project Setup

## 사전 준비

먼저 아래 문서들을 반드시 읽고 프로젝트의 전체 아키텍처와 설계 의도를 완전히 이해하라:

- `docs/prd.md` — 제품 요구사항, 디자인 원칙, 제약조건
- `docs/code-architecture.md` — 프로젝트 구조, 기술 스택
- `docs/adr.md` — 아키텍처 결정 기록 (Hilt, Room, ML Kit 등)

## 작업 내용

Android 프로젝트를 처음부터 생성한다. 프로젝트 루트에 표준 Android/Gradle 구조를 만든다.

### 1. 프로젝트 기본 구조

```
app/
├── src/main/
│   ├── java/com/mofit/app/
│   │   ├── MofitApp.kt          -- @HiltAndroidApp Application 클래스
│   │   ├── MainActivity.kt      -- @AndroidEntryPoint, setContent만
│   │   └── di/
│   │       └── AppModule.kt     -- @Module @InstallIn(SingletonComponent) 빈 모듈
│   ├── res/
│   │   ├── values/
│   │   │   ├── strings.xml      -- app_name = "모핏"
│   │   │   ├── colors.xml       -- 빈 파일 (Compose에서 관리)
│   │   │   └── themes.xml       -- 빈 테마 (Compose에서 관리)
│   │   └── mipmap-*/            -- 기본 런처 아이콘 (Android 기본)
│   └── AndroidManifest.xml
├── build.gradle.kts
└── src/test/java/com/mofit/app/  -- 빈 테스트 디렉토리
```

### 2. Gradle 설정

**`build.gradle.kts` (프로젝트 루트):**
- AGP 8.7.x, Kotlin 2.0.x, KSP 플러그인
- Hilt 플러그인

**`app/build.gradle.kts`:**
- `applicationId`: `com.mofit.app`
- `minSdk`: 26
- `targetSdk`: 34
- `compileSdk`: 35
- `versionCode`: 1, `versionName`: "0.1.0"
- Kotlin JVM target: 21
- Compose 활성화 (`buildFeatures { compose = true }`)

**의존성 (버전 카탈로그 없이 직접 선언):**

Core:
- `androidx.core:core-ktx`
- `androidx.lifecycle:lifecycle-runtime-ktx`
- `androidx.activity:activity-compose`

Compose (BOM 사용):
- `androidx.compose:compose-bom` (최신 안정)
- `androidx.compose.ui:ui`
- `androidx.compose.ui:ui-graphics`
- `androidx.compose.material3:material3`
- `androidx.compose.ui:ui-tooling-preview`
- `androidx.navigation:navigation-compose`

Hilt:
- `com.google.dagger:hilt-android`
- `com.google.dagger:hilt-compiler` (KSP)
- `androidx.hilt:hilt-navigation-compose`

Room:
- `androidx.room:room-runtime`
- `androidx.room:room-ktx`
- `androidx.room:room-compiler` (KSP)

CameraX:
- `androidx.camera:camera-core`
- `androidx.camera:camera-camera2`
- `androidx.camera:camera-lifecycle`
- `androidx.camera:camera-view`

ML Kit Pose:
- `com.google.mlkit:pose-detection` (번들 모델)

Network (Claude API용, 나중에 사용):
- `com.squareup.retrofit2:retrofit`
- `com.squareup.retrofit2:converter-gson`
- `com.squareup.okhttp3:okhttp`
- `com.squareup.okhttp3:logging-interceptor`

Coroutines:
- `org.jetbrains.kotlinx:kotlinx-coroutines-android`

Test:
- `junit:junit` (testImplementation)
- `androidx.compose.ui:ui-test-junit4` (androidTestImplementation)

### 3. AndroidManifest.xml

```xml
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.INTERNET" />

<application
    android:name=".MofitApp"
    android:theme="@style/Theme.Mofit"
    ...>
    <activity android:name=".MainActivity"
        android:exported="true"
        android:screenOrientation="portrait">
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
    </activity>
</application>
```

### 4. MainActivity.kt

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 임시: Text("MoFit") — Phase 2에서 테마+네비게이션으로 교체
            Text("MoFit")
        }
    }
}
```

### 5. settings.gradle.kts

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolution {
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "moofit"
include(":app")
```

### 6. gradle.properties, gradle-wrapper.properties

- `gradle.properties`: `android.useAndroidX=true`, `android.nonTransitiveRClasses=true`, `org.gradle.jvmargs=-Xmx2048m`
- Gradle wrapper: 8.9 이상

### 7. .gitignore

루트에 Android 표준 .gitignore 생성:
- `*.iml`, `.gradle/`, `local.properties`, `.idea/`, `build/`, `captures/`, `.externalNativeBuild/`, `.cxx/`, `*.apk`, `*.aab`

## Acceptance Criteria

```bash
cd "C:/Users/TAE/Desktop/CLAUDE/웨이트" && ./gradlew assembleDebug
```

컴파일 에러 없이 APK가 생성되어야 한다.

## AC 검증 방법

위 AC 커맨드를 실행하라. 모두 통과하면 `/tasks/0-mvp/index.json`의 phase 0 status를 `"completed"`로 변경하라.
수정 3회 이상 시도해도 실패하면 status를 `"error"`로 변경하고, 에러 내용을 index.json의 해당 phase에 `"error_message"` 필드로 기록하라.
작업 중 사용자 개입이 반드시 필요한 상황이 발생하면 status를 `"blocked"`로, `"blocked_reason"` 필드에 사유를 구체적으로 기록하고 작업을 즉시 중단하라.

## 주의사항

- Android Studio 프로젝트 생성 마법사를 사용하지 마라. 파일을 직접 생성하라.
- 버전 카탈로그(libs.versions.toml) 사용하지 마라. build.gradle.kts에 직접 선언.
- 이 phase에서는 Room Entity, DAO, Compose 화면 등을 만들지 마라. 빈 뼈대만 생성.
- `local.properties`에 SDK 경로가 필요하다. `sdk.dir`을 시스템에 맞게 설정하라. 일반적으로 Windows에서는 `C:\\Users\\{username}\\AppData\\Local\\Android\\Sdk`.
- Compose Compiler는 Kotlin 2.0부터 Kotlin 플러그인에 내장되어 있으므로 별도 `composeCompiler` 설정이나 `compose-compiler` 의존성을 추가하지 마라.
