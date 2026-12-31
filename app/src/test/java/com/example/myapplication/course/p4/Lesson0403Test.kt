package com.example.myapplication.course.p4

import androidx.lifecycle.SavedStateHandle
import com.example.myapplication.course.p4.processdeath.DiskCounter
import com.example.myapplication.course.p4.processdeath.RestoreViewModel
import com.example.myapplication.course.p4.processdeath.ScreenOrigin
import com.example.myapplication.course.p4.processdeath.SingletonCounter
import com.example.myapplication.course.p4.processdeath.SurvivorsViewModel
import com.example.myapplication.course.p4.processdeath.screenOrigin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

private class FakeDisk : DiskCounter {
    override val value = MutableStateFlow(0)
    override suspend fun increment() {
        value.value++
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class Lesson0403Test {
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `phan biet mo moi, dung lai va sau process death`() {
        assertEquals(ScreenOrigin.FRESH, screenOrigin(null, 10))
        assertEquals(ScreenOrigin.SAME_PROCESS, screenOrigin(10, 10))
        assertEquals(ScreenOrigin.AFTER_PROCESS_DEATH, screenOrigin(10, 11))
    }

    // region test-death
    @Test
    fun `process moi chi nhan lai nhung gi nam trong handle va tren dia`() {
        val disk = FakeDisk()
        val handle = SavedStateHandle()
        SurvivorsViewModel(handle, SingletonCounter(), disk).incrementAll()

        // Mô phỏng process mới: handle dựng từ dữ liệu đã lưu, mọi object khác tạo lại.
        val restoredHandle = SavedStateHandle(mapOf("count" to handle.get<Int>("count")))
        val restored = SurvivorsViewModel(restoredHandle, SingletonCounter(), disk)

        assertEquals(1, restored.saved.value)
        assertEquals(0, restored.plain.value)
        assertEquals(0, restored.inSingleton.value)
        assertEquals(1, disk.value.value)
    }
    // endregion

    @Test
    fun `khoi phuc id roi dung lai ghi chu`() {
        val vm = RestoreViewModel(SavedStateHandle(mapOf("selectedId" to 2, "draft" to "ok")))
        assertEquals("Họp nhóm", vm.state.value.selected?.title)
        assertEquals("ok", vm.state.value.draft)
    }

    @Test
    fun `id khong con trong nguon du lieu thi selected la null`() {
        val vm = RestoreViewModel(SavedStateHandle(mapOf("selectedId" to 99)))
        assertEquals(null, vm.state.value.selected)
    }

    @Test
    fun `ban nhap bi chan do dai`() {
        val handle = SavedStateHandle()
        RestoreViewModel(handle).onDraftChange("a".repeat(5_000))
        assertEquals(RestoreViewModel.MAX_DRAFT, handle.get<String>("draft")?.length)
    }
}
