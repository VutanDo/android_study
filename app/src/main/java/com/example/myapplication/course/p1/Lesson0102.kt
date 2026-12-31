package com.example.myapplication.course.p1

import com.example.myapplication.course.Demo

// ---------- 1. Lambda, higher-order function, extension ----------

private fun calculate(a: Int, b: Int, operation: (Int, Int) -> Int): Int =
    operation(a, b)

private fun box(title: String, content: () -> String): String =
    "┌ $title\n│ ${content()}\n└"

private fun String.shout(): String = uppercase() + "!"

private val Int.thousand: Int get() = this * 1_000

private val lambdaSnippets = listOf(
    Snippet(
        title = "Lambda: hàm là một giá trị",
        code = $$"""
val square: (Int) -> Int = { x -> x * x }
val double: (Int) -> Int = { it * 2 }
"${square(5)} | ${double(5)}"
""".trim(),
    ) {
        val square: (Int) -> Int = { x -> x * x }
        val double: (Int) -> Int = { it * 2 }
        "${square(5)} | ${double(5)}"
    },
    Snippet(
        title = "Higher-order function",
        code = $$"""
// region calculate
fun calculate(a: Int, b: Int,
    operation: (Int, Int) -> Int): Int =
    operation(a, b)

val sum = calculate(6, 3) { x, y -> x + y }
val product = calculate(6, 3, Int::times)
"$sum | $product"
// endregion
""".trim(),
    ) {
        val sum = calculate(6, 3) { x, y -> x + y }
        val product = calculate(6, 3, Int::times)
        "$sum | $product"
    },
    Snippet(
        title = "Trailing lambda — giống hệt Compose",
        code = $$"""
// region box
fun box(title: String,
        content: () -> String): String =
    "┌ $title\n│ ${content()}\n└"

box("Thẻ") {
    "Nội dung bên trong"
}
// endregion
""".trim(),
    ) {
        box("Thẻ") {
            "Nội dung bên trong"
        }
    },
    Snippet(
        title = "Extension function / property",
        code = $$"""
fun String.shout(): String = uppercase() + "!"
val Int.thousand: Int get() = this * 1_000

"xin chào".shout() + " " + 25.thousand
""".trim(),
    ) { "xin chào".shout() + " " + 25.thousand },
)

// ---------- 2. Scope functions ----------

private data class Profile(var name: String = "", var city: String = "")

private val scopeSnippets = listOf(
    Snippet(
        title = "let — biến đổi, hay dùng với ?.",
        code = $$"""
val email: String? = "an@mail.com"
email?.let { "Gửi tới $it" } ?: "Chưa có email"
""".trim(),
    ) {
        val email: String? = "an@mail.com"
        email?.let { "Gửi tới $it" } ?: "Chưa có email"
    },
    Snippet(
        title = "apply — cấu hình, trả về chính nó",
        code = $$"""
// region profile
data class Profile(var name: String = "",
                   var city: String = "")

val p = Profile().apply {
    name = "An"
    city = "Huế"
}
p.toString()
// endregion
""".trim(),
    ) {
        val p = Profile().apply {
            name = "An"
            city = "Huế"
        }
        p.toString()
    },
    Snippet(
        title = "also — làm thêm việc phụ",
        code = $$"""
val log = mutableListOf<String>()
val total = (40 + 2).also { log.add("tổng=$it") }
"$total | $log"
""".trim(),
    ) {
        val log = mutableListOf<String>()
        val total = (40 + 2).also { log.add("tổng=$it") }
        "$total | $log"
    },
    Snippet(
        title = "run — tính kết quả từ object",
        code = $$"""
val area = Pair(4, 5).run { first * second }
"Diện tích = $area"
""".trim(),
    ) {
        val area = Pair(4, 5).run { first * second }
        "Diện tích = $area"
    },
    Snippet(
        title = "with — nhiều thao tác trên 1 object",
        code = $$"""
// region snippet
with(StringBuilder()) {
    append("A")
    append("B")
    append("C")
    toString()
}
// endregion
""".trim(),
    ) {
        with(StringBuilder()) {
            append("A")
            append("B")
            append("C")
            toString()
        }
    },
)

// ---------- 3. Collection ----------

private data class Product(val name: String, val category: String, val price: Int)

private val products = listOf(
    Product("Cà phê", "Đồ uống", 25),
    Product("Trà đào", "Đồ uống", 35),
    Product("Bánh mì", "Đồ ăn", 20),
    Product("Phở", "Đồ ăn", 45),
)

