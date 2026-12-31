package com.example.myapplication.course.p2.cafe

import java.time.Clock
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Qualifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// region qualifiers
/** Đồng hồ riêng của bài này: java.time.Clock là kiểu chung nên phải có qualifier. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Lesson0207Clock

/** Hai cách chào cùng cài đặt interface Greeter; qualifier nói ta muốn cái nào. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PoliteStyle

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CasualStyle
// endregion

// region repository
data class CoffeeOrder(val id: Int, val drink: String, val time: LocalTime)

/** Phần còn lại của app chỉ biết interface này, không biết dữ liệu nằm ở đâu. */
interface OrderRepository {
    val orders: StateFlow<List<CoffeeOrder>>
    fun add(drink: String)
}

/** @Inject constructor: "muốn tạo class này, gọi constructor này và đưa cho nó một Clock". */
class InMemoryOrderRepository @Inject constructor(
    @Lesson0207Clock private val clock: Clock,
) : OrderRepository {

    private val _orders = MutableStateFlow(
        listOf(
            CoffeeOrder(1, "Cà phê sữa đá", LocalTime.of(8, 15)),
            CoffeeOrder(2, "Bạc xỉu", LocalTime.of(8, 20)),
        ),
    )
    override val orders: StateFlow<List<CoffeeOrder>> = _orders.asStateFlow()

    override fun add(drink: String) {
        val now = LocalTime.now(clock).truncatedTo(ChronoUnit.MINUTES)
        _orders.update { it + CoffeeOrder(id = it.size + 1, drink = drink, time = now) }
    }
}
// endregion

// region greeter
interface Greeter {
    fun greet(hour: Int): String
}

fun partOfDay(hour: Int): String = when (hour) {
    in 5..10 -> "buổi sáng"
    in 11..13 -> "buổi trưa"
    in 14..17 -> "buổi chiều"
    else -> "buổi tối"
}

class PoliteGreeter @Inject constructor() : Greeter {
    override fun greet(hour: Int) = "Chào ${partOfDay(hour)}, quý khách!"
}

class CasualGreeter @Inject constructor() : Greeter {
    override fun greet(hour: Int) = "Ê, ${partOfDay(hour)} vui nha!"
}
// endregion
