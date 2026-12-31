package com.example.myapplication.course.p2.network

// region client
import java.time.Duration
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Thêm header chung cho mọi request. */
val clientHeaderInterceptor = Interceptor { chain ->
    val request = chain.request().newBuilder()
        .header("X-Client", "khoa-hoc-android")
        .build()
    chain.proceed(request)
}

fun createHttpClient(
    log: (String) -> Unit,
    last: Interceptor? = null, // chỗ cắm server giả
): OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(Duration.ofSeconds(10))
    .readTimeout(Duration.ofSeconds(10))
    .callTimeout(Duration.ofSeconds(20)) // trần cho toàn bộ một lần gọi
    .addInterceptor(clientHeaderInterceptor)
    .addInterceptor(
        HttpLoggingInterceptor { log(it) }.apply { level = HttpLoggingInterceptor.Level.BASIC },
    )
    .apply { if (last != null) addInterceptor(last) }
    .build()
// endregion

// region retrofit
private val json = Json { ignoreUnknownKeys = true } // server thêm field mới không làm app hỏng

fun createPostsApi(client: OkHttpClient, baseUrl: String): PostsApi = Retrofit.Builder()
    .baseUrl(baseUrl) // phải kết thúc bằng "/"
    .client(client)
    .addConverterFactory(json.asConverterFactory("application/json; charset=utf-8".toMediaType()))
    .build()
    .create(PostsApi::class.java)

const val REAL_BASE_URL = "https://jsonplaceholder.typicode.com/"
// endregion
