package com.example.myapplication.course.p3

import com.example.myapplication.course.p3.effects.EventsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EventsViewModelTest {
    // region state-test
    @Test
    fun `thong bao trong state con nguyen cho toi khi duoc bao da hien`() {
        val vm = EventsViewModel()
        vm.onSaveWithState()

        // Đọc bao nhiêu lần cũng còn, kể cả sau khi giao diện bị dựng lại
        assertEquals("Đã lưu (state)", vm.uiState.value.userMessage)
        assertEquals("Đã lưu (state)", vm.uiState.value.userMessage)

        vm.onMessageShown()
        assertNull(vm.uiState.value.userMessage)
    }
    // endregion

    // region channel-test
    @Test
    fun `Channel - da lay ra ma giao dien bi huy giua chung thi mat`() = runTest {
        val vm = EventsViewModel()
        val shown = mutableListOf<String>()
        val firstUi = launch {
            vm.events.collect {
                shown += it
                awaitCancellation() // đang hiện banner thì...
            }
        }
        vm.onSaveWithChannel()
        runCurrent()
        firstUi.cancel() // ...giao diện bị hủy (xoay máy)

        val secondUi = withTimeoutOrNull(1_000) { vm.events.first() }

        assertEquals(listOf("Đã lưu (Channel)"), shown)
        assertNull(secondUi) // không còn gì để hiện lại
    }
    // endregion

    @Test
    fun `Channel co dem giu su kien gui khi chua ai nghe`() = runTest {
        val vm = EventsViewModel()
        vm.onSaveWithChannel()

        assertEquals("Đã lưu (Channel)", vm.events.first())
    }
}
