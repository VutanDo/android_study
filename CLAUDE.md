# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Single-module Android app (`:app`), Kotlin + Jetpack Compose (Material 3), freshly generated from the Android Studio template. Package / applicationId: `com.example.myapplication`. Entry point is `MainActivity` (a `ComponentActivity` calling `setContent { MyApplicationTheme { … } }`); theme lives in `ui/theme/` (Color, Theme, Type).

## Toolchain (non-obvious, verified)

- **JDK 17** (Zulu 17 at `/Library/Java/JavaVirtualMachines/zulu-17.jdk`). The Gradle daemon JVM is pinned in `gradle/gradle-daemon-jvm.properties` (`toolchainVersion=17`); change it only via `./gradlew updateDaemonJvm --jvm-version=<N>`, not by hand. Bytecode target stays Java 11 (`compileOptions` in `app/build.gradle.kts`).
- Gradle 9.6.0, AGP 9.5.3, Kotlin 2.5.0 (raised from 2.2.10: current libraries such as Coil 3.7 ship Kotlin 2.5 metadata; AGP 9.5.3 accepts a newer KGP via the compose plugin version), KSP 2.3.16, Compose BOM 2026.02.01. Versions are in `gradle/libs.versions.toml` (version catalog); add dependencies there, not inline.
- `compileSdk` 37.2 (`release(37) { minorApiLevel = 2 }`, required by Compose 1.13 / Coil 3.7), `targetSdk` 37, **`minSdk` 35**. minSdk was lowered from 37 on purpose: API 37 emulator images crash on this Mac (see below).
- AGP 9 DSL: `compileSdk { version = release(37) }`, `optimization { … }` in release, and R8 keep rules go in `app/src/main/keepRules/` (not `proguard-rules.pro`).
- Configuration cache and build cache are enabled in `gradle.properties`.
- Hilt 2.61: `CourseApplication` is `@HiltAndroidApp`, `MainActivity` is `@AndroidEntryPoint` (a `FragmentActivity`). Hilt bundles a `kotlin-metadata-jvm` that reads only up to Kotlin 2.4, so `ksp(libs.kotlin.metadata.jvm)` pins it to the project Kotlin version; keep it in step when upgrading Kotlin.

## Commands

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 17)

./gradlew assembleDebug                 # build APK -> app/build/outputs/apk/debug/
./gradlew installDebug                  # build + install on running emulator/device
./gradlew test                          # JVM unit tests (app/src/test)
./gradlew connectedAndroidTest          # instrumented tests (needs running emulator)
./gradlew lint                          # Android lint

# single test
./gradlew :app:testDebugUnitTest --tests "com.example.myapplication.ExampleUnitTest.addition_isCorrect"
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.myapplication.ExampleInstrumentedTest

# launch app after install
~/Library/Android/sdk/platform-tools/adb shell am start -n com.example.myapplication/.MainActivity
```

## Emulator

- Use AVD `Medium_Phone_API_35` (Android 15, google_apis x86_64, 6 GB data / 4 GB RAM): `~/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_35 &`, then wait for `adb shell getprop sys.boot_completed` == `1`.
- **Do not use API 37 images** (37.0 / 37.2) on this host (Intel Mac, AMD Radeon Pro 560X): surfaceflinger crash-loops with `Assertion failed: !rcEnc->featureInfo()->hasReadColorBufferDma` in every GPU mode.
- `avdmanager create avd` defaults to an 800 MB data partition / 1.5 GB RAM, which fills up and kills system_server. Always raise `disk.dataPartition.size` and `hw.ramSize` in the AVD's `config.ini`.

More detail: `.claude/memory/lessons/android-emulator.md`.

## Course (`course/`)

Vietnamese Android course as static HTML (open `course/index.html`). Lesson structure: `course/_template.html`; lesson list/sidebar: `COURSE` in `course/assets/course.js`. Demo screens live in `app/src/main/java/com/example/myapplication/course/` (each lesson exports `val lessonXXXXDemos: List<Demo>`, registered in `course/DemoRegistry.kt`); `MainActivity` is the demo launcher.

```bash
python3 course/tools/build.py           # sync code blocks that have data-src="<path>.kt#region" from Kotlin sources
python3 course/tools/build.py --check   # fail if HTML drifted from Kotlin (run after any demo .kt change)
python3 course/tools/capture.py shots   # screenshots -> course/assets/img/<demo-id>.png (emulator running, app installed)
python3 course/tools/capture.py clips   # videos per course/tools/clips.json -> course/assets/video/<demo-id>.mp4
```

- Never hand-edit a code block that has `data-src`; edit the Kotlin (`// region name` … `// endregion`) and run build.py.
- The cart bugs in demo `0003-debugger` are intentional (debugging exercise).
