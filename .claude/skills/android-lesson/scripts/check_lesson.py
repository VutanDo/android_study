#!/usr/bin/env python3
"""Kiểm tra cấu trúc và tiêu chuẩn tối thiểu của trang bài học trong course/.

    python3 .claude/skills/android-lesson/scripts/check_lesson.py              # mọi bài
    python3 .claude/skills/android-lesson/scripts/check_lesson.py course/p1/05-state.html

ERROR = vi phạm cấu trúc (phải sửa). WARN = dưới chuẩn chất lượng (nên sửa, hoặc có lý do rõ ràng).
Exit 1 nếu có ERROR. Không thay thế việc đọc lại bằng mắt: script chỉ đếm và đối chiếu.
"""
from __future__ import annotations

import html
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[4]
COURSE = ROOT / "course"
SECTIONS = ["Khái niệm", "Thực hành từng bước", "Chạy thử", "Lỗi thường gặp", "Bài tập", "Tự kiểm tra"]
LEVELS = ["Dễ", "Trung bình", "Khó"]
MIN = {"svg": 3, "errors": 4, "checklist": 4, "words": 2500}


def text_of(fragment: str) -> str:
    fragment = re.sub(r"<(pre|svg|script|style)\b.*?</\1>", " ", fragment, flags=re.S)
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", fragment))).strip()


def check(page: Path, lesson_ids: set[str]) -> tuple[list[str], list[str]]:
    s = page.read_text(encoding="utf-8")
    err, warn = [], []

    m = re.search(r'<body[^>]*data-lesson="(\d{4})"', s)
    if not m:
        err.append("thiếu data-lesson trên <body>")
    elif m.group(1) not in lesson_ids:
        err.append(f"data-lesson={m.group(1)} chưa có trong COURSE (course/assets/course.js)")
    for need in ('id="sidebar"', 'id="pager"', "../assets/course.js", "../assets/style.css", 'class="goals"'):
        if need not in s:
            err.append(f"thiếu {need}")

    # Sáu mục h2 bắt buộc, đúng thứ tự (được phép chèn h2 phụ ở giữa)
    h2 = [text_of(x) for x in re.findall(r"<h2[^>]*>(.*?)</h2>", s, re.S)]
    pos = -1
    for name in SECTIONS:
        idx = next((i for i, t in enumerate(h2) if name in t), None)
        if idx is None:
            err.append(f"thiếu mục h2 '{name}'")
        elif idx < pos:
            err.append(f"mục '{name}' sai thứ tự")
        else:
            pos = idx

    # Hình minh họa
    figs = re.findall(r'<figure class="diagram">(.*?)</figure>', s, re.S)
    if len(figs) < MIN["svg"]:
        warn.append(f"chỉ {len(figs)} hình SVG (chuẩn ≥ {MIN['svg']})")
    for i, f in enumerate(figs, 1):
        if "<svg" in f and "aria-label" not in f:
            warn.append(f"hình SVG thứ {i} thiếu aria-label")
        if "<figcaption" not in f:
            err.append(f"hình SVG thứ {i} thiếu figcaption")
    nums = [int(n) for n in re.findall(r"<figcaption>\s*<b>Hình (\d+)", s)]
    if nums != list(range(1, len(nums) + 1)):
        err.append(f"số thứ tự hình không liên tục: {nums}")

    # Ảnh / video phải tồn tại
    for src in re.findall(r'(?:src)="(\.\./assets/(?:img|video)/[^"]+)"', s):
        if not (page.parent / src).resolve().is_file():
            err.append(f"không có file {src} (chạy course/tools/capture.py)")
    for tag in re.findall(r"<img\b[^>]*>", s):
        if 'alt="' not in tag or 'alt=""' in tag:
            err.append(f"ảnh thiếu alt: {tag[:60]}")

    # Lỗi thường gặp, bài tập, checklist
    errors = len(re.findall(r'<details class="error"', s))
    if errors < MIN["errors"]:
        warn.append(f"chỉ {errors} mục 'Lỗi thường gặp' (chuẩn ≥ {MIN['errors']})")
    lvls = [text_of(x) for x in re.findall(r'<div class="lv">(.*?)</div>', s, re.S)]
    for lv in LEVELS:
        if not any(lv == x or x.startswith(lv) for x in lvls):
            err.append(f"thiếu bài tập mức '{lv}'")
    exercises = re.findall(r'<div class="exercise">(.*?)(?=<div class="exercise">|<h2)', s, re.S)
    for i, ex in enumerate(exercises, 1):
        if "<details" not in ex:
            warn.append(f"bài tập thứ {i} không có lời giải/gợi ý ẩn")
    checklist = "".join(re.findall(r'<ul class="checklist">(.*?)</ul>', s, re.S))
    checks = checklist.count('type="checkbox"')
    if checks < MIN["checklist"]:
        warn.append(f"checklist chỉ {checks} mục (chuẩn ≥ {MIN['checklist']})")

    # Độ sâu: số từ phần chữ (không tính code, SVG)
    words = len(text_of(s.split("<main>", 1)[-1]).split())
    if words < MIN["words"]:
        warn.append(f"{words} từ phần chữ (chuẩn ≥ {MIN['words']}; có thể chưa đủ sâu)")

    # Dấu hiệu nội dung chưa kiểm chứng
    if re.search(r"minh họa\)|\(minh họa|chưa kiểm chứng|TODO|FIXME", text_of(s)):
        warn.append("có đoạn đánh dấu 'minh họa'/TODO: kiểm chứng bằng chạy thật hoặc tài liệu chính thức")
    return err, warn


def main() -> int:
    js = (COURSE / "assets/course.js").read_text(encoding="utf-8")
    lesson_ids = set(re.findall(r'id:\s*"(\d{4})"', js))
    pages = [Path(p).resolve() for p in sys.argv[1:]] or sorted(COURSE.glob("p*/*.html"))
    total_err = 0
    for page in pages:
        err, warn = check(page, lesson_ids)
        total_err += len(err)
        status = "❌" if err else ("⚠️ " if warn else "✅")
        print(f"{status} {page.relative_to(ROOT)}")
        for e in err:
            print(f"   ERROR {e}")
        for w in warn:
            print(f"   WARN  {w}")
    sync = subprocess.run([sys.executable, str(COURSE / "tools/build.py"), "--check"], capture_output=True, text=True)
    if sync.returncode:
        total_err += 1
        print("❌ code trong HTML lệch với Kotlin:\n" + sync.stdout)
    return 1 if total_err else 0


if __name__ == "__main__":
    sys.exit(main())
