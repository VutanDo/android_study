package com.example.myapplication.course.p3

import android.os.Trace
import androidx.compose.runtime.AbstractApplier
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Composition
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.example.myapplication.course.p3.performance.DongCham
import com.example.myapplication.course.p3.performance.DongNhanh
import com.example.myapplication.course.p3.performance.chenDau
import com.example.myapplication.course.p3.performance.sanPhamMau
import com.example.myapplication.course.p3.performance.taoDongCham
import com.example.myapplication.course.p3.performance.taoDongNhanh
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.After
import org.junit.Before
import org.junit.Test

/** Compose runtime không cần giao diện: đủ để đếm composable nào bị chạy lại. */
@OptIn(ExperimentalCoroutinesApi::class)
class Lesson0307Test {

    private class KhongNut : AbstractApplier<Unit>(Unit) {
        override fun insertTopDown(index: Int, instance: Unit) = Unit
        override fun insertBottomUp(index: Int, instance: Unit) = Unit
        override fun remove(index: Int, count: Int) = Unit
        override fun move(from: Int, to: Int, count: Int) = Unit
        override fun onClear() = Unit
    }

    // Compose runtime bản Android gọi Trace; trên JVM phải giả lập.
    @Before
    fun gia() {
        mockkStatic(Trace::class)
        every { Trace.beginSection(any()) } just Runs
        every { Trace.endSection() } just Runs
    }

    @After
    fun boGia() = unmockkStatic(Trace::class)

    /** Dựng [noiDung], rồi đổi state của cha [soLanDoi] lần. */
    private fun chay(soLanDoi: Int, noiDung: @Composable (tick: Int) -> Unit) = runTest {
        var tick by mutableIntStateOf(0)
        var soLanCha = 0
        val dongHo = BroadcastFrameClock()
        val recomposer = Recomposer(coroutineContext + dongHo)
        val job = launch(dongHo) { recomposer.runRecomposeAndApplyChanges() }
        val composition = Composition(KhongNut(), recomposer)
        composition.setContent {
            SideEffect { soLanCha++ }
            noiDung(tick)
        }
        repeat(soLanDoi) { khung(dongHo) { tick++ } }
        assertEquals("cha phải chạy lại", soLanDoi + 1, soLanCha)
        composition.dispose()
        recomposer.cancel()
        job.cancel()
    }

    private fun TestScope.khung(dongHo: BroadcastFrameClock, thayDoi: () -> Unit) {
        advanceUntilIdle()
        thayDoi()
        Snapshot.sendApplyNotifications()
        advanceUntilIdle()
        dongHo.sendFrame(0L)
        advanceUntilIdle()
    }

    private var soLanCon = 0
    private var thayGi: Any? = null

    // Con phải DÙNG tham số: compiler không so sánh tham số không được đọc tới.
    @Composable
    private fun ConCham(dong: DongCham) {
        thayGi = dong.ten
        SideEffect { soLanCon++ }
    }

    @Composable
    private fun ConNhanh(dong: DongNhanh) {
        thayGi = dong.ten
        SideEffect { soLanCon++ }
    }

    @Composable
    private fun ConLambda(onClick: () -> Unit) {
        thayGi = onClick
        SideEffect { soLanCon++ }
    }

    // region claims
    @Test
    fun `tham so unstable tao moi moi lan thi con chay lai`() {
        chay(soLanDoi = 3) { tick ->
            check(tick >= 0) // cha đọc state
            ConCham(taoDongCham(sanPhamMau.take(1)).first())
        }
        assertEquals(4, soLanCon)
    }

    @Test
    fun `tham so Immutable bang nhau theo equals thi con duoc bo qua`() {
        chay(soLanDoi = 3) { tick ->
            check(tick >= 0)
            ConNhanh(taoDongNhanh(sanPhamMau.take(1)).first())
        }
        assertEquals(1, soLanCon)
    }

    @Test
    fun `strong skipping tu remember lambda`() {
        val sp = sanPhamMau.first()
        chay(soLanDoi = 3) { tick ->
            check(tick >= 0)
            ConLambda(onClick = { println(sp.ten) })
        }
        assertEquals(1, soLanCon)
    }
    // endregion

    @Test
    fun `dong moi bang nhau nhung khong cung mot object`() {
        val a = taoDongCham(sanPhamMau)
        val b = taoDongCham(sanPhamMau)
        assertEquals(a, b)
        assertNotSame(a.first(), b.first())
    }

    @Test
    fun `chen dau tao list moi voi id khong trung`() {
        val moi = chenDau(chenDau(sanPhamMau))
        assertEquals(30, sanPhamMau.size)
        assertEquals(32, moi.map { it.id }.distinct().size)
    }
}
