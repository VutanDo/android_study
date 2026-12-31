package com.example.myapplication.course.p2

import com.example.myapplication.course.p2.cafe.CafeViewModel
import com.example.myapplication.course.p2.cafe.CoffeeOrder
import com.example.myapplication.course.p2.cafe.ManualCafeContainer
import com.example.myapplication.course.p2.cafe.OrderRepository
import com.example.myapplication.course.p2.cafe.PoliteGreeter
import java.time.Clock
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Test

// region fake
/** Fake: cài đặt thật sự nhưng đơn giản, ghi lại những gì được gọi. */
private class FakeOrderRepository : OrderRepository {
    val added = mutableListOf<String>()
    override val orders = MutableStateFlow(emptyList<CoffeeOrder>())
    override fun add(drink: String) {
        added += drink
    }
}

/** Đồng hồ đứng yên lúc [hour] giờ UTC: test không phụ thuộc giờ chạy. */
private fun clockAt(hour: Int): Clock =
    Clock.fixed(Instant.parse("2026-01-05T%02d:00:00Z".format(hour)), ZoneOffset.UTC)
// endregion

class CafeViewModelTest {

    // region tests
    @Test
    fun greeting_followsInjectedClock() {
        val morning = CafeViewModel(FakeOrderRepository(), PoliteGreeter(), clockAt(8))
        val evening = CafeViewModel(FakeOrderRepository(), PoliteGreeter(), clockAt(20))

        assertEquals("Chào buổi sáng, quý khách!", morning.greeting)
        assertEquals("Chào buổi tối, quý khách!", evening.greeting)
    }

    @Test
    fun order_isForwardedToRepository() {
        val repository = FakeOrderRepository()
        val viewModel = CafeViewModel(repository, PoliteGreeter(), clockAt(8))

        viewModel.order("Trà đào")

        assertEquals(listOf("Trà đào"), repository.added)
    }
    // endregion

    @Test
    fun container_sharesOneRepositoryBetweenViewModels() {
        val container = ManualCafeContainer(clockAt(9))

        container.cafeViewModel().order("Trà đào")

        val last = container.cafeViewModel().orders.value.last()
        assertEquals("Trà đào", last.drink)
        assertEquals(3, last.id)
        assertEquals(LocalTime.of(9, 0), last.time)
    }
}
