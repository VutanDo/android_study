package com.example.myapplication.course.p4.adaptive

import kotlin.math.pow

// region width-class
/** Ba mức bề rộng cửa sổ dùng trong bài (đơn vị dp). */
enum class WidthClass { Compact, Medium, Expanded }

/** Ngưỡng 600 và 840 dp theo window size class của Android. Hàm thuần nên test được trên JVM. */
fun widthClassOf(widthDp: Float): WidthClass = when {
    widthDp >= 840f -> WidthClass.Expanded
    widthDp >= 600f -> WidthClass.Medium
    else -> WidthClass.Compact
}

/** List-detail chỉ chia đôi ở Expanded; Medium vẫn một khung vì mỗi khung sẽ quá hẹp. */
fun paneCountFor(widthClass: WidthClass): Int = if (widthClass == WidthClass.Expanded) 2 else 1
// endregion

// region contrast
/** Độ sáng tương đối theo WCAG của một màu sRGB 0xRRGGBB (bỏ qua alpha). */
fun relativeLuminance(rgb: Long): Double {
    fun channel(shift: Int): Double {
        val c = ((rgb shr shift) and 0xFF) / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
}

/** Tỉ lệ tương phản giữa hai màu, từ 1.0 (trùng màu) tới 21.0 (đen trên trắng). */
fun contrastRatio(first: Long, second: Long): Double {
    val a = relativeLuminance(first)
    val b = relativeLuminance(second)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}
// endregion

// region spoken
/** Câu trình đọc màn hình đọc cho phần chấm sao, thay vì năm ký tự ★ rời rạc. */
fun ratingDescription(stars: Int, max: Int = 5): String = "Đánh giá $stars trên $max sao"
// endregion
