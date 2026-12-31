package com.example.myapplication.course.p1

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.course.Demo

// region snippet
/** Một đoạn code mẫu: [code] để hiển thị, [run] chạy đúng đoạn đó và trả về kết quả. */
internal data class Snippet(val title: String, val code: String, val run: () -> String)

/** Màn hình dùng chung cho bài 0101 và 0102: mỗi snippet là một thẻ gồm code và output. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SnippetScreen(title: String, snippets: List<Snippet>) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(snippets) { snippet -> SnippetCard(snippet) }
        }
    }
}
// endregion

@Composable
private fun SnippetCard(snippet: Snippet) {
    // remember: chỉ chạy snippet một lần, không chạy lại mỗi lần vẽ lại màn hình
    val output = remember(snippet) { snippet.run() }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(snippet.title, style = MaterialTheme.typography.titleMedium)
            Text(
                snippet.code,
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                softWrap = false,
            )
            HorizontalDivider()
            Text(
                output,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

// ---------- 1. Biến, kiểu, string template ----------

private val variableSnippets = listOf(
    Snippet(
        title = "val và var",
        code = $$"""
// region name
val name = "Lan"     // không gán lại được
var age = 20         // gán lại được
age = age + 1
"$name, $age tuổi"
// endregion
""".trim(),
    ) {
        val name = "Lan"
        var age = 20
        age = age + 1
        "$name, $age tuổi"
    },
    Snippet(
        title = "Kiểu dữ liệu và suy luận kiểu",
        code = $$"""
// region count
val count = 10            // Int
val price = 9.5           // Double
val big = 3_000_000_000   // Long
val ok: Boolean = true
"${count * price} | ${7 / 2} | ${7 / 2.0}"
// endregion
""".trim(),
    ) {
        val count = 10
        val price = 9.5
        val big = 3_000_000_000
        val ok: Boolean = true
        "${count * price} | ${7 / 2} | ${7 / 2.0}"
    },
    Snippet(
        title = "String template",
        code = $$"""
val item = "Cà phê"
val qty = 3
"$qty ly $item = ${qty * 25_000}đ"
""".trim(),
    ) {
        val item = "Cà phê"
        val qty = 3
        "$qty ly $item = ${qty * 25_000}đ"
    },
)

// ---------- 2. Null-safety ----------

private fun lengthOrNull(name: String?): Int? = name?.length

private fun lengthOrZero(name: String?): Int = name?.length ?: 0

private fun greet(name: String?): String {
    // let chỉ chạy khi name khác null
    return name?.let { "Chào $it!" } ?: "Chào bạn lạ!"
}

private val nullSnippets = listOf(
    Snippet(
        title = "?. gọi an toàn",
        code = $$"""
fun lengthOrNull(name: String?): Int? =
    name?.length

"${lengthOrNull("Kotlin")} | ${lengthOrNull(null)}"
""".trim(),
    ) { "${lengthOrNull("Kotlin")} | ${lengthOrNull(null)}" },
    Snippet(
        title = "?: giá trị dự phòng (Elvis)",
        code = $$"""
fun lengthOrZero(name: String?): Int =
    name?.length ?: 0

"${lengthOrZero("Kotlin")} | ${lengthOrZero(null)}"
""".trim(),
    ) { "${lengthOrZero("Kotlin")} | ${lengthOrZero(null)}" },
    Snippet(
        title = "?.let { } chỉ chạy khi khác null",
        code = $$"""
// region greet
fun greet(name: String?): String {
    return name?.let { "Chào $it!" }
        ?: "Chào bạn lạ!"
}
greet("Minh") + "\n" + greet(null)
// endregion
""".trim(),
    ) { greet("Minh") + "\n" + greet(null) },
    Snippet(
        title = "!! — ép khác null (nguy hiểm)",
        code = $$"""
// region input
val input: String? = null
try {
    input!!.length.toString()
} catch (e: NullPointerException) {
    "Crash: NullPointerException"
}
// endregion
""".trim(),
    ) {
        val input: String? = listOf<String?>(null).first()
        try {
            input!!.length.toString()
        } catch (e: NullPointerException) {
            "Crash: NullPointerException"
        }
    },
)

// ---------- 3. if / when / vòng lặp ----------

private fun rank(score: Int): String = when {
    score >= 8 -> "Giỏi"
    score >= 6.5 -> "Khá"
    score >= 5 -> "Trung bình"
    else -> "Yếu"
}

private fun dayName(day: Int): String = when (day) {
    1 -> "Chủ nhật"
    2, 3, 4, 5, 6 -> "Ngày đi làm"
    7 -> "Thứ bảy"
    else -> "Không hợp lệ"
}

private val flowSnippets = listOf(
    Snippet(
        title = "if là biểu thức (có giá trị)",
        code = $$"""
// region a
val a = 7
val b = 12
val max = if (a > b) a else b
"max = $max"
// endregion
""".trim(),
    ) {
        val a = 7
        val b = 12
        val max = if (a > b) a else b
        "max = $max"
    },
    Snippet(
        title = "when thay cho switch",
        code = $$"""
// region rank
fun rank(score: Int): String = when {
    score >= 8 -> "Giỏi"
    score >= 6.5 -> "Khá"
    score >= 5 -> "Trung bình"
    else -> "Yếu"
}

fun dayName(day: Int): String = when (day) {
    1 -> "Chủ nhật"
    2, 3, 4, 5, 6 -> "Ngày đi làm"
    7 -> "Thứ bảy"
    else -> "Không hợp lệ"
}
"${rank(9)}, ${rank(5)} | ${dayName(3)}"
// endregion
""".trim(),
    ) { "${rank(9)}, ${rank(5)} | ${dayName(3)}" },
    Snippet(
        title = "Vòng lặp và range",
        code = $$"""
// region sum
var sum = 0
for (i in 1..5) sum += i        // 1,2,3,4,5
val a = (0 until 4).toList()    // bỏ số 4
val b = (10 downTo 0 step 5).toList()
"sum=$sum\n$a\n$b"
// endregion
""".trim(),
    ) {
        var sum = 0
        for (i in 1..5) sum += i
        val a = (0 until 4).toList()
        val b = (10 downTo 0 step 5).toList()
        "sum=$sum\n$a\n$b"
    },
)

// ---------- 4. Hàm, class, data class, object, enum, sealed ----------

private fun coffee(size: String = "M", sugar: Boolean = true): String =
    "Cà phê size $size, đường: $sugar"

private class Counter(val label: String) {
    var value = 0
        private set // bên ngoài chỉ được đọc

    fun increase() {
        value++
    }
}

private data class Student(val name: String, val score: Int)

private data class Cart(val items: MutableList<String>)

private object IdGenerator {
    private var last = 0
    fun next(): Int = ++last
}

private enum class Level(val label: String) {
    BASIC("Cơ bản"),
    ADVANCED("Nâng cao"),
}

private sealed interface LoadState {
    data object Loading : LoadState
    data class Success(val items: List<String>) : LoadState
    data class Failure(val message: String) : LoadState
}

// Không cần else: compiler biết đủ 3 trường hợp
private fun render(state: LoadState): String = when (state) {
    LoadState.Loading -> "Đang tải..."
    is LoadState.Success -> "Có ${state.items.size} mục"
    is LoadState.Failure -> "Lỗi: ${state.message}"
}

private val classSnippets = listOf(
    Snippet(
        title = "Tham số mặc định và named argument",
        code = $$"""
// region coffee
fun coffee(size: String = "M",
           sugar: Boolean = true): String =
    "Cà phê size $size, đường: $sugar"

coffee() + "\n" + coffee(sugar = false)
// endregion
""".trim(),
    ) { coffee() + "\n" + coffee(sugar = false) },
    Snippet(
        title = "class",
        code = $$"""
// region counter
class Counter(val label: String) {
    var value = 0
        private set
    fun increase() { value++ }
}
val c = Counter("Lượt xem")
c.increase()
c.increase()
"${c.label}: ${c.value}"
// endregion
""".trim(),
    ) {
        val c = Counter("Lượt xem")
        c.increase()
        c.increase()
        "${c.label}: ${c.value}"
    },
    Snippet(
        title = "data class",
        code = $$"""
// region student
data class Student(val name: String,
                   val score: Int)

val s1 = Student("An", 7)
val s2 = s1.copy(score = 9)
"$s2\n${s1 == Student("An", 7)}"
// endregion
""".trim(),
    ) {
        val s1 = Student("An", 7)
        val s2 = s1.copy(score = 9)
        "$s2\n${s1 == Student("An", 7)}"
    },
    Snippet(
        title = "object (singleton) và enum",
        code = $$"""
// region id-generator
object IdGenerator {
    private var last = 0
    fun next(): Int = ++last
}
enum class Level(val label: String) {
    BASIC("Cơ bản"), ADVANCED("Nâng cao")
}
val first = IdGenerator.next()
val second = IdGenerator.next()
"${second - first} | ${Level.BASIC.label}"
// endregion
""".trim(),
    ) {
        val first = IdGenerator.next()
        val second = IdGenerator.next()
        "${second - first} | ${Level.BASIC.label}"
    },
    Snippet(
        title = "sealed interface + when",
        code = $$"""
// region load-state
sealed interface LoadState {
    data object Loading : LoadState
    data class Success(val items: List<String>)
        : LoadState
    data class Failure(val message: String)
        : LoadState
}
fun render(state: LoadState): String =
    when (state) {
        LoadState.Loading -> "Đang tải..."
        is LoadState.Success ->
            "Có ${state.items.size} mục"
        is LoadState.Failure ->
            "Lỗi: ${state.message}"
    }
listOf(
    LoadState.Loading,
    LoadState.Success(listOf("a", "b")),
    LoadState.Failure("mất mạng"),
).joinToString("\n") { render(it) }
// endregion
""".trim(),
    ) {
        listOf(
            LoadState.Loading,
            LoadState.Success(listOf("a", "b")),
            LoadState.Failure("mất mạng"),
        ).joinToString("\n") { render(it) }
    },
    Snippet(
        title = "data class: copy chỉ sao chép nông",
        code = $$"""
// region shallow
data class Cart(val items: MutableList<String>)

val first = Cart(mutableListOf("Cà phê"))
val second = first.copy()   // chung một list!
second.items.add("Trà")
"${first.items}\n${first.items === second.items}"
// endregion
""".trim(),
    ) {
        val first = Cart(mutableListOf("Cà phê"))
        val second = first.copy()
        second.items.add("Trà")
        "${first.items}\n${first.items === second.items}"
    },
)

// ---------- 5. Smart cast, safe cast, enum ----------

private fun describe(value: Any?): String = when (value) {
    null -> "không có gì"
    is String -> "chuỗi dài ${value.length}"   // value tự thành String
    is Int -> "số, gấp đôi là ${value * 2}"    // value tự thành Int
    else -> "kiểu khác"
}

private class Account(var nickname: String?)

private fun nicknameLength(account: Account): Int {
    val nickname = account.nickname ?: return 0 // chốt giá trị vào val cục bộ
    return nickname.length
}

private enum class Light { RED, YELLOW, GREEN }

private fun action(light: Light): String = when (light) {
    Light.RED -> "Dừng"
    Light.YELLOW -> "Chậm lại"
    Light.GREEN -> "Đi"
}

private val smartCastSnippets = listOf(
    Snippet(
        title = "is + smart cast",
        code = $$"""
// region describe
fun describe(value: Any?): String = when (value) {
    null -> "không có gì"
    is String -> "chuỗi dài ${value.length}"
    is Int -> "số, gấp đôi là ${value * 2}"
    else -> "kiểu khác"
}

listOf("Kotlin", 21, 3.5, null)
    .joinToString("\n") { describe(it) }
// endregion
""".trim(),
    ) { listOf("Kotlin", 21, 3.5, null).joinToString("\n") { describe(it) } },
    Snippet(
        title = "as? ép kiểu an toàn",
        code = $$"""
// region safe-cast
val data: Any = "42"
val number = data as? Int        // null, không văng
val text = data as? String
"$number | ${text?.toIntOrNull()}"
// endregion
""".trim(),
    ) {
        val data: Any = listOf<Any>("42").first()
        val number = data as? Int
        val text = data as? String
        "$number | ${text?.toIntOrNull()}"
    },
    Snippet(
        title = "var của object: chốt vào val",
        code = $$"""
// region nickname
class Account(var nickname: String?)

fun nicknameLength(account: Account): Int {
    val nickname = account.nickname ?: return 0
    return nickname.length
}
"${nicknameLength(Account("Bo"))} | ${nicknameLength(Account(null))}"
// endregion
""".trim(),
    ) { "${nicknameLength(Account("Bo"))} | ${nicknameLength(Account(null))}" },
    Snippet(
        title = "enum + when đầy đủ",
        code = $$"""
// region light
enum class Light { RED, YELLOW, GREEN }

fun action(light: Light): String = when (light) {
    Light.RED -> "Dừng"
    Light.YELLOW -> "Chậm lại"
    Light.GREEN -> "Đi"
}

Light.entries.joinToString { "${it.name}=${action(it)}" }
// endregion
""".trim(),
    ) { Light.entries.joinToString { "${it.name}=${action(it)}" } },
)

// region lesson0101-demos
val lesson0101Demos: List<Demo> = listOf(
    Demo("0101-bien-kieu", "1.1 · Biến, kiểu, string template") {
        SnippetScreen("Biến & kiểu", variableSnippets)
    },
    Demo("0101-null-safety", "1.1 · Null-safety") {
        SnippetScreen("Null-safety", nullSnippets)
    },
    Demo("0101-if-when-loops", "1.1 · if, when, vòng lặp") {
        SnippetScreen("if · when · for", flowSnippets)
    },
    Demo("0101-class-sealed", "1.1 · Hàm, class, sealed") {
        SnippetScreen("Hàm & class", classSnippets)
    },
    Demo("0101-smart-cast", "1.1 · Smart cast, as?, enum") {
        SnippetScreen("Smart cast", smartCastSnippets)
    },
)
// endregion
