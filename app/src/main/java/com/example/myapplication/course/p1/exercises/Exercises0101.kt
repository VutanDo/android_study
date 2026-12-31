package com.example.myapplication.course.p1.exercises

/** Lời giải bài tập bài 1.1. Hàm thuần Kotlin nên test được ngay trên máy tính. */

// region hello
fun hello(name: String?): String {
    val shown = name?.trim()?.takeIf { it.isNotEmpty() } ?: "khách"
    return "Xin chào, $shown"
}
// endregion

// region parse-age
fun parseAge(input: String?): Int? =
    input?.trim()?.toIntOrNull()?.takeIf { it in 0..150 }
// endregion

// region fizz-buzz
fun fizzBuzz(n: Int): String = when {
    n % 15 == 0 -> "FizzBuzz"
    n % 3 == 0 -> "Fizz"
    n % 5 == 0 -> "Buzz"
    else -> n.toString()
}
// endregion

// region payment
sealed interface Payment {
    data class Paid(val code: String) : Payment
    data class Failed(val reason: String?) : Payment
    data object Pending : Payment
}

fun paymentMessage(payment: Payment): String = when (payment) {
    is Payment.Paid -> "Đã thanh toán: ${payment.code}"
    is Payment.Failed -> "Thất bại: ${payment.reason ?: "không rõ"}"
    Payment.Pending -> "Đang chờ"
}
// endregion
