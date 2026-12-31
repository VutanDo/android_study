package com.example.myapplication.course.p2

import com.example.myapplication.course.p2.network.FakeInterceptor
import com.example.myapplication.course.p2.network.NetworkError
import com.example.myapplication.course.p2.network.NetworkResult
import com.example.myapplication.course.p2.network.PostsRepository
import com.example.myapplication.course.p2.network.REAL_BASE_URL
import com.example.myapplication.course.p2.network.Scenario
import com.example.myapplication.course.p2.network.createHttpClient
import com.example.myapplication.course.p2.network.createPostsApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeInterceptorTest {
    private var scenario = Scenario.OK
    private val client = createHttpClient(log = {}, last = FakeInterceptor({ scenario }, { ByteArray(0) }))
    private val repository = PostsRepository(createPostsApi(client, REAL_BASE_URL))

    @Test
    fun ok_returnsFivePostsWithoutNetwork() = runBlocking {
        val result = repository.latest() as NetworkResult.Success

        assertEquals(5, result.data.size)
    }

    @Test
    fun otherScenarios_mapToErrors() = runBlocking {
        val expected = mapOf(
            Scenario.SERVER_ERROR to NetworkError.Http(500),
            Scenario.OFFLINE to NetworkError.NoConnection,
            Scenario.BAD_JSON to NetworkError.BadData,
        )
        for ((next, error) in expected) {
            scenario = next
            assertEquals(NetworkResult.Failure(error), repository.latest())
        }
    }
}
