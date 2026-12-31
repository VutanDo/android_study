package com.example.myapplication.course.p4.compose

import androidx.compose.runtime.SnapshotMutationPolicy
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.snapshots.SnapshotApplyResult
import kotlin.concurrent.thread

// region isolation
/** Sửa state bên trong một snapshot: bên ngoài chưa thấy gì cho đến khi apply. */
fun isolationExperiment(): List<String> {
    val log = mutableListOf<String>()
    val name = mutableStateOf("An")

    val snapshot = Snapshot.takeMutableSnapshot()
    try {
        snapshot.enter {
            name.value = "Bình"
            log += "trong snapshot: ${name.value}"
        }
        log += "bên ngoài, chưa apply: ${name.value}"
        snapshot.apply().check() // ném exception nếu xung đột
        log += "bên ngoài, đã apply: ${name.value}"
    } finally {
        snapshot.dispose() // không dispose là giữ lại bản ghi cũ mãi
    }
    return log
}

/** Snapshot chỉ đọc là ảnh chụp tại một thời điểm: ghi sau đó không lọt vào. */
fun timeTravelExperiment(): List<String> {
    val count = mutableIntStateOf(1)
    val photo = Snapshot.takeSnapshot()
    try {
        count.intValue = 2
        val inPhoto = photo.enter { count.intValue }
        return listOf("giá trị hiện tại: ${count.intValue}", "trong ảnh chụp: $inPhoto")
    } finally {
        photo.dispose()
    }
}
// endregion

// region conflict
/** Cộng dồn: hai bên cùng tăng từ [previous] thì cộng cả hai phần tăng. */
object SumPolicy : SnapshotMutationPolicy<Int> {
    override fun equivalent(a: Int, b: Int) = a == b
    override fun merge(previous: Int, current: Int, applied: Int) = current + (applied - previous)
}

private fun SnapshotApplyResult.label() =
    if (this is SnapshotApplyResult.Success) "Success" else "Failure"

/** Hai snapshot cùng xuất phát từ 10, cùng sửa một state, lần lượt apply. */
fun conflictExperiment(
    policy: SnapshotMutationPolicy<Int>? = null,
    firstAdds: Int = 1,
    secondAdds: Int = 5,
): List<String> {
    val stock = if (policy == null) mutableStateOf(10) else mutableStateOf(10, policy)
    val first = Snapshot.takeMutableSnapshot()
    val second = Snapshot.takeMutableSnapshot()
    try {
        first.enter { stock.value += firstAdds }
        second.enter { stock.value += secondAdds }
        val a = first.apply().label()
        val b = second.apply().label()
        return listOf("apply #1: $a", "apply #2: $b", "giá trị cuối: ${stock.value}")
    } finally {
        first.dispose()
        second.dispose()
    }
}
// endregion

// region observers
/** Read observer và write observer: chính là cách Compose biết ai đọc gì. */
fun observerExperiment(): List<String> {
    val log = mutableListOf<String>()
    val price = mutableIntStateOf(100)
    val total = mutableIntStateOf(0)
    val snapshot = Snapshot.takeMutableSnapshot(
        readObserver = { log += "read observer: có state bị đọc" },
        writeObserver = { log += "write observer: có state bị ghi" },
    )
    val registration = Snapshot.registerApplyObserver { changed, _ ->
        if (total in changed) log += "apply observer: total đã đổi"
    }
    try {
        snapshot.enter { total.intValue = price.intValue * 2 }
        log += "gọi apply()"
        snapshot.apply().check()
    } finally {
        registration.dispose()
        snapshot.dispose()
    }
    return log
}
// endregion

// region threads
/**
 * [threads] thread, mỗi thread tăng [times] lần. Ghi thẳng vào global snapshot: không crash,
 * nhưng `++` là đọc rồi ghi, hai thread có thể đè lên nhau.
 */
fun plainIncrements(threads: Int = 4, times: Int = 1_000): Int {
    val counter = mutableIntStateOf(0)
    List(threads) { thread { repeat(times) { counter.intValue++ } } }.forEach { it.join() }
    return counter.intValue
}

/** Snapshot không phải khóa: cần "đọc rồi ghi" nguyên tử thì tự khóa (hoặc dùng StateFlow.update). */
fun lockedIncrements(threads: Int = 4, times: Int = 1_000): Int {
    val counter = mutableIntStateOf(0)
    val lock = Any()
    List(threads) {
        thread { repeat(times) { synchronized(lock) { counter.intValue++ } } }
    }.forEach { it.join() }
    return counter.intValue
}
// endregion
