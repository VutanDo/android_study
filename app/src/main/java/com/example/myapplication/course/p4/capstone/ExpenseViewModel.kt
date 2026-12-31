package com.example.myapplication.course.p4.capstone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val total: Long = 0,
    val categories: List<Pair<String, Long>> = emptyList(),
    val pendingCount: Int = 0,
    val online: Boolean = false,
    val message: String? = null,
)

private fun seedExpenses() = listOf(
    Expense("seed-1", "Cà phê sữa", 35_000, "Ăn uống", updatedAt = 4, syncState = SyncState.SYNCED),
    Expense("seed-2", "Vé xe buýt tháng", 200_000, "Đi lại", updatedAt = 3, syncState = SyncState.SYNCED),
    Expense("seed-3", "Cơm trưa", 45_000, "Ăn uống", updatedAt = 2),
    Expense("seed-4", "Tiền điện", 420_000, "Nhà cửa", updatedAt = 1),
)

/** Khung để ghép UI: server giả chạy trong RAM, có công tắc mạng. */
class ExpenseViewModel : ViewModel() {
    private val online = MutableStateFlow(false)
    private val message = MutableStateFlow<String?>(null)

    private val repository = InMemoryExpenseRepository(
        api = ExpenseApi { changes ->
            delay(500)
            if (!online.value) throw IOException("offline")
            changes
        },
        seed = seedExpenses(),
    )

    // region ui-state
    val uiState: StateFlow<ExpenseUiState> =
        combine(repository.expenses, online, message) { list, isOnline, text ->
            ExpenseUiState(
                expenses = list,
                total = list.sumOf { it.amount },
                categories = totalsByCategory(list),
                pendingCount = list.count { it.syncState == SyncState.PENDING },
                online = isOnline,
                message = text,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpenseUiState())
    // endregion

    fun setOnline(value: Boolean) {
        online.value = value
        message.value = null
    }

    fun addSample() {
        viewModelScope.launch {
            repository.save(
                Expense(
                    id = UUID.randomUUID().toString(),
                    title = "Trà đá",
                    amount = 5_000,
                    category = "Ăn uống",
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id, System.currentTimeMillis()) }
    }

    fun sync() {
        viewModelScope.launch {
            message.value = "Đang đồng bộ…"
            message.value = if (repository.sync()) "Đã đồng bộ xong" else "Không có mạng, sẽ thử lại sau"
        }
    }
}
