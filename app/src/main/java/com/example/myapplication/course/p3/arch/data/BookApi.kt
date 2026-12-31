package com.example.myapplication.course.p3.arch.data

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

// region dto
/** Đúng hình dạng JSON của server. Server đổi tên trường thì chỉ file này và mapper phải đổi. */
@Serializable
data class BookDto(
    val id: String,
    val title: String,
    val author: String,
    val list_price: Int,
    val discount_percent: Int = 0,
    val rating: Double,
    val stock: Int,
)

interface BookApi {
    @GET("books")
    suspend fun books(): List<BookDto>
}
// endregion

// region api-module
/** Server giả nằm trong OkHttp (như bài 2.9): demo chạy được khi emulator không có mạng. */
class FakeBookServer : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        Thread.sleep(300) // giả độ trễ mạng; interceptor chạy trên thread nền của OkHttp
        return Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(FAKE_BOOKS_JSON.toResponseBody("application/json".toMediaType()))
            .build()
    }
}

private val FAKE_BOOKS_JSON = """
[
  {"id":"b1","title":"Kotlin căn bản","author":"Lan Anh","list_price":120000,"discount_percent":10,"rating":4.5,"stock":12},
  {"id":"b2","title":"Compose thực chiến","author":"Minh Quân","list_price":210000,"discount_percent":70,"rating":4.8,"stock":3},
  {"id":"b3","title":"Kiến trúc Android","author":"Thu Hà","list_price":185000,"rating":4.2,"stock":7},
  {"id":"b4","title":"Java hoài niệm","author":"Văn Bình","list_price":90000,"discount_percent":30,"rating":3.9,"stock":0},
  {"id":"b5","title":"Git không sợ","author":"Đức Huy","list_price":75000,"rating":4.6,"stock":20}
]
"""

/**
 * Cả bài 3.1 chỉ công bố đúng một binding mạng là [BookApi]. OkHttpClient, Retrofit, Json được dựng
 * bên trong hàm, nên không đụng binding của bài khác trong đồ thị Hilt chung.
 */
@Module
@InstallIn(SingletonComponent::class)
object BookApiModule {
    @Provides
    @Singleton
    fun bookApi(): BookApi = Retrofit.Builder()
        .baseUrl("https://books.example.com/")
        .client(OkHttpClient.Builder().addInterceptor(FakeBookServer()).build())
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(BookApi::class.java)
}
// endregion
