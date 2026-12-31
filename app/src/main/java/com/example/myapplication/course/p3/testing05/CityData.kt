package com.example.myapplication.course.p3.testing05

import android.util.Log
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// region contracts
data class City(val id: Int, val name: String, val country: String)

/** Ranh giới của màn hình: test thay được mọi thứ nằm sau interface này. */
interface CityRepository {
    /** Id các thành phố đã đánh dấu, phát lại mỗi khi đổi. */
    val favorites: Flow<Set<Int>>

    /** Ném [IOException] khi "mạng" lỗi. */
    suspend fun search(query: String): List<City>

    /** Trả về true nếu sau thao tác thành phố đang được đánh dấu. */
    suspend fun toggleFavorite(id: Int): Boolean
}

/** Gọi đi rồi thôi: không có dữ liệu trả về để kiểm tra, chỉ kiểm tra được là "đã gọi". */
fun interface SearchAnalytics {
    fun favoriteChanged(cityId: Int, favorite: Boolean)
}
// endregion

val sampleCities = listOf(
    City(1, "Hà Nội", "Việt Nam"),
    City(2, "Đà Nẵng", "Việt Nam"),
    City(3, "Hải Phòng", "Việt Nam"),
    City(4, "Huế", "Việt Nam"),
    City(5, "Bangkok", "Thái Lan"),
    City(6, "Tokyo", "Nhật Bản"),
)

/** Bản chạy trong app: dữ liệu cục bộ, chờ 600 ms cho giống mạng. Gõ "loi" hoặc "lỗi" để xem nhánh lỗi. */
@Singleton
class InMemoryCityRepository @Inject constructor() : CityRepository {
    private val favoriteIds = MutableStateFlow(setOf(2))
    override val favorites: Flow<Set<Int>> = favoriteIds

    override suspend fun search(query: String): List<City> {
        delay(600)
        if (listOf("loi", "lỗi").any { query.contains(it, ignoreCase = true) }) throw IOException("Lỗi mạng giả lập")
        return sampleCities.filter { it.name.contains(query.trim(), ignoreCase = true) }
    }

    override suspend fun toggleFavorite(id: Int): Boolean {
        favoriteIds.update { if (id in it) it - id else it + id }
        return id in favoriteIds.value
    }
}

class LogSearchAnalytics @Inject constructor() : SearchAnalytics {
    override fun favoriteChanged(cityId: Int, favorite: Boolean) {
        Log.d("Lesson0305", "favoriteChanged city=$cityId favorite=$favorite")
    }
}

// region hilt-module
@Module
@InstallIn(SingletonComponent::class)
abstract class CityModule {
    @Binds
    abstract fun cityRepository(impl: InMemoryCityRepository): CityRepository

    @Binds
    abstract fun searchAnalytics(impl: LogSearchAnalytics): SearchAnalytics
}
// endregion
