#!/usr/bin/env python3
"""Đồng bộ code trong các trang bài học với file Kotlin thật.

Một khối code trong HTML được gắn nguồn bằng thuộc tính data-src:

    <div class="code" data-src="course/p1/Lesson0105.kt#counter"><div class="file">…</div><pre><code>…</code></pre></div>

- Đường dẫn tính từ app/src/main/java/com/example/myapplication/ (hoặc từ gốc repo nếu bắt đầu bằng "/").
- "#ten" lấy vùng giữa `// region ten` và `// endregion` (cú pháp gập code của Android Studio).
  Không có "#ten" thì lấy cả file. Các dòng region/endregion luôn bị bỏ khỏi phần hiển thị.

Cách dùng (từ gốc repo):
    python3 course/tools/build.py          # ghi lại nội dung các khối code
    python3 course/tools/build.py --check  # chỉ kiểm tra, exit 1 nếu HTML lệch với Kotlin
"""
from __future__ import annotations

import html
import re
import sys
import textwrap
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SRC_BASE = ROOT / "app/src/main/java/com/example/myapplication"
COURSE = ROOT / "course"

BLOCK = re.compile(
    r'(<div class="code[^"]*" data-src="(?P<src>[^"]+)">(?:(?!<pre>).)*?<pre><code[^>]*>)(?P<body>.*?)(</code></pre>)',
    re.S,
)
REGION = re.compile(r"^\s*//\s*region\b\s*(?P<name>\S+)?")
ENDREGION = re.compile(r"^\s*//\s*endregion\b")


def resolve(src: str) -> tuple[Path, str | None]:
    path, _, region = src.partition("#")
    file = ROOT / path.lstrip("/") if path.startswith("/") else SRC_BASE / path
    return file, region or None


def extract(file: Path, region: str | None) -> str:
    if not file.is_file():
        raise SystemExit(f"Không tìm thấy file: {file.relative_to(ROOT)}")
    lines = file.read_text(encoding="utf-8").splitlines()
    if region is not None:
        start = depth = None
        for i, line in enumerate(lines):
            m = REGION.match(line)
            if start is None:
                if m and m.group("name") == region:
                    start, depth = i + 1, 1
                continue
            if m:
                depth += 1
            elif ENDREGION.match(line):
                depth -= 1
                if depth == 0:
                    lines = lines[start:i]
                    break
        else:
            raise SystemExit(f"Không tìm thấy region '{region}' trong {file.relative_to(ROOT)}")
    kept = [l for l in lines if not (REGION.match(l) or ENDREGION.match(l))]
    return textwrap.dedent("\n".join(kept)).strip("\n")


def build(page: Path) -> tuple[str, list[str]]:
    text = page.read_text(encoding="utf-8")
    changed: list[str] = []

    def repl(m: re.Match) -> str:
        code = extract(*resolve(m.group("src")))
        body = "\n" + html.escape(code, quote=False) + "\n"
        if html.unescape(m.group("body")).strip("\n") != code:
            changed.append(m.group("src"))
        return m.group(1) + body + m.group(4)

    return BLOCK.sub(repl, text), changed


def main() -> int:
    check = "--check" in sys.argv
    stale = 0
    for page in sorted(COURSE.glob("p*/*.html")):
        new, changed = build(page)
        if not changed:
            continue
        stale += len(changed)
        rel = page.relative_to(ROOT)
        for src in changed:
            print(f"{'LỆCH' if check else 'cập nhật'}: {rel} ← {src}")
        if not check:
            page.write_text(new, encoding="utf-8")
    if check and stale:
        print(f"\n{stale} khối code lệch với Kotlin. Chạy: python3 course/tools/build.py")
        return 1
    print("OK" if not stale else f"Đã cập nhật {stale} khối code.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
