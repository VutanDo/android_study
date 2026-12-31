package com.example.myapplication.course.p2

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.CachePolicy
import coil3.request.crossfade
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.network.FakeInterceptor
import com.example.myapplication.course.p2.network.Post
import com.example.myapplication.course.p2.network.PostsRepository
import com.example.myapplication.course.p2.network.PostsUiState
import com.example.myapplication.course.p2.network.PostsViewModel
import com.example.myapplication.course.p2.network.REAL_BASE_URL
import com.example.myapplication.course.p2.network.Scenario
import com.example.myapplication.course.p2.network.createHttpClient
import com.example.myapplication.course.p2.network.createPostsApi
import java.io.ByteArrayOutputStream
import okhttp3.OkHttpClient

/** Bài 2.6: Gọi mạng: Retrofit, Coil. */
val lesson0206Demos: List<Demo> = listOf(
    Demo("0206-posts", "2.6 Retrofit: danh sách bài viết") { PostsScreen() },
    Demo("0206-images", "2.6 Coil: ba trạng thái ảnh") { ImageStatesScreen() },
)

/** Kịch bản của server giả. Là Compose state nên chip tự cập nhật; interceptor đọc nó từ thread của OkHttp. */
private object FakeServer {
    var scenario by mutableStateOf(Scenario.OK)
}

private fun demoClient(real: Boolean): OkHttpClient = createHttpClient(
    log = { Log.d("Lesson0206", it) },
    last = if (real) null else FakeInterceptor({ FakeServer.scenario }, ::fakeImage),
)

// region loader
// Coil dùng chung OkHttpClient: cùng timeout, log, header và (ở đây) server giả.
private fun imageLoader(context: Context, client: OkHttpClient) = ImageLoader.Builder(context)
    .components { add(OkHttpNetworkFetcherFactory(callFactory = { client })) }
    .diskCachePolicy(CachePolicy.DISABLED) // để công tắc mạng thật/giả không đọc ảnh cũ trên đĩa
    .crossfade(true)
    .build()
// endregion

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostsScreen() {
    var real by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current.applicationContext
    val client = remember(real) { demoClient(real) }
    val loader = remember(real) { imageLoader(context, client) }
    // key khác nhau: mỗi nguồn dữ liệu có ViewModel riêng.
    val viewModel = viewModel(key = "0206-$real") {
        // Cùng URL cho cả hai chế độ: server giả trả lời trước khi request rời máy.
        PostsViewModel(PostsRepository(createPostsApi(client, REAL_BASE_URL)))
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Bài viết") }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Dùng mạng thật", Modifier.weight(1f))
                Switch(checked = real, onCheckedChange = { real = it })
            }
            if (!real) {
                FlowRow(Modifier.padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Scenario.entries.forEach { item ->
                        FilterChip(
                            selected = item == FakeServer.scenario,
                            onClick = { FakeServer.scenario = item; viewModel.load() },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
            when (val state = uiState) {
                PostsUiState.Loading -> CircularProgressIndicator(Modifier.padding(32.dp).align(Alignment.CenterHorizontally))
                is PostsUiState.Error -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                    Button(onClick = viewModel::load) { Text("Thử lại") }
                }
                is PostsUiState.Content -> LazyColumn {
                    items(state.posts, key = { it.id }) { PostRow(it, loader) }
                }
            }
        }
    }
}
// endregion

// region row
@Composable
private fun PostRow(post: Post, loader: ImageLoader) {
    ListItem(
        leadingContent = {
            AsyncImage(
                model = post.coverUrl,
                imageLoader = loader,
                contentDescription = null, // ảnh trang trí: tiêu đề đã nói đủ
                placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
                error = ColorPainter(MaterialTheme.colorScheme.errorContainer),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
            )
        },
        headlineContent = { Text(post.title) },
        supportingContent = { Text(post.excerpt, maxLines = 2, overflow = TextOverflow.Ellipsis) },
    )
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageStatesScreen() {
    val context = LocalContext.current.applicationContext
    val loader = remember { imageLoader(context, demoClient(real = false)) }

    Scaffold(topBar = { TopAppBar(title = { Text("Ba trạng thái của ảnh") }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ImageState("Đang tải (placeholder)", "https://picsum.photos/seed/slow/200", loader)
            ImageState("Tải xong", "https://picsum.photos/seed/7/200", loader)
            ImageState("Lỗi 404 (error)", "https://picsum.photos/seed/missing/200", loader)
        }
    }
}

@Composable
private fun ImageState(label: String, url: String, loader: ImageLoader) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(140.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surface)) {
            AsyncImage(
                model = url,
                imageLoader = loader,
                contentDescription = label,
                placeholder = ColorPainter(MaterialTheme.colorScheme.surfaceVariant),
                error = ColorPainter(MaterialTheme.colorScheme.error),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Text(label)
    }
}

/** Vẽ một ảnh PNG nhỏ tại chỗ để demo không cần internet. */
private fun fakeImage(seed: String): ByteArray {
    val colors = longArrayOf(0xFF2E7D5B, 0xFF2F6FD6, 0xFFB7791F, 0xFF8E44AD, 0xFFC0392B)
    val bitmap = Bitmap.createBitmap(200, 200, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(colors[(seed.toIntOrNull() ?: 0) % colors.size].toInt())
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 96f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(seed.take(2), 100f, 134f, paint)
    return ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
}
