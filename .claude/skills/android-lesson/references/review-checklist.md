# Review checklist

Run `scripts/check_lesson.py` first; this list covers what a script cannot judge. Read the page once as the learner (knows only earlier lessons), once as a senior Android engineer.

## As the learner
- [ ] Every term is either known from earlier lessons or glossed at first use.
- [ ] For each core concept I can say what problem it solves and what happens at runtime — not just what to type.
- [ ] Following "Thực hành từng bước" alone, I could build the demo without copying from elsewhere.
- [ ] "Chạy thử" tells me what to look for and gives an experiment to try.
- [ ] Each figure taught me something the prose did not; its caption states the takeaway.
- [ ] Exercises are doable with what the lesson taught (Khó may stretch), and each says how to check my answer.
- [ ] Nothing feels skipped between two consecutive paragraphs.

## As the senior
- [ ] No factual error; behaviour claims were verified (docs link or reproduced output). Anything unverifiable is worded as such.
- [ ] Code is idiomatic current Kotlin/Compose, no deprecated APIs, versions match `libs.versions.toml`.
- [ ] Best practice is taught, not just something that works (state hoisting, keys in lazy lists, no work in composition, etc.); simplifications are flagged as such.
- [ ] Lỗi thường gặp are the mistakes people really make, with real messages.
- [ ] The lesson does not contradict earlier or later lessons in `COURSE`.

## As the editor
- [ ] Voice matches the style guide and the neighbouring lessons.
- [ ] Light and dark mode: every figure, callout and table readable.
- [ ] Screenshots show the state the text describes; clips show the interaction described.
