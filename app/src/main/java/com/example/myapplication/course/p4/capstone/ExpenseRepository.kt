package com.example.myapplication.course.p4.capstone

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.IOException

// region contract
interface ExpenseRepository {
    /** Nguồn sự thật duy nhất cho giao diện: dữ liệu trên máy. */
    val expenses: Flow<List<Expense>>
    suspend fun save(expense: Expense)
    suspend fun delete(id: String, now: Long)
    suspend fun sync(): Boolean
}

fun interface ExpenseApi {
    /** Gửi các thay đổi, nhận về bản hiện tại của server cho những id đó. Phải idempotent theo id. */
    suspend fun push(changes: List<Expense>): List<Expense>
}
// endregion

// region repository
/** Bản khung giữ dữ liệu trong RAM. Đồ án thật thay StateFlow bằng Room (bài 2.4, 2.10). */
class InMemoryExpenseRepository(
    private val api: ExpenseApi,
    seed: List<Expense> = emptyList(),
) : ExpenseRepository {
    private val rows = MutableStateFlow(seed.associateBy { it.id })

    override val expenses: Flow<List<Expense>> = rows.map { map ->
        map.values.filterNot { it.deleted }.sortedByDescending { it.updatedAt }
    }

    override suspend fun save(expense: Expense) {
        rows.update { it + (expense.id to expense.copy(syncState = SyncState.PENDING)) }
    }

    override suspend fun delete(id: String, now: Long) {
        rows.update { map ->
            val old = map[id] ?: return@update map
            map + (id to old.copy(deleted = true, updatedAt = now, syncState = SyncState.PENDING))
        }
    }

    override suspend fun sync(): Boolean {
        val pending = rows.value.values.filter { it.syncState == SyncState.PENDING }
        if (pending.isEmpty()) return true
        return try {
            val answers = api.push(pending)
            val sentById = pending.associateBy { it.id }
            rows.update { map ->
                answers.fold(map) { acc, remote ->
                    val local = acc[remote.id]
                    // Người dùng sửa tiếp trong lúc đang gửi: bản trên máy đã khác bản đã gửi.
                    val editedMeanwhile = local != sentById[remote.id]
                    if (editedMeanwhile) acc
                    // Server đã trả lời đúng bản ta gửi: lời đáp của server là kết quả cuối.
                    else acc + (remote.id to remote.copy(syncState = SyncState.SYNCED))
                }
            }
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            false // vẫn PENDING, lần sau gửi lại
        }
    }

    /** Thay đổi server chủ động gửi về (kéo dữ liệu). */
    fun applyRemote(remote: List<Expense>) {
        rows.update { map ->
            remote.fold(map) { acc, item -> acc + (item.id to mergeExpense(acc[item.id], item)) }
        }
    }
}
// endregion
