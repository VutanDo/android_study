package com.example.myapplication.course.p3.interop06

import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.BackgroundColorSpan
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.TextView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

const val ARTICLE =
    "AndroidView đặt một View cổ điển vào giữa giao diện Compose. " +
        "Khối factory tạo View một lần, khối update chạy lại khi state mà nó đọc thay đổi."

// region matches
/** Vị trí mọi lần [query] xuất hiện trong [text], không phân biệt hoa thường. */
fun findMatches(text: String, query: String): List<IntRange> {
    if (query.isBlank()) return emptyList()
    return generateSequence(text.indexOf(query, ignoreCase = true)) { previous ->
        text.indexOf(query, previous + query.length, ignoreCase = true)
    }
        .takeWhile { it >= 0 }
        .map { it until it + query.length }
        .toList()
}
// endregion

// region span
/** Tô nền các chỗ khớp và biến chữ "factory" thành liên kết bấm được. */
fun styledArticle(query: String, linkWord: String, onLinkClick: () -> Unit): SpannableString {
    val spannable = SpannableString(ARTICLE)
    findMatches(ARTICLE, query).forEach { range ->
        spannable.setSpan(
            BackgroundColorSpan(Color.argb(110, 255, 193, 7)),
            range.first, range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
    }
    findMatches(ARTICLE, linkWord).forEach { range ->
        val link = object : ClickableSpan() {
            override fun onClick(widget: View) = onLinkClick()
            override fun updateDrawState(ds: TextPaint) {
                super.updateDrawState(ds)
                ds.isUnderlineText = true
            }
        }
        spannable.setSpan(link, range.first, range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        spannable.setSpan(
            StyleSpan(Typeface.BOLD),
            range.first, range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
    }
    return spannable
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpannableScreen() {
    var query by rememberSaveable { mutableStateOf("view") }
    var textSize by rememberSaveable { mutableFloatStateOf(20f) }
    var linkClicks by rememberSaveable { mutableIntStateOf(0) }
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val linkColor = MaterialTheme.colorScheme.primary.toArgb()

    Scaffold(topBar = { TopAppBar(title = { Text("TextView trong Compose") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Tô sáng từ") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Cỡ chữ: ${textSize.toInt()} sp")
            Slider(value = textSize, onValueChange = { textSize = it }, valueRange = 14f..32f)

            Card(Modifier.fillMaxWidth()) {
                // region android-view
                AndroidView(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    factory = { context ->
                        // Chạy một lần: tạo View và cài những thứ không đổi.
                        TextView(context).apply {
                            movementMethod = LinkMovementMethod.getInstance()
                        }
                    },
                    update = { view ->
                        // Chạy sau factory và mỗi khi state đọc ở đây thay đổi.
                        view.text = styledArticle(query, "factory") { linkClicks++ }
                        view.textSize = textSize
                        view.setTextColor(textColor)
                        view.setLinkTextColor(linkColor)
                    },
                )
                // endregion
            }
            Text("Đã bấm liên kết “factory”: $linkClicks lần (đếm bằng state Compose)")
        }
    }
}
