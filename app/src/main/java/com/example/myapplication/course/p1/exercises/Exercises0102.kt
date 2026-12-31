package com.example.myapplication.course.p1.exercises

/** Lời giải bài tập bài 1.2. */

// region email
fun String.isEmailLike(): Boolean {
    val at = indexOf('@')
    return at > 0 && indexOf('.', startIndex = at + 2) in 0 until lastIndex
}
// endregion

// region top-names
data class Item(val name: String, val category: String, val price: Int)

fun topNames(items: List<Item>, count: Int): List<String> =
    items.sortedByDescending { it.price }
        .take(count)
        .map { it.name }
// endregion

// region most-expensive
fun mostExpensiveByCategory(items: List<Item>): Map<String, String> =
    items.groupBy { it.category }
        .mapValues { (_, group) -> group.maxBy { it.price }.name }
// endregion

// region retry
fun <T> retry(times: Int, block: (attempt: Int) -> T): T {
    require(times > 0) { "times phải lớn hơn 0" }
    for (attempt in 1 until times) {
        try {
            return block(attempt)
        } catch (e: Exception) {
            // còn lượt: thử lại
        }
    }
    return block(times) // lượt cuối: lỗi (nếu có) bay thẳng ra ngoài
}
// endregion
