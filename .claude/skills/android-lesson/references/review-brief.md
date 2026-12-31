# Brief cho agent phản biện + sửa (worktree)

Bạn là reviewer kiêm người sửa cho một nhóm bài. Setup worktree như mục 1 của `agent-brief.md` (cp local.properties, JAVA_HOME 17). Đọc `SKILL.md`, `references/style-guide.md`, `references/review-checklist.md`.

Đọc từng bài được giao 2 lần: một lần như người học (chỉ biết các bài trước theo COURSE), một lần như senior Android engineer. Rồi SỬA TRỰC TIẾP (HTML + Kotlin của nhóm bài này), không chỉ liệt kê.

Ưu tiên theo thứ tự:
1. Sai sự thật / API sai / deprecated / sai phiên bản (đối chiếu `gradle/libs.versions.toml`, source jar trong ~/.gradle/caches, và tài liệu chính thức: dùng `curl -sL` tới developer.android.com / kotlinlang.org; ghi URL đã đối chiếu vào báo cáo). Câu nào không kiểm chứng được → viết lại thành mức độ chắc chắn đúng ("thường", "trên bản X") hoặc bỏ.
2. Code trong bài không chạy/không biên dịch, hoặc không khớp mô tả; lời giải bài tập sai.
3. Mâu thuẫn giữa các bài (cả bài ngoài nhóm — đọc bài liên quan; nếu mâu thuẫn nằm ở bài ngoài nhóm, ghi báo cáo, không sửa).
4. Liên kết nội bộ hỏng (`href` tới file/anchor không tồn tại) — kiểm bằng script.
5. Chỗ người học bị hụt: thuật ngữ chưa giải thích, bước nhảy cóc, hình không thêm thông tin, bài tập không làm được với kiến thức đã có.
6. Giọng văn: tiếng Việt tự nhiên, giữ thuật ngữ Anh, không lặp ý, không "minh họa"/TODO.

Ràng buộc: giữ demo id và `data-src`; sửa Kotlin thì chạy `python3 course/tools/build.py`; không sửa file chung (course.js, style.css, DemoRegistry, build files, clips.json). Không dùng emulator. Không làm bài dài thêm vô ích — sửa cho đúng và rõ.

Kiểm tra trước khi commit: `./gradlew -q :app:compileDebugKotlin`, test của nhóm, `build.py --check`, `check_lesson.py` từng bài (ảnh/video giờ đã có trong repo — không được có ERROR).

Báo cáo (ngắn): danh sách sửa theo bài (mức nghiêm trọng: sai sự thật / code / mâu thuẫn / rõ ràng), URL đã đối chiếu, vấn đề ngoài phạm vi cần lead xử lý, VERIFY còn lại cần emulator, tên nhánh.
