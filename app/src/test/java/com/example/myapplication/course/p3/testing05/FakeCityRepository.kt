package com.example.myapplication.course.p3.testing05

import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// region fake
/** Fake: cài đặt thật sự chạy được, gọn hơn bản thật, kèm vài "núm vặn" cho test. */
class FakeCityRepository(
    private val cities: List<City> = sampleCities,
) : CityRepository {
    private val favoriteIds = MutableStateFlow(emptySet<Int>())
    override val favorites: Flow<Set<Int>> = favoriteIds

    var failing = false
    var latencyMillis = 100L
    val searchedQueries = mutableListOf<String>()

    override suspend fun search(query: String): List<City> {
        searchedQueries += query
        delay(latencyMillis) // đồng hồ ảo tua qua, test không phải chờ thật
        if (failing) throw IOException("fake")
        return cities.filter { it.name.contains(query, ignoreCase = true) }
    }

    override suspend fun toggleFavorite(id: Int): Boolean {
        favoriteIds.update { if (id in it) it - id else it + id }
        return id in favoriteIds.value
    }
}
// endregion
