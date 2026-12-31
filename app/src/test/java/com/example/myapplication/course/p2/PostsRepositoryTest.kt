package com.example.myapplication.course.p2

// region setup
import com.example.myapplication.course.p2.network.NetworkError
import com.example.myapplication.course.p2.network.NetworkResult
import com.example.myapplication.course.p2.network.PostsRepository
import com.example.myapplication.course.p2.network.createHttpClient
import com.example.myapplication.course.p2.network.createPostsApi
import java.time.Duration
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PostsRepositoryTest {
    private val server = MockWebServer() // HTTP server thật, chạy ngay trên máy bạn

    @Before fun start() = server.start()
    @After fun stop() = server.close()

    private fun repository(client: OkHttpClient = createHttpClient(log = {})) =
        PostsRepository(createPostsApi(client, server.url("/").toString()))

    private fun response(code: Int = 200, body: String) =
        MockResponse.Builder().code(code).body(body).build()
    // endregion

    // region success
    @Test
    fun success_mapsDtoAndSendsExpectedRequest() = runBlocking {
        server.enqueue(response(body = """[{"userId":1,"id":7,"title":"xin chào","body":"a\nb","extra":true}]"""))

        val result = repository().latest() as NetworkResult.Success

        assertEquals("Xin chào", result.data.single().title)
        assertEquals("a b", result.data.single().excerpt)
        val request = server.takeRequest()
        assertEquals("/posts?_limit=8", request.target)
        assertEquals("khoa-hoc-android", request.headers["X-Client"])
    }
    // endregion

    // region errors
    @Test
    fun http500_isHttpError() = runBlocking {
        server.enqueue(response(code = 500, body = "boom"))

        assertEquals(failure(NetworkError.Http(500)), repository().latest())
    }

    @Test
    fun wrongJson_isBadData() = runBlocking {
        server.enqueue(response(body = """[{"id":"một"}]"""))

        assertEquals(failure(NetworkError.BadData), repository().latest())
    }

    @Test
    fun droppedConnection_isNoConnection() = runBlocking {
        server.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())
        val client = createHttpClient(log = {}).newBuilder().retryOnConnectionFailure(false).build()

        assertEquals(failure(NetworkError.NoConnection), repository(client).latest())
    }

    @Test
    fun slowServer_isTimeout() = runBlocking {
        server.enqueue(MockResponse.Builder().onResponseStart(SocketEffect.Stall).build())
        val client = createHttpClient(log = {}).newBuilder().readTimeout(Duration.ofMillis(200)).build()

        assertEquals(failure(NetworkError.Timeout), repository(client).latest())
    }

    private fun failure(error: NetworkError) = NetworkResult.Failure(error)
    // endregion
}
