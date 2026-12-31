package com.example.myapplication.course.p4.processdeath

// region detect
enum class ScreenOrigin { FRESH, SAME_PROCESS, AFTER_PROCESS_DEATH }

/**
 * [savedPid] là pid đọc lại từ saved state (null nếu không có gì được khôi phục).
 * Saved state còn mà pid đã khác: process cũ đã chết, Bundle thì vẫn sống.
 */
fun screenOrigin(savedPid: Int?, currentPid: Int): ScreenOrigin = when (savedPid) {
    null -> ScreenOrigin.FRESH
    currentPid -> ScreenOrigin.SAME_PROCESS
    else -> ScreenOrigin.AFTER_PROCESS_DEATH
}
// endregion
