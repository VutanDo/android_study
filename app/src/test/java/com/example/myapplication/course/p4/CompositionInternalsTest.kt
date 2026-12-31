package com.example.myapplication.course.p4

import androidx.compose.runtime.Composable
import androidx.compose.runtime.currentComposer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.tooling.CompositionData
import androidx.compose.runtime.tooling.CompositionGroup
import com.example.myapplication.course.p3.TestComposition
import com.example.myapplication.course.p4.compose.MutableUser
import com.example.myapplication.course.p4.compose.RestartScene
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CompositionInternalsTest {
    private fun composition(block: TestScope.(TestComposition) -> Unit) = runTest {
        val composition = TestComposition(this)
        try {
            block(composition)
        } finally {
            composition.dispose()
        }
    }

    // region restart-test
    @Test
    fun `sau ba lan recompose chi mot so ham chay lai`() = composition { composition ->
        var tick by mutableStateOf(0)
        val shared = MutableUser("An")
        val runs = linkedMapOf<String, String>()
        composition.setContent {
            RestartScene(tick, shared) { label, count, shown -> runs[label] = "$count lần, hiện $shown" }
        }
        repeat(3) {
            shared.name = "An ${tick + 1}"
            tick++
            composition.settle()
        }
        runs.forEach { (label, value) -> println("$label -> $value") }
        assertEquals(
            listOf("4", "1", "1", "4", "1", "1", "1"),
            runs.values.map { it.substringBefore(" lần") },
        )
    }

    @Test
    fun `ba lan ghi trong mot frame chi recompose mot lan`() = composition { composition ->
        var count by mutableStateOf(0)
        var runs = 0
        composition.setContent {
            count
            runs++
        }
        count = 1
        count = 2
        count = 3
        composition.settle()
        println("ghi 3 lần, thân hàm chạy $runs lần (lần đầu + 1)")
        assertEquals(2, runs)
    }
    // endregion

    // region position-test
    private class Id(var next: Int = 0)

    @Composable
    private fun NoKey(names: List<String>, ids: Id, out: MutableMap<String, Int>) {
        for (name in names) out[name] = remember { ++ids.next }
    }

    @Composable
    private fun Keyed(names: List<String>, ids: Id, out: MutableMap<String, Int>) {
        for (name in names) key(name) { out[name] = remember { ++ids.next } }
    }

    // key nằm TRONG if: mỗi vòng lặp có thêm một nhóm của if bọc bên ngoài
    @Composable
    private fun KeyInsideIf(names: List<String>, ids: Id, out: MutableMap<String, Int>) {
        for (name in names) {
            if (name.isNotEmpty()) key(name) { out[name] = remember { ++ids.next } }
        }
    }

    private fun removeFirst(
        items: @Composable (List<String>, Id, MutableMap<String, Int>) -> Unit,
    ): Map<String, Int> {
        var result = emptyMap<String, Int>()
        composition { composition ->
            var names by mutableStateOf(listOf("An", "Bình", "Chi"))
            val ids = Id()
            val out = linkedMapOf<String, Int>()
            composition.setContent { items(names, ids, out) }
            names = names.drop(1)
            out.clear()
            composition.settle()
            result = out.toMap()
        }
        return result
    }

    @Test
    fun `du lieu nho di theo vi tri tru khi co key dung cho`() {
        val positional = removeFirst { n, i, o -> NoKey(n, i, o) }
        val keyed = removeFirst { n, i, o -> Keyed(n, i, o) }
        val wrongPlace = removeFirst { n, i, o -> KeyInsideIf(n, i, o) }
        println("ban đầu An=1, Bình=2, Chi=3; xóa An:")
        println("không key:     $positional")
        println("có key:        $keyed")
        println("key trong if:  $wrongPlace")
        assertEquals(mapOf("Bình" to 1, "Chi" to 2), positional)
        assertEquals(mapOf("Bình" to 2, "Chi" to 3), keyed)
        assertEquals(mapOf("Bình" to 4, "Chi" to 5), wrongPlace)
    }
    // endregion

    // region dump-test
    private fun dump(group: CompositionGroup, depth: Int, out: MutableList<String>) {
        val data = group.data.map { it?.javaClass?.simpleName ?: "null" }
        out += "  ".repeat(depth) + "group key=${group.key} data=$data"
        group.compositionGroups.forEach { dump(it, depth + 1, out) }
    }

    @Composable
    private fun Small(show: Boolean) {
        val label = remember { StringBuilder("xin chào") }
        if (show) remember { 42 }
        label.length
    }

    @Test
    fun `in slot table`() = composition { composition ->
        var show by mutableStateOf(true)
        lateinit var data: CompositionData
        composition.setContent {
            data = currentComposer.compositionData
            Small(show)
        }
        fun print(title: String) {
            val out = mutableListOf<String>()
            data.compositionGroups.forEach { dump(it, 0, out) }
            println("--- $title")
            out.forEach(::println)
        }
        print("show = true")
        show = false
        composition.settle()
        print("show = false")
    }
    // endregion
}
