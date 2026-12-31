package com.example.myapplication.course.p3

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.Snapshot
import com.example.myapplication.course.p3.effects.BrokenQuery
import com.example.myapplication.course.p3.effects.GoodQuery
import com.example.myapplication.course.p3.effects.PriceTicker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Kiểm chứng những khẳng định của bài 3.2 về thứ tự và số lần chạy của effect. */
@OptIn(ExperimentalCoroutinesApi::class)
class SideEffectRulesTest {

    // region key-test
    @Test
    fun `LaunchedEffect chi chay lai khi key doi`() = runTest {
        val log = mutableListOf<String>()
        var userId by mutableIntStateOf(1)
        var redraws by mutableIntStateOf(0)
        val ui = TestComposition(this)

        ui.setContent {
            redraws.toString() // đọc state để composable bị vẽ lại khi redraws đổi
            val id = userId
            LaunchedEffect(id) {
                log += "bắt đầu $id"
                try {
                    awaitCancellation()
                } finally {
                    log += "hủy $id"
                }
            }
        }
        redraws++
        ui.settle() // vẽ lại, key không đổi
        userId = 2
        ui.settle()
        ui.dispose() // rời composition

        assertEquals(listOf("bắt đầu 1", "hủy 1", "bắt đầu 2", "hủy 2"), log)
    }
    // endregion

    @Test
    fun `key khong co equals thi effect chay lai moi lan ve`() = runTest {
        var redraws by mutableIntStateOf(0)
        var broken = 0
        var good = 0
        val ui = TestComposition(this)

        ui.setContent {
            redraws.toString()
            LaunchedEffect(BrokenQuery(1)) { broken++ }
            LaunchedEffect(GoodQuery(1)) { good++ }
        }
        repeat(3) {
            redraws++
            ui.settle()
        }
        ui.dispose()

        assertEquals(4, broken)
        assertEquals(1, good)
    }

    // region stale-test
    @Test
    fun `gia tri bi giu cu va rememberUpdatedState`() = runTest {
        var message by mutableStateOf("sáng")
        val results = mutableListOf<String>()
        val ui = TestComposition(this)

        ui.setContent {
            val snapshot: String = message // giá trị thường, giống một tham số của composable
            val latest by rememberUpdatedState(snapshot)
            LaunchedEffect(Unit) {
                delay(2_000)
                results += "cũ=$snapshot"
                results += "mới=$latest"
            }
        }
        ui.advance(1_000)
        message = "tối"
        ui.settle()
        ui.advance(1_000)
        ui.advance(1)
        ui.dispose()

        assertEquals(listOf("cũ=sáng", "mới=tối"), results)
    }
    // endregion

    // region dispose-test
    @Test
    fun `DisposableEffect go cai cu truoc khi gan cai moi`() = runTest {
        val log = mutableListOf<String>()
        var room by mutableStateOf("A")
        val ui = TestComposition(this)

        ui.setContent {
            val current = room
            DisposableEffect(current) {
                log += "vào $current"
                onDispose { log += "rời $current" }
            }
        }
        room = "B"
        ui.settle()
        ui.dispose()

        assertEquals(listOf("vào A", "rời A", "vào B", "rời B"), log)
    }
    // endregion

    // region order-test
    @Test
    fun `SideEffect chay sau moi lan compose, truoc LaunchedEffect`() = runTest {
        val log = mutableListOf<String>()
        var redraws by mutableIntStateOf(0)
        val ui = TestComposition(this)

        ui.setContent {
            val n = redraws
            LaunchedEffect(Unit) { log += "launched" }
            SideEffect { log += "side $n" }
            log += "thân hàm $n"
        }
        redraws++
        ui.settle()
        ui.dispose()

        assertEquals(listOf("thân hàm 0", "side 0", "launched", "thân hàm 1", "side 1"), log)
    }
    // endregion

    // region derived-test
    @Test
    fun `derivedStateOf chi ve lai khi ket qua doi`() = runTest {
        var index by mutableIntStateOf(0)
        var directRuns = 0
        var derivedRuns = 0
        val ui = TestComposition(this)

        ui.setContent {
            // mỗi khối là một composable riêng để đếm độc lập
            Probe { index > 0; directRuns++ }
            val show by remember { derivedStateOf { index > 0 } }
            Probe { show.toString(); derivedRuns++ }
        }
        for (i in 1..5) {
            index = i
            ui.settle()
        }
        ui.dispose()

        assertEquals(6, directRuns) // lần đầu + 5 lần index đổi
        assertEquals(2, derivedRuns) // lần đầu + một lần false -> true
    }
    // endregion

    // region snapshotflow-test
    @Test
    fun `snapshotFlow bo qua gia tri bang gia tri truoc`() = runTest {
        var index by mutableIntStateOf(0)
        val seen = mutableListOf<Boolean>()
        val job = launch { snapshotFlow { index > 2 }.toList(seen) }
        runCurrent()

        for (i in 1..5) {
            index = i
            Snapshot.sendApplyNotifications()
            runCurrent()
        }
        job.cancel()

        assertEquals(listOf(false, true), seen)
    }
    // endregion

    @Test
    fun `PriceTicker dem dung so listener`() {
        val ticker = PriceTicker()
        var last = 0
        val listener = PriceTicker.Listener { last = it }

        ticker.addListener(listener)
        ticker.tick()
        assertEquals(101, last)
        ticker.removeListener(listener)
        ticker.tick()

        assertEquals(101, last)
        assertEquals(0, ticker.listenerCount)
    }
}

@androidx.compose.runtime.Composable
private fun Probe(body: () -> Unit) {
    body()
}
