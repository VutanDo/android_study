---
name: android-lesson
description: Write, revise, review or extend lessons of the Vietnamese Android course in course/ (HTML pages with SVG figures, emulator screenshots/clips, Compose demo code, exercises). Use this whenever the task touches a course lesson or the course syllabus — writing a new lesson or a new Phần, deepening/fixing an existing bài, adding figures, demos, screenshots, clips or exercises, reviewing lessons for accuracy or consistency, or delegating lesson work to subagents (pass this skill's path to each subagent). Also use when the user says "viết bài", "bài học", "khóa học", "Phần 2", "sửa bài", "thêm hình minh họa", even without naming the skill.
---

# Android lesson

The course teaches Android (Kotlin, Jetpack Compose, Material 3) to Vietnamese learners, from zero to expert, as static HTML in `course/`. Every lesson pairs clear explanation and hand-drawn figures with demo code that really runs in this project's app, so what the page says can be seen on the emulator.

The bar is a lesson a beginner can follow alone **and** a senior would not catch lying. Most failures so far came from three things — keep them in mind throughout:
- **Thin explanation.** Prose was compressed; a reader learned *what* to type but not *why it works*. Depth is the point of this course.
- **Unverified claims.** Menu paths, logcat output and API behaviour written from memory. Verify, or say plainly it is an example.
- **Drift and inconsistency.** Code in HTML copied by hand diverged from Kotlin; parallel writers produced different voices and lengths.

## Before writing

1. Read the project `CLAUDE.md` ("Course" section and toolchain facts), `course/_template.html` (required markup), `COURSE` in `course/assets/course.js` (ids, files, order).
2. Read the previous and next lesson in `COURSE`: reuse their examples and vocabulary, refer back ("ở bài 1.3…") instead of re-explaining, and do not teach ahead of what the learner knows.
3. Read [references/style-guide.md](references/style-guide.md) before writing any prose — voice, structure of each section, depth expectations, terminology.

## Workflow

### 1. Demo code first
Write the Kotlin before the page, because the page quotes it and the screenshots come from it.
- File `app/src/main/java/com/example/myapplication/course/p<N>/Lesson<PPLL>.kt`, package `com.example.myapplication.course.p<N>`, exporting `val lesson<PPLL>Demos: List<Demo>`; add it to `course/DemoRegistry.kt`. Large demos (a project app) go in a subpackage.
- Demo ids `<PPLL>-<slug>`. Each demo is a self-contained composable in its own `Scaffold` with insets, fits a 1080×2400 screen, and its **initial state is meaningful** (pre-seeded data, a state worth showing) because screenshots are taken at launch.
- Wrap every part the page will show in `// region <name>` … `// endregion`.
- Use the versions in `gradle/libs.versions.toml`; add dependencies there. No deprecated APIs.
- Compile: `export JAVA_HOME=$(/usr/libexec/java_home -v 17) && ./gradlew :app:compileDebugKotlin`. If other writers are editing the project concurrently, coordinate (the lead compiles) rather than fighting over Gradle locks.

### 2. Verify facts
For every non-obvious claim (API behaviour, lifecycle order, defaults, menu paths, error messages), check developer.android.com / kotlinlang.org or reproduce it on the emulator. Behaviour you can reproduce — logcat order on rotation, what survives process death, an error message — reproduce and paste the real output. When something genuinely cannot be checked here (an Android Studio menu that changes between versions), say so in the text ("tên menu có thể khác tùy phiên bản") rather than presenting a guess as fact.

### 3. Write the page
Copy `course/_template.html` to `course/p<N>/<LL>-<slug>.html`, keep its markup and CSS classes, and follow the section guidance in the style guide. Then:
- Code from demo files: `<div class="code" data-src="course/p1/Lesson0105.kt#counter">` with an empty `<pre><code></code></pre>`, then run `python3 course/tools/build.py`. Never hand-edit a `data-src` block. Short illustrative snippets (wrong-vs-right, fragments with `…`) are hand-written and have no `data-src`.
- Figures: read [references/svg-guide.md](references/svg-guide.md). At least 3 per lesson, each explaining something prose alone explains badly (a flow, a tree, a before/after, a timeline).
- Screenshots `../assets/img/<demo-id>.png` in `.phone` frames; interactions (navigation, typing, swipe, rotation) deserve a clip `../assets/video/<demo-id>.mp4` (`<video src=… autoplay loop muted playsinline>`), declared in `course/tools/clips.json`.
- Add or update the lesson entry in `COURSE`.

### 4. Capture and check
```bash
./gradlew installDebug
python3 course/tools/capture.py shots <ids…>     # emulator Medium_Phone_API_35 must be running
python3 course/tools/capture.py clips <ids…>
python3 .claude/skills/android-lesson/scripts/check_lesson.py course/p1/<page>.html
```
`check_lesson.py` catches structure errors, missing files, figure numbering, drift (runs `build.py --check`) and flags thin content. Fix every ERROR; treat each WARN as a real gap unless you can say why it does not apply.

Then look at the result, because counts do not show quality: serve `course/` (`python3 -m http.server --directory course`) and view the page in light and dark mode (Playwright `browser_emulate_media`), and look at each screenshot. Finally read the page once as the learner from the previous lesson would, using [references/review-checklist.md](references/review-checklist.md).

### 5. Record progress
Update `.claude/memory/project.md` (what is done, what is pending) so a later session can continue.

## Delegating to subagents
Parallel writers are fine for throughput, but give each one: this skill's path (tell it to read SKILL.md and the references), its lesson ids and files, the neighbouring lessons, and "do not run Gradle; report demo ids". Afterwards the lead registers demos, compiles, captures, runs `check_lesson.py` on all pages, and reads at least one page per writer for voice consistency.
