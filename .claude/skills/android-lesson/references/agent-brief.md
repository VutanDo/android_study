# Brief chung cho agent viết bài (worktree)

1. Đầu tiên: `cp /Users/mac/Documents/mobile/demo1/local.properties .` (file gitignored, cần để build).
   `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`.
2. Đọc `.claude/skills/android-lesson/SKILL.md` và các file trong `references/` rồi làm theo. Đọc `CLAUDE.md`, `course/_template.html`, `COURSE` trong `course/assets/course.js`, và 1–2 bài lân cận để giữ giọng văn.
3. Chỉ sửa file của mình: HTML bài của mình, `app/src/main/java/com/example/myapplication/course/<pN>/LessonXXXX.kt` của mình (+ subpackage riêng `course/<pN>/<tên>/`), test trong `app/src/test/java/com/example/myapplication/course/<pN>/`. KHÔNG sửa `course.js`, `style.css`, `DemoRegistry.kt` (bài đã được đăng ký sẵn qua `lessonXXXXDemos`), `clips.json`, `MainActivity.kt`, build files.
   - Cần dependency mới → tránh; nếu bắt buộc thì KHÔNG tự thêm, ghi trong báo cáo.
   - Cần sửa file chung → ghi trong báo cáo, lead sẽ làm.
4. Giữ ổn định: demo id và `data-src` hiện có (bài đang có). Không bao giờ sửa tay khối `data-src`; sửa Kotlin rồi `python3 course/tools/build.py`.
5. Demo: mỗi demo id dạng `XXXX-ten`, trạng thái ban đầu có ý nghĩa (ảnh chụp ngay khi mở, không thao tác). Networking: không phụ thuộc internet thật (fake interceptor / dữ liệu local / MockWebServer trong test).
6. Ảnh: `../assets/img/<demo-id>.png` (lead chụp sau khi merge). Clip: `../assets/video/<demo-id>.mp4` trong `<video controls muted loop playsinline>`; mô tả bước quay trong báo cáo theo cú pháp clips.json: `[["sleep",1],["tapText","Nút"],["text","abc"],["key","BACK"],["swipe",x1,y1,x2,y2]]`.
7. Kiểm tra trong worktree: `./gradlew -q :app:compileDebugKotlin` và test của mình `./gradlew :app:testDebugUnitTest --tests "com.example.myapplication.course.<pN>.*"`; `python3 course/tools/build.py --check`; `python3 .claude/skills/android-lesson/scripts/check_lesson.py <file.html>` — chỉ chấp nhận lỗi thiếu ảnh/video.
8. KHÔNG dùng emulator (lead dùng). Điều gì cần xác minh trên máy (output Logcat, hành vi lifecycle, thứ tự callback…) → ghi "VERIFY:" kèm lệnh adb chính xác + kết quả mong đợi. Không viết output "minh họa" mà ghi rõ VERIFY.
9. Xong: `git add -A && git commit -m "..."` trên nhánh worktree (kết thúc message bằng `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`).
10. Báo cáo cuối (ngắn): file đã tạo/sửa; demo id; clip (bước); VERIFY; dependency/file chung cần đổi; số từ (check_lesson) từng bài; tên nhánh.

## Quy tắc chung khi nhiều bài cùng chạy trong một app (Phần 2+)
- Hilt: một đồ thị Hilt cho cả app. KHÔNG khai báo binding không qualifier cho kiểu chung (OkHttpClient, Retrofit, Json, RoomDatabase, DataStore, CoroutineDispatcher…). Dùng `@Qualifier` riêng theo bài (ví dụ `@Lesson0206Client`) hoặc kiểu riêng của bài. Module đặt trong package của bài.
- Room: mỗi bài một `@Database` riêng, tên file DB riêng (`lesson0204.db`), không export schema (exportSchema = false) trừ bài migration (khi đó ghi lại trong báo cáo).
- DataStore: tên file riêng theo bài, tạo bằng `preferencesDataStore(name = "lesson0205")` một lần ở top-level.
- WorkManager: đã có `HiltWorkerFactory` trong `CourseApplication` (Configuration.Provider) + `androidx.hilt:hilt-work`. Dùng `@HiltWorker` + `@AssistedInject`. Unique work name có tiền tố bài.
- Quyền INTERNET, POST_NOTIFICATIONS đã có trong Manifest. Notification channel id có tiền tố bài.
- Mạng: emulator có thể không có internet. Demo phải chạy được offline: dùng OkHttp `Interceptor` giả trả JSON cục bộ (bật mặc định), có công tắc thử mạng thật. Test dùng `mockwebserver3`.
- ViewModel trong demo: `hiltViewModel()` hoặc `viewModel()`; demo được mở trong `MainActivity` (@AndroidEntryPoint) nên Hilt dùng được.
