package com.example.myapplication.course.p4.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

// region models
data class StableUser(val name: String, val age: Int) // toàn val kiểu ổn định -> stable
data class MutableUser(var name: String)              // có var -> unstable
data class Cart(val items: List<String>)              // compiler chưa biết chắc: báo cáo ghi "runtime"

/** Cách một dòng được hiển thị; test thay bằng hàm ghi vào Map. */
typealias Report = @Composable (label: String, runs: Int, shown: String) -> Unit
// endregion

// region scene
/** Đếm số lần thân hàm gọi nó thực sự chạy. Chỉ để quan sát, đừng làm vậy trong app. */
@Composable
private fun runCount(): Int {
    val box = remember { IntArray(1) }
    return ++box[0]
}

@Composable
private fun IntRow(value: Int, report: Report) = report("A · Int không đổi", runCount(), "$value")

@Composable
private fun StableRow(user: StableUser, report: Report) =
    report("B · data class val, object mới", runCount(), user.name)

@Composable
private fun UnstableRow(user: MutableUser, report: Report) =
    report("C · data class var, object mới", runCount(), user.name)

@Composable
private fun ListRow(items: List<String>, report: Report) =
    report("D · List, object mới", runCount(), items.joinToString())

@Composable
private fun CartRow(cart: Cart, report: Report) =
    report("E · class chứa List, object mới", runCount(), cart.items.joinToString())

@Composable
private fun MutatedRow(user: MutableUser, report: Report) =
    report("F · sửa var trên cùng object", runCount(), user.name)

/** Mỗi lần [tick] đổi, hàm này chạy lại và gọi sáu hàm con với dữ liệu "trông như cũ". */
@Composable
fun RestartScene(tick: Int, shared: MutableUser, report: Report) {
    report("Cha", runCount(), "tick=$tick")
    IntRow(7, report)
    StableRow(StableUser("An", age = 20 + tick / 1000), report)
    UnstableRow(MutableUser("An"), report)
    ListRow("x,y".split(","), report)           // split: mỗi lần một List mới
    CartRow(Cart("x,y".split(",")), report)
    MutatedRow(shared, report)
}
// endregion
