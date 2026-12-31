package com.example.myapplication.course.p2.network

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

enum class Scenario(val label: String) {
    OK("Thành công"), SERVER_ERROR("Lỗi 500"), OFFLINE("Mất mạng"), BAD_JSON("JSON hỏng")
}

// region fake
/** Trả lời ngay trong app: không gọi chain.proceed() nên không có byte nào ra mạng. */
class FakeInterceptor(
    private val scenario: () -> Scenario,
    private val image: (seed: String) -> ByteArray,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url

        fun reply(code: Int, type: String, bytes: ByteArray) = Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code == 200) "OK" else "Error")
            .body(bytes.toResponseBody(type.toMediaType()))
            .build()

        if (url.host == "picsum.photos") {
            val seed = url.pathSegments[1]
            // "slow": giữ request cho tới khi bị hủy (tối đa 30 giây) để nhìn được placeholder.
            if (seed == "slow") {
                repeat(300) { if (!chain.call().isCanceled()) Thread.sleep(100) }
                throw IOException("Ảnh quá chậm")
            }
            return if (seed == "missing") reply(404, "text/plain", ByteArray(0))
            else reply(200, "image/png", image(seed))
        }

        return when (scenario()) {
            Scenario.OK -> reply(200, "application/json", FAKE_POSTS.encodeToByteArray())
            Scenario.SERVER_ERROR -> reply(500, "text/plain", "boom".encodeToByteArray())
            Scenario.OFFLINE -> throw IOException("Giả lập mất mạng")
            Scenario.BAD_JSON -> reply(200, "application/json", """[{"id":"một"}]""".encodeToByteArray())
        }
    }
}
// endregion

// region json
val FAKE_POSTS = """
[
  {"userId":1,"id":1,"title":"coroutine trong 10 phút","body":"suspend không chặn thread.\nXem lại bài 2.2."},
  {"userId":1,"id":2,"title":"flow và StateFlow","body":"Dòng dữ liệu nhiều giá trị, cập nhật giao diện."},
  {"userId":2,"id":3,"title":"room lưu gì, ở đâu","body":"SQLite bọc trong Kotlin, truy vấn được kiểm tra lúc build."},
  {"userId":2,"id":4,"title":"dataStore cho cài đặt","body":"Ghi nguyên khối, đọc bằng Flow."},
  {"userId":3,"id":5,"title":"retrofit đọc JSON","body":"Một interface, vài annotation."}
]
""".trimIndent()
// endregion
