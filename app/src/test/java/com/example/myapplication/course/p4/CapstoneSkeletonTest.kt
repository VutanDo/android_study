package com.example.myapplication.course.p4

import com.example.myapplication.course.p4.capstone.Expense
import com.example.myapplication.course.p4.capstone.ExpenseApi
import com.example.myapplication.course.p4.capstone.InMemoryExpenseRepository
import com.example.myapplication.course.p4.capstone.SyncState
import com.example.myapplication.course.p4.capstone.mergeExpense
import com.example.myapplication.course.p4.capstone.totalsByCategory
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class CapstoneSkeletonTest {
    private fun expense(
        id: String = "a",
        amount: Long = 10_000,
        updatedAt: Long = 1,
        state: SyncState = SyncState.PENDING,
        category: String = "Ăn uống",
        deleted: Boolean = false,
    ) = Expense(id, "Khoản $id", amount, category, updatedAt, deleted, state)

    // region merge-test
    @Test
    fun `ban dang cho gui khong bi server cu hon ghi de`() {
        val local = expense(amount = 20_000, updatedAt = 5)
        val remote = expense(amount = 10_000, updatedAt = 3)
        assertEquals(local, mergeExpense(local, remote))
    }

    @Test
    fun `server moi hon thi thang va danh dau SYNCED`() {
        val merged = mergeExpense(expense(updatedAt = 1), expense(amount = 99, updatedAt = 2))
        assertEquals(99L, merged.amount)
        assertEquals(SyncState.SYNCED, merged.syncState)
    }
    // endregion

    @Test
    fun `tong theo danh muc bo qua khoan da xoa`() {
        val totals = totalsByCategory(
            listOf(
                expense("a", 10, category = "A"),
                expense("b", 30, category = "B"),
                expense("c", 500, category = "A", deleted = true),
            ),
        )
        assertEquals(listOf("B" to 30L, "A" to 10L), totals)
    }

    // region repo-test
    @Test
    fun `mat mang thi giu PENDING, co mang lai thi SYNCED`() = runTest {
        var online = false
        val repo = InMemoryExpenseRepository(
            api = ExpenseApi { if (online) it else throw IOException("offline") },
        )
        repo.save(expense())

        assertFalse(repo.sync())
        assertEquals(SyncState.PENDING, repo.expenses.first().single().syncState)

        online = true
        assertTrue(repo.sync())
        assertEquals(SyncState.SYNCED, repo.expenses.first().single().syncState)
    }

    @Test
    fun `sua trong luc dang gui thi ban sua van cho gui`() = runTest {
        val serverAnswer = CompletableDeferred<Unit>()
        val repo = InMemoryExpenseRepository(
            api = ExpenseApi { sent ->
                serverAnswer.await() // giữ request "đang bay"
                sent
            },
        )
        repo.save(expense(amount = 10_000, updatedAt = 1))
        val syncing = async { repo.sync() }
        runCurrent()

        repo.save(expense(amount = 25_000, updatedAt = 2))
        serverAnswer.complete(Unit)
        assertTrue(syncing.await())

        val row = repo.expenses.first().single()
        assertEquals(25_000L, row.amount)
        assertEquals(SyncState.PENDING, row.syncState)
    }
    // endregion
}
