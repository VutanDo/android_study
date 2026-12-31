package com.example.myapplication.course.p2.viewmodel

import androidx.lifecycle.SavedStateHandle
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class TodoViewModelTest {
    // region setup
    @get:Rule
    val mainRule = MainDispatcherRule()

    private val saver = mockk<TodoSaver>(relaxed = true)

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle()) = TodoViewModel(handle, saver)
    // endregion

    // region add-test
    @Test
    fun `them viec - hien dang luu roi them vao danh sach`() = runTest {
        val vm = viewModel()
        vm.onDraftChange("  Mua sữa  ")

        vm.onAddClick()
        assertTrue(vm.uiState.value.isSaving) // coroutine chưa chạy, cờ đã bật

        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.isSaving)
        assertEquals("Mua sữa", state.items.last().title)
        assertEquals("", vm.draft)
        coVerify(exactly = 1) { saver.save("Mua sữa") }
    }
    // endregion

    // region error-test
    @Test
    fun `luu that bai - giu nguyen draft va bao loi`() = runTest {
        coEvery { saver.save(any()) } throws IOException("hết pin")
        val vm = viewModel()
        vm.onDraftChange("Mua sữa")

        vm.onAddClick()
        advanceUntilIdle()

        assertEquals("Mua sữa", vm.draft)
        assertEquals(3, vm.uiState.value.items.size)
        assertEquals("Không lưu được: hết pin", vm.uiState.value.message)

        vm.onMessageShown()
        assertNull(vm.uiState.value.message)
    }
    // endregion

    @Test
    fun `bam dup chi luu mot lan`() = runTest {
        val vm = viewModel()
        vm.onDraftChange("Mua sữa")

        vm.onAddClick()
        vm.onAddClick()
        runCurrent()

        coVerify(exactly = 1) { saver.save(any()) }
    }

    // region restore-test
    @Test
    fun `khoi phuc draft va bo loc tu SavedStateHandle`() {
        // Đây đúng là thứ hệ thống đưa lại sau process death.
        val handle = SavedStateHandle(mapOf("draft" to "Đang gõ dở", "filter" to TodoFilter.DONE))

        val vm = viewModel(handle)

        assertEquals("Đang gõ dở", vm.draft)
        assertEquals(listOf(1), vm.uiState.value.visibleItems.map { it.id })
    }
    // endregion

    @Test
    fun `doi trang thai mot viec khong sua doi tuong cu`() {
        val vm = viewModel()
        val before = vm.uiState.value

        vm.onToggle(2)

        assertFalse(before.items[1].done)
        assertTrue(vm.uiState.value.items[1].done)
    }
}
