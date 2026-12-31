package com.example.myapplication.course.p3.interop06

import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

data class Article(val title: String, val body: String)

val articles = listOf(
    Article("Vì sao còn View?", "Nhiều thư viện chỉ cung cấp View: bản đồ, quảng cáo, trình duyệt nhúng."),
    Article("Ký tự <đặc biệt> & an toàn", "Chuỗi <script>alert(1)</script> phải hiện ra thành chữ, không được chạy."),
)

// region html
fun escapeHtml(text: String): String =
    text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

/** Trang HTML tạo tại chỗ, không cần mạng. Mọi dữ liệu chèn vào đều được escape. */
fun articleHtml(article: Article): String = """
    <html>
    <head><meta name="viewport" content="width=device-width, initial-scale=1"></head>
    <body style="font-family: sans-serif; background: #ffffff; color: #1d2330; margin: 16px">
      <h2>${escapeHtml(article.title)}</h2>
      <p>${escapeHtml(article.body)}</p>
      <p><a href="app://next">Đọc bài tiếp theo</a></p>
    </body>
    </html>
""".trimIndent()
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var loads by remember { mutableIntStateOf(0) }
    var lastLink by remember { mutableStateOf("chưa có") }

    Scaffold(topBar = { TopAppBar(title = { Text("WebView trong Compose") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.padding(horizontal = 16.dp)) {
                articles.indices.forEach { i ->
                    FilterChip(
                        selected = index == i,
                        onClick = { index = i },
                        label = { Text("Bài ${i + 1}") },
                        modifier = Modifier.padding(end = 8.dp),
                    )
                }
            }
            Text(
                "Số lần nạp trang: $loads · Link vừa chặn: $lastLink",
                Modifier.padding(horizontal = 16.dp),
            )
            ArticleWebView(
                html = articleHtml(articles[index]),
                onLoad = { loads++ },
                onLink = { url ->
                    lastLink = url
                    index = (index + 1) % articles.size
                },
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        }
    }
}

// region web-view
@Composable
fun ArticleWebView(
    html: String,
    onLoad: () -> Unit,
    onLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // factory chỉ chạy một lần, nên đọc callback qua state để luôn gọi bản mới nhất.
    val currentOnLink by rememberUpdatedState(onLink)

    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                // JavaScript tắt sẵn: trang này không cần, đừng bật.
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        currentOnLink(request.url.toString())
                        return true // app tự xử lý, WebView không điều hướng
                    }
                }
            }
        },
        update = { webView ->
            // update có thể chạy nhiều lần: chỉ nạp khi nội dung thật sự đổi.
            if (webView.tag != html) {
                webView.tag = html
                webView.loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                onLoad()
            }
        },
        onRelease = { webView -> webView.destroy() },
    )
}
// endregion
