package com.example.myapplication.course.p2.network

// region dto
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** DTO: đúng hình dạng JSON của server. */
@Serializable
data class PostDto(
    val userId: Int,
    val id: Int,
    val title: String,
    val body: String,
)

/** Model của app: đúng thứ giao diện cần. */
data class Post(val id: Int, val title: String, val excerpt: String, val coverUrl: String)

fun PostDto.toPost() = Post(
    id = id,
    title = title.replaceFirstChar { it.uppercase() },
    excerpt = body.replace('\n', ' '),
    coverUrl = "https://picsum.photos/seed/$id/200",
)
// endregion

// region api
interface PostsApi {
    @GET("posts")
    suspend fun posts(@Query("_limit") limit: Int = 8): List<PostDto>

    @GET("posts/{id}")
    suspend fun post(@Path("id") id: Int): PostDto
}
// endregion
