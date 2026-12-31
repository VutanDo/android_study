# Style guide

## Contents
- Reader and voice
- Depth: what "giải thích rõ ràng" means here
- Section by section
- Terminology
- Common writing faults

## Reader and voice

The reader is a Vietnamese learner who read the previous lessons and nothing else. They are smart, motivated and alone — no teacher to ask. Write as a patient senior colleague sitting next to them: "bạn", short sentences, concrete before abstract.

- Vietnamese prose; keep English technical terms (Activity, recomposition, back stack) because that is what they will search for and see in code. Gloss each the first time in the lesson: **recomposition** (tái kết hợp — Compose gọi lại hàm để vẽ lại).
- One idea per paragraph. Lead with the point, then the reason, then an example.
- An analogy is welcome when it maps cleanly onto the mechanism (state = bảng tỉ số, back stack = chồng đĩa). Say where the analogy stops being true.
- No filler ("Như chúng ta đã biết", "Rất đơn giản!"). Never call something easy: if the learner struggles, it tells them they are slow.

## Depth: what "giải thích rõ ràng" means here

A lesson explains *why it works*, not only *what to type*. For each core concept, answer in prose:
1. **Vấn đề gì?** What breaks or is painful without it (show the naive attempt and its failure).
2. **Cơ chế:** what actually happens at runtime, step by step — who calls what, when, where data lives. This is where a figure usually belongs.
3. **Dùng thế nào:** minimal correct code, then the realistic version.
4. **Ranh giới:** when *not* to use it, costs, the common misuse.

Typical lesson: 2,500–4,500 words of prose (code and SVG not counted). If a concept gets one sentence, it was probably not explained. Expert-level parts (Phần 3–4) go further: internals, trade-offs, reading framework source, measuring.

## Section by section

**Header + Mục tiêu** — 3–5 goals phrased as abilities ("Giải thích được vì sao…", "Viết được…"), each one checked again in Tự kiểm tra.

**1. Khái niệm** — the four depth questions per concept, with figures. Link back to earlier lessons instead of repeating them.

**2. Thực hành từng bước** — `ol.steps`; each step says what to create, shows the code (`data-src`), and says what to notice in it and why it is written that way. The learner should be able to build the demo from scratch by following the steps.

**3. Chạy thử** — screenshot/clip plus what to look for, and a small experiment: "đổi X thành Y, chạy lại, bạn sẽ thấy…" with the explanation. Real logcat/terminal output where relevant.

**4. Lỗi thường gặp** — at least 4 `details.error`, each: symptom as the learner sees it (exact error message or behaviour) → cause → fix, with code where useful. Prefer real compiler/runtime messages, reproduced.

**5. Bài tập** — three levels (Dễ / Trung bình / Khó). Dễ practises the lesson directly; Trung bình combines it with an earlier lesson; Khó requires thinking beyond the text. Each has a hidden gợi ý and a full lời giải, and says how to check the result (what should appear, or a test to run).

**6. Tự kiểm tra** — 4–8 checklist items mirroring the goals, phrased so the learner can honestly answer yes/no.

Optional h2 sections between 5 and 6 (e.g. "Tổng kết Phần 1") are fine.

## Terminology

Keep in English, gloss once: Activity, Fragment, Composable, recomposition, state, state hoisting, Modifier, ViewModel, coroutine, Flow, back stack, navigation graph, dependency injection, build variant, Gradle task, lifecycle, callback, lambda, extension function.
Use Vietnamese: giao diện (UI), màn hình, nút, danh sách, thiết bị, ứng dụng/app, dữ liệu, sự kiện, luồng (when it is not a technical Flow/thread), biên dịch, chạy thử.
Be consistent with earlier lessons; grep `course/` before introducing a new translation.

## Common writing faults

- Explaining the code line by line instead of the idea behind it.
- Introducing an API in code before saying what problem it solves.
- Figures that repeat the code as boxes; a figure should show what the code cannot (time, flow, structure, cause→effect).
- Exercises whose solution is a copy of the lesson's code.
- Claims like "Android sẽ gọi onStop sau 5 giây" without a source or a run.
