package com.example.myapplication.course.p2.cafe

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

// region viewmodel
@HiltViewModel
class CafeViewModel @Inject constructor(
    private val repository: OrderRepository,
    @PoliteStyle greeter: Greeter,
    @Lesson0207Clock clock: Clock,
) : ViewModel() {

    val greeting: String = greeter.greet(LocalTime.now(clock).hour)
    val orders: StateFlow<List<CoffeeOrder>> = repository.orders

    fun order(drink: String) = repository.add(drink)
}
// endregion
