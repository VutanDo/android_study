package com.example.myapplication.course.p2.network

// region result
import java.io.IOException
import java.io.InterruptedIOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Failure(val error: NetworkError) : NetworkResult<Nothing>
}

sealed interface NetworkError {
    data class Http(val code: Int) : NetworkError // server trả lời, nhưng là 4xx/5xx
    data object NoConnection : NetworkError
    data object Timeout : NetworkError
    data object BadData : NetworkError // JSON không khớp DTO
}

// Chỉ bắt những lỗi đoán trước được. Không bắt Exception chung: sẽ nuốt cả CancellationException.
suspend fun <T> apiCall(block: suspend () -> T): NetworkResult<T> = try {
    NetworkResult.Success(block())
} catch (e: HttpException) {
    NetworkResult.Failure(NetworkError.Http(e.code()))
} catch (e: InterruptedIOException) { // gồm SocketTimeoutException; phải đứng trước IOException
    NetworkResult.Failure(NetworkError.Timeout)
} catch (e: IOException) {
    NetworkResult.Failure(NetworkError.NoConnection)
} catch (e: SerializationException) {
    NetworkResult.Failure(NetworkError.BadData)
}
// endregion

// region message
fun NetworkError.message(): String = when (this) {
    is NetworkError.Http -> if (code >= 500) "Máy chủ đang lỗi ($code). Thử lại sau." else "Yêu cầu bị từ chối ($code)."
    NetworkError.NoConnection -> "Không có kết nối mạng."
    NetworkError.Timeout -> "Máy chủ trả lời quá lâu."
    NetworkError.BadData -> "Dữ liệu nhận về không đọc được."
}
// endregion

// region repository
class PostsRepository(private val api: PostsApi) {
    suspend fun latest(): NetworkResult<List<Post>> =
        apiCall { api.posts().map { it.toPost() } }
}
// endregion
