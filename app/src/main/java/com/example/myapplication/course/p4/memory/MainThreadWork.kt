package com.example.myapplication.course.p4.memory

import android.os.Trace

// region trace-helper
/** Đánh dấu một đoạn code trên system trace. begin và end phải cùng thread, nên [block] không suspend. */
inline fun <T> traceSection(name: String, block: () -> T): T {
    Trace.beginSection(name)
    try {
        return block()
    } finally {
        Trace.endSection()
    }
}
// endregion

// region work
/** Việc tốn CPU thuần túy: đếm số nguyên tố nhỏ hơn [limit] bằng cách thử chia. */
fun countPrimes(limit: Int): Int {
    var count = 0
    for (n in 2 until limit) {
        var d = 2
        var prime = true
        while (d * d <= n) {
            if (n % d == 0) {
                prime = false
                break
            }
            d++
        }
        if (prime) count++
    }
    return count
}
// endregion

// region frame-gap
/** Ghi khoảng cách lớn nhất giữa hai frame liên tiếp. Main thread bị chặn thì khoảng cách này phình ra. */
class FrameGapTracker {
    private var lastFrameNanos = 0L
    var worstGapMs = 0L
        private set

    /** Trả về true khi vừa có kỷ lục mới, để giao diện chỉ cập nhật lúc cần. */
    fun onFrame(frameNanos: Long): Boolean {
        val gapMs = if (lastFrameNanos == 0L) 0 else (frameNanos - lastFrameNanos) / 1_000_000
        lastFrameNanos = frameNanos
        if (gapMs <= worstGapMs) return false
        worstGapMs = gapMs
        return true
    }

    /** Xóa kỷ lục nhưng giữ mốc frame trước, nếu không sẽ bỏ lỡ đúng khoảng trống sắp đo. */
    fun resetWorst() {
        worstGapMs = 0
    }
}
// endregion
