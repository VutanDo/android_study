package com.example.myapplication.course.p4.capstone

// region model
/** Trạng thái đồng bộ của một dòng dữ liệu trên máy này. */
enum class SyncState { PENDING, SYNCED }

data class Expense(
    val id: String, // UUID do client sinh: gửi lại nhiều lần vẫn là cùng một khoản
    val title: String,
    val amount: Long, // tiền lưu bằng số nguyên (đồng), không dùng Float/Double
    val category: String,
    val updatedAt: Long, // mili giây, dùng để phân xử xung đột
    val deleted: Boolean = false, // "bia mộ": xóa cũng là một thay đổi cần đẩy lên
    val syncState: SyncState = SyncState.PENDING,
)
// endregion

// region merge
/** Quyết định giữ bản nào khi server gửi về [remote] còn máy đang có [local]. */
fun mergeExpense(local: Expense?, remote: Expense): Expense {
    val incoming = remote.copy(syncState = SyncState.SYNCED)
    return when {
        local == null -> incoming
        local.syncState == SyncState.SYNCED -> incoming // không có gì chưa gửi: nghe server
        remote.updatedAt > local.updatedAt -> incoming // cả hai cùng sửa: bản mới hơn thắng
        else -> local // giữ bản đang chờ gửi
    }
}
// endregion

// region summary
fun totalsByCategory(expenses: List<Expense>): List<Pair<String, Long>> =
    expenses.filterNot { it.deleted }
        .groupBy { it.category }
        .map { (category, items) -> category to items.sumOf { it.amount } }
        .sortedByDescending { it.second }
// endregion
