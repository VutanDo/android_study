package com.example.myapplication.course.p2.news.data.remote

import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

// region controls
/** "Bảng điều khiển" của server giả. Giao diện và test dùng nó để tạo tình huống lỗi. */
@Singleton
class FakeNewsControls @Inject constructor() {
    /** true: mọi request đều hỏng như khi mất mạng. */
    @Volatile var offline = false

    /** true: bỏ qua server giả, gửi request ra mạng thật. */
    @Volatile var useRealNetwork = false

    /** Độ trễ giả, đủ lâu để mắt nhìn thấy trạng thái đang tải. */
    @Volatile var delayMillis = 700L

    private val failures = AtomicInteger(0)
    private val served = AtomicInteger(0)

    /** Cho [count] request kế tiếp thất bại rồi trở lại bình thường. */
    fun failNextRequests(count: Int) = failures.set(count)

    fun consumeFailure(): Boolean = failures.getAndUpdate { if (it > 0) it - 1 else 0 } > 0

    /** Số lần đã trả dữ liệu trước lần này: 0, 1, 2… */
    fun nextRevision(): Int = served.getAndIncrement()
}
// endregion

// region interceptor
/** Chặn request trước khi nó rời máy và tự trả lời bằng JSON có sẵn. */
class FakeNewsInterceptor @Inject constructor(
    private val controls: FakeNewsControls,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (controls.useRealNetwork) return chain.proceed(request)

        // intercept() chạy trên thread nền của OkHttp nên sleep ở đây không làm đơ UI
        Thread.sleep(controls.delayMillis)
        if (controls.offline || controls.consumeFailure()) {
            throw IOException("Không có kết nối mạng (giả lập)")
        }

        val language = request.url.queryParameter("lang") ?: "vi"
        val json = FakeNewsJson.headlines(language, controls.nextRevision())
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(json.toResponseBody("application/json".toMediaType()))
            .build()
    }
}
// endregion
