package com.example.myapplication.course.p2.cafe

import java.time.Clock

// region container
/**
 * DI thủ công: một chỗ duy nhất biết cách lắp ráp các object.
 * [clock] là tham số để test có thể đưa đồng hồ đứng yên vào.
 */
class ManualCafeContainer(private val clock: Clock = Clock.systemDefaultZone()) {

    // by lazy: tạo khi cần lần đầu, sau đó dùng lại -> cả app chung một repository.
    val orderRepository: OrderRepository by lazy { InMemoryOrderRepository(clock) }

    // Hàm: mỗi lần gọi trả về một object mới.
    fun cafeViewModel() = CafeViewModel(orderRepository, PoliteGreeter(), clock)
}
// endregion
