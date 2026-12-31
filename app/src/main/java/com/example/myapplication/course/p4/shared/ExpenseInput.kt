package com.example.myapplication.course.p4.shared

// File này cố ý không import gì của Android hay Java: chép sang commonMain là biên dịch được.

// region format
/** 1234567 -> "1.234.567 đ". Tự viết vì java.text.NumberFormat không tồn tại trong commonMain. */
fun formatVnd(amount: Long): String {
    // Đổi sang chuỗi trước rồi mới bỏ dấu trừ, để Long.MIN_VALUE cũng đúng.
    val digits = amount.toString().removePrefix("-")
    val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
    val sign = if (amount < 0) "-" else ""
    return "$sign$grouped đ"
}
// endregion

// region validate
sealed interface AmountResult {
    data class Valid(val amount: Long) : AmountResult
    data class Invalid(val reason: String) : AmountResult
}

/** Chấp nhận "45000", "45.000", "45k". Trả về kiểu kết quả, không ném exception. */
fun parseAmount(input: String): AmountResult {
    val cleaned = input.trim().lowercase().replace(".", "").replace(" ", "")
    if (cleaned.isEmpty()) return AmountResult.Invalid("Bạn chưa nhập số tiền")
    val thousand = cleaned.endsWith("k")
    val number = cleaned.removeSuffix("k")
    if (number.isEmpty() || number.any { it !in '0'..'9' }) {
        return AmountResult.Invalid("Chỉ nhập chữ số, ví dụ 45000 hoặc 45k")
    }
    val value = number.toLongOrNull()
    val factor = if (thousand) 1_000L else 1L
    return when {
        value == null || value > MAX_AMOUNT / factor -> AmountResult.Invalid("Số tiền quá lớn")
        value == 0L -> AmountResult.Invalid("Số tiền phải lớn hơn 0")
        else -> AmountResult.Valid(value * factor)
    }
}

const val MAX_AMOUNT = 1_000_000_000_000L
// endregion

// region platform
/** Phần "cần nền tảng" được khai báo bằng interface; mỗi nền tảng tự cài đặt. */
interface PlatformInfo {
    val name: String
}

fun greeting(platform: PlatformInfo): String = "Logic chung đang chạy trên ${platform.name}"
// endregion