private val collectionSnippets = listOf(
    Snippet(
        title = "List, Set, Map",
        code = $$"""
// region list
val list = listOf("a", "b", "a")
val set = setOf("a", "b", "a")
val map = mapOf("An" to 8, "Bình" to 6)
"$list\n$set\n${map["An"]} | ${map["Chi"]}"
// endregion
""".trim(),
    ) {
        val list = listOf("a", "b", "a")
        val set = setOf("a", "b", "a")
        val map = mapOf("An" to 8, "Bình" to 6)
        "$list\n$set\n${map["An"]} | ${map["Chi"]}"
    },
    Snippet(
        title = "Read-only và mutable",
        code = $$"""
// region fixed
val fixed = listOf(1, 2)
val editable = mutableListOf(1, 2)
editable.add(3)
val bigger = fixed + 3   // tạo list MỚI
"$fixed | $editable | $bigger"
// endregion
""".trim(),
    ) {
        val fixed = listOf(1, 2)
        val editable = mutableListOf(1, 2)
        editable.add(3)
        val bigger = fixed + 3
        "$fixed | $editable | $bigger"
    },
    Snippet(
        title = "filter → sortedBy → map",
        code = $$"""
// region snippet-2
// products: Cà phê 25, Trà đào 35 (Đồ uống)
//           Bánh mì 20, Phở 45   (Đồ ăn)
products
    .filter { it.price >= 25 }
    .sortedBy { it.price }
    .map { it.name }
    .toString()
// endregion
""".trim(),
    ) {
        products
            .filter { it.price >= 25 }
            .sortedBy { it.price }
            .map { it.name }
            .toString()
    },
    Snippet(
        title = "groupBy và fold",
        code = $$"""
// region groups
val groups = products.groupBy { it.category }
groups.map { (category, items) ->
    val total = items.fold(0) { acc, p ->
        acc + p.price
    }
    "$category: $total"
}.joinToString("\n")
// endregion
""".trim(),
    ) {
        val groups = products.groupBy { it.category }
        groups.map { (category, items) ->
            val total = items.fold(0) { acc, p ->
                acc + p.price
            }
            "$category: $total"
        }.joinToString("\n")
    },
    Snippet(
        title = "Sequence — xử lý lười (lazy)",
        code = $$"""
// region checked
var checked = 0
val result = (1..1_000_000).asSequence()
    .map { checked++; it * it }
    .filter { it % 2 == 0 }
    .take(3)
    .toList()
"$result, chỉ xử lý $checked phần tử"
// endregion
""".trim(),
    ) {
        var checked = 0
        val result = (1..1_000_000).asSequence()
            .map { checked++; it * it }
            .filter { it % 2 == 0 }
            .take(3)
            .toList()
        "$result, chỉ xử lý $checked phần tử"
    },
)

// ---------- 4. associate, partition, windowed, eager/lazy ----------

private val moreCollectionSnippets = listOf(
    Snippet(
        title = "associateBy / associateWith / associate",
        code = $$"""
// region associate
// products: Cà phê 25, Trà đào 35, Bánh mì 20, Phở 45
val byName = products.associateBy { it.name }
val lengths = listOf("Huế", "Đà Nẵng")
    .associateWith { it.length }
val prices = products.associate { it.name to it.price }
"${byName["Phở"]?.price}\n$lengths\n${prices["Cà phê"]}"
// endregion
""".trim(),
    ) {
        val byName = products.associateBy { it.name }
        val lengths = listOf("Huế", "Đà Nẵng").associateWith { it.length }
        val prices = products.associate { it.name to it.price }
        "${byName["Phở"]?.price}\n$lengths\n${prices["Cà phê"]}"
    },
    Snippet(
        title = "partition: chia làm hai phe",
        code = $$"""
// region partition
val (cheap, pricey) = products.partition { it.price < 30 }
"Rẻ: ${cheap.map { it.name }}\n" +
    "Đắt: ${pricey.map { it.name }}"
// endregion
""".trim(),
    ) {
        val (cheap, pricey) = products.partition { it.price < 30 }
        "Rẻ: ${cheap.map { it.name }}\n" +
            "Đắt: ${pricey.map { it.name }}"
    },
    Snippet(
        title = "chunked và windowed",
        code = $$"""
// region windowed
val temps = listOf(30, 32, 31, 35, 36)
val pages = temps.chunked(2)
val average3 = temps.windowed(3) { it.sum() / 3 }
"$pages\n$average3"
// endregion
""".trim(),
    ) {
        val temps = listOf(30, 32, 31, 35, 36)
        val pages = temps.chunked(2)
        val average3 = temps.windowed(3) { it.sum() / 3 }
        "$pages\n$average3"
    },
    Snippet(
        title = "Thứ tự chạy: List và Sequence",
        code = $$"""
// region trace
fun trace(numbers: Iterable<Int>): String {
    val log = StringBuilder()
    numbers
        .map { log.append("m$it "); it * 10 }
        .first { log.append("f$it "); it >= 20 }
    return log.toString().trim()
}

fun traceLazy(numbers: Sequence<Int>): String {
    val log = StringBuilder()
    numbers
        .map { log.append("m$it "); it * 10 }
        .first { log.append("f$it "); it >= 20 }
    return log.toString().trim()
}

"List: ${trace(listOf(1, 2, 3))}\n" +
    "Seq:  ${traceLazy(sequenceOf(1, 2, 3))}"
// endregion
""".trim(),
    ) {
        "List: ${trace(listOf(1, 2, 3))}\n" +
            "Seq:  ${traceLazy(sequenceOf(1, 2, 3))}"
    },
)

