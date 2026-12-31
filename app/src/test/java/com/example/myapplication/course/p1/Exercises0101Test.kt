package com.example.myapplication.course.p1

import com.example.myapplication.course.p1.exercises.Payment
import com.example.myapplication.course.p1.exercises.fizzBuzz
import com.example.myapplication.course.p1.exercises.hello
import com.example.myapplication.course.p1.exercises.parseAge
import com.example.myapplication.course.p1.exercises.paymentMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// region test-0101
class Exercises0101Test {

    @Test
    fun hello_nullOrBlank_greetsGuest() {
        assertEquals("Xin chào, Lan", hello("Lan"))
        assertEquals("Xin chào, khách", hello(null))
        assertEquals("Xin chào, khách", hello("   "))
    }

    @Test
    fun parseAge_rejectsGarbage() {
        assertEquals(20, parseAge(" 20 "))
        assertNull(parseAge("hai mươi"))
        assertNull(parseAge("-1"))
        assertNull(parseAge(null))
    }

    @Test
    fun fizzBuzz_checks15First() {
        assertEquals("FizzBuzz", fizzBuzz(15))
        assertEquals("Fizz", fizzBuzz(9))
        assertEquals("Buzz", fizzBuzz(10))
        assertEquals("7", fizzBuzz(7))
    }

    @Test
    fun paymentMessage_coversEveryCase() {
        assertEquals("Đã thanh toán: A1", paymentMessage(Payment.Paid("A1")))
        assertEquals("Thất bại: không rõ", paymentMessage(Payment.Failed(null)))
        assertEquals("Đang chờ", paymentMessage(Payment.Pending))
    }
}
// endregion
