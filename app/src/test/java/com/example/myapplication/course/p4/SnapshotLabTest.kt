package com.example.myapplication.course.p4

import com.example.myapplication.course.p4.compose.SumPolicy
import com.example.myapplication.course.p4.compose.conflictExperiment
import com.example.myapplication.course.p4.compose.isolationExperiment
import com.example.myapplication.course.p4.compose.observerExperiment
import com.example.myapplication.course.p4.compose.plainIncrements
import com.example.myapplication.course.p4.compose.timeTravelExperiment
import com.example.myapplication.course.p4.compose.lockedIncrements
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SnapshotLabTest {
    private fun show(title: String, lines: List<String>): List<String> {
        println("--- $title")
        lines.forEach(::println)
        return lines
    }

    @Test fun `cach ly cho den khi apply`() = assertEquals(
        listOf("trong snapshot: Bình", "bên ngoài, chưa apply: An", "bên ngoài, đã apply: Bình"),
        show("isolation", isolationExperiment()),
    )

    @Test fun `anh chup giu gia tri cu`() = assertEquals(
        listOf("giá trị hiện tại: 2", "trong ảnh chụp: 1"),
        show("timeTravel", timeTravelExperiment()),
    )

    @Test fun `xung dot thi apply thu hai that bai`() = assertEquals(
        listOf("apply #1: Success", "apply #2: Failure", "giá trị cuối: 11"),
        show("conflict", conflictExperiment()),
    )

    @Test fun `merge policy gop hai thay doi`() = assertEquals(
        listOf("apply #1: Success", "apply #2: Success", "giá trị cuối: 16"),
        show("merge", conflictExperiment(SumPolicy)),
    )

    @Test fun `cung ghi mot gia tri thi khong bi coi la xung dot`() = assertEquals(
        listOf("apply #1: Success", "apply #2: Success", "giá trị cuối: 11"),
        show("same value", conflictExperiment(secondAdds = 1)),
    )

    @Test fun observers() {
        val log = show("observers", observerExperiment())
        assertTrue(log.indexOf("gọi apply()") < log.indexOf("apply observer: total đã đổi"))
    }

    @Test fun `co khoa thi khong mat lan tang nao`() {
        val plain = plainIncrements()
        val safe = lockedIncrements()
        println("--- threads\nghi thẳng: $plain\ncó khóa: $safe")
        assertEquals(4_000, safe)
        assertTrue(plain <= 4_000)
    }
}
