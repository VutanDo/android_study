#!/usr/bin/env python3
"""Chụp ảnh và quay video demo trên emulator cho các trang bài học.

Cần: emulator đang chạy, app đã cài (./gradlew installDebug).

    python3 course/tools/capture.py shots            # chụp mọi ảnh mà các trang tham chiếu (../assets/img/<id>.png)
    python3 course/tools/capture.py shots 0105-form  # chỉ chụp các id chỉ định
    python3 course/tools/capture.py clips            # quay mọi clip khai báo trong course/tools/clips.json
    python3 course/tools/capture.py clips 0108-args

Clip được lưu ở course/assets/video/<id>.mp4; nhúng bằng
    <video src="../assets/video/<id>.mp4" autoplay loop muted playsinline></video>

clips.json: { "<demo-id>": { "steps": [ ... ] } }, mỗi bước là một mảng:
    ["sleep", giây]                 ["tapText", "Chữ trên nút"]   (tìm qua uiautomator, bền hơn tọa độ)
    ["tap", x, y]                   ["text", "chuỗi gõ vào"]       ["key", "BACK"]
    ["swipe", x1, y1, x2, y2, ms]   ["rotate", 0|1]                 (0 = dọc, 1 = ngang)
"""
from __future__ import annotations

import json
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
COURSE = ROOT / "course"
ADB = os.environ.get("ADB", str(Path.home() / "Library/Android/sdk/platform-tools/adb"))
ACTIVITY = "com.example.myapplication/.MainActivity"
LAUNCH_WAIT = 3.0


def adb(*args: str, check: bool = True, **kw) -> subprocess.CompletedProcess:
    return subprocess.run([ADB, *args], check=check, **kw)


def splash_visible() -> bool:
    out = adb("shell", "dumpsys", "window", "windows", capture_output=True, text=True).stdout
    return f"Splash Screen {ACTIVITY.split('/')[0]}" in out


def launch(demo: str) -> None:
    adb("shell", "am", "start", "-S", "-W", "-n", ACTIVITY, "--es", "demo", demo, stdout=subprocess.DEVNULL)
    # `am start -W` trả về khi khung hình đầu (có thể là splash) được vẽ; bản debug khởi động chậm,
    # nên chờ tới khi cửa sổ splash biến mất rồi mới cho nội dung thời gian ổn định.
    deadline = time.time() + 30
    while splash_visible() and time.time() < deadline:
        time.sleep(0.5)
    time.sleep(LAUNCH_WAIT)


def referenced(kind: str) -> list[str]:
    pattern = re.compile(rf"assets/{kind}/([0-9a-z-]+)\.(?:png|mp4)")
    ids = {m for page in COURSE.glob("p*/*.html") for m in pattern.findall(page.read_text(encoding="utf-8"))}
    return sorted(ids)


def shots(ids: list[str]) -> None:
    out = COURSE / "assets/img"
    out.mkdir(parents=True, exist_ok=True)
    for demo in ids or referenced("img"):
        launch(demo)
        png = adb("exec-out", "screencap", "-p", capture_output=True).stdout
        (out / f"{demo}.png").write_bytes(png)
        print("ảnh:", demo)


def locate(label: str) -> tuple[int, int]:
    """Tọa độ tâm của phần tử có text/content-desc = label (uiautomator dump, mất ~3 giây)."""
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml", stdout=subprocess.DEVNULL)
    xml = adb("exec-out", "cat", "/sdcard/ui.xml", capture_output=True).stdout
    for node in ET.fromstring(xml).iter("node"):
        if label in (node.get("text"), node.get("content-desc")):
            x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds", "")))
            return (x1 + x2) // 2, (y1 + y2) // 2
    raise SystemExit(f"Không thấy phần tử có chữ '{label}' trên màn hình")


def resolve(demo: str, steps: list) -> list:
    """Chạy thử một lượt (không quay) để đổi mọi tapText thành tap tọa độ, nhờ đó clip không có khoảng chết."""
    launch(demo)
    resolved = []
    for step in steps:
        if step[0] == "tapText":
            step = ["tap", *locate(step[1])]
        run_step(step)
        resolved.append(step)
    run_step(["rotate", 0])
    return resolved


def run_step(step: list) -> None:
    op, *a = step
    if op == "sleep":
        time.sleep(float(a[0]))
    elif op == "tap":
        adb("shell", "input", "tap", *map(str, a))
    elif op == "swipe":
        adb("shell", "input", "swipe", *map(str, a))
    elif op == "text":
        adb("shell", "input", "text", a[0].replace(" ", "%s"))
    elif op == "key":
        adb("shell", "input", "keyevent", f"KEYCODE_{a[0]}")
    elif op == "rotate":
        adb("shell", "settings", "put", "system", "accelerometer_rotation", "0")
        adb("shell", "settings", "put", "system", "user_rotation", str(a[0]))
    else:
        raise SystemExit(f"Bước không hợp lệ: {step}")
    time.sleep(0.6)  # để người xem kịp thấy từng thao tác


def clips(ids: list[str]) -> None:
    spec = json.loads((COURSE / "tools/clips.json").read_text(encoding="utf-8"))
    out = COURSE / "assets/video"
    out.mkdir(parents=True, exist_ok=True)
    for demo in ids or sorted(spec):
        steps = resolve(demo, spec[demo]["steps"])
        launch(demo)
        remote = f"/sdcard/{demo}.mp4"
        rec = subprocess.Popen([ADB, "shell", "screenrecord", "--bit-rate", "2000000", "--size", "540x1200", remote])
        time.sleep(1.0)
        try:
            for step in steps:
                run_step(step)
            time.sleep(1.0)
        finally:
            adb("shell", "pkill", "-INT", "screenrecord", check=False)
            rec.wait()
            run_step(["rotate", 0])
        time.sleep(1.0)  # chờ file mp4 được ghi xong
        adb("pull", remote, str(out / f"{demo}.mp4"), stdout=subprocess.DEVNULL)
        adb("shell", "rm", remote)
        print("clip:", demo)


if __name__ == "__main__":
    if len(sys.argv) < 2 or sys.argv[1] not in ("shots", "clips"):
        raise SystemExit(__doc__)
    {"shots": shots, "clips": clips}[sys.argv[1]](sys.argv[2:])