private fun trace(numbers: Iterable<Int>): String {
    val log = StringBuilder()
    numbers
        .map { log.append("m$it "); it * 10 }
        .first { log.append("f$it "); it >= 20 }
    return log.toString().trim()
}

private fun traceLazy(numbers: Sequence<Int>): String {
    val log = StringBuilder()
    numbers
        .map { log.append("m$it "); it * 10 }
        .first { log.append("f$it "); it >= 20 }
    return log.toString().trim()
}

// ---------- 5. inline và return trong lambda ----------

// region find-first-even
private fun firstEven(numbers: List<Int>): String {
    numbers.forEach {
        if (it % 2 == 0) return "Tìm thấy $it" // thoát luôn firstEven
    }
    return "Không có số chẵn"
}

private fun oddOnly(numbers: List<Int>): String {
    val kept = mutableListOf<Int>()
    numbers.forEach {
        if (it % 2 == 0) return@forEach // chỉ bỏ qua phần tử này
        kept.add(it)
    }
    return "Số lẻ: $kept"
}
// endregion

// region inline-timed
private inline fun <T> logged(log: MutableList<String>, block: () -> T): T {
    log.add("bắt đầu")
    val result = block()
    log.add("xong")
    return result
}

private fun logDemo(): String {
    val log = mutableListOf<String>()
    val result = logged(log) { 6 * 7 }
    return "$result, log = $log"
}
// endregion

private val inlineSnippets = listOf(
    Snippet(
        title = "return trong forEach thoát cả hàm",
        code = $$"""
fun firstEven(numbers: List<Int>): String {
    numbers.forEach {
        if (it % 2 == 0) return "Tìm thấy $it"
    }
    return "Không có số chẵn"
}
firstEven(listOf(1, 3, 4, 5, 6))
""".trim(),
    ) { firstEven(listOf(1, 3, 4, 5, 6)) },
    Snippet(
        title = "return@forEach chỉ bỏ qua một phần tử",
        code = $$"""
numbers.forEach {
    if (it % 2 == 0) return@forEach
    kept.add(it)
}
""".trim(),
    ) { oddOnly(listOf(1, 3, 4, 5, 6)) },
    Snippet(
        title = "Hàm inline bọc quanh một khối lệnh",
        code = $$"""
inline fun <T> logged(log: MutableList<String>,
                      block: () -> T): T {
    log.add("bắt đầu")
    val result = block()
    log.add("xong")
    return result
}
val result = logged(log) { 6 * 7 }
""".trim(),
    ) { logDemo() },
)

// region lesson0102-demos
val lesson0102Demos: List<Demo> = listOf(
    Demo("0102-lambda-hof", "1.2 · Lambda & extension") {
        SnippetScreen("Lambda & extension", lambdaSnippets)
    },
    Demo("0102-scope-functions", "1.2 · Scope functions") {
        SnippetScreen("Scope functions", scopeSnippets)
    },
    Demo("0102-collections", "1.2 · Collection") {
        SnippetScreen("Collection", collectionSnippets)
    },
    Demo("0102-collections-more", "1.2 · associate, partition, windowed") {
        SnippetScreen("Collection (2)", moreCollectionSnippets)
    },
    Demo("0102-inline-return", "1.2 · inline và return") {
        SnippetScreen("inline & return", inlineSnippets)
    },
)
// endregion
