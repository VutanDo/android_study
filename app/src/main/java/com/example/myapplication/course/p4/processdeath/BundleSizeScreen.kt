package com.example.myapplication.course.p4.processdeath

import android.os.Bundle
import android.os.Parcel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// region measure
/** Số byte mà [bundle] chiếm khi được ghi vào Parcel, tức là thứ đi qua Binder. */
fun parcelSizeBytes(bundle: Bundle): Int {
    val parcel = Parcel.obtain()
    return try {
        parcel.writeBundle(bundle)
        parcel.dataSize()
    } finally {
        parcel.recycle()
    }
}

private fun wholeList(count: Int) = Bundle().apply {
    // Mỗi ghi chú 500 ký tự; String nằm trong Parcel dạng UTF-16, 2 byte một ký tự.
    putStringArrayList("notes", ArrayList(List(count) { "x".repeat(500) }))
}

private fun idsOnly(count: Int) = Bundle().apply {
    putIntArray("ids", IntArray(count) { it })
}
// endregion

private val HEAVY_CHOICES_KB = listOf(200, 700, 2_048)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BundleSizeScreen() {
    val rows = remember {
        listOf(10, 100, 1_000).map { Triple(it, parcelSizeBytes(wholeList(it)), parcelSizeBytes(idsOnly(it))) }
    }
    // Cố ý dùng remember: sau khi app crash và mở lại, công tắc trở về tắt.
    var heavyKb by remember { mutableStateOf<Int?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("Bundle nặng bao nhiêu?") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TableRow("Số ghi chú", "Cả danh sách", "Chỉ id", bold = true)
            rows.forEach { (count, whole, ids) ->
                TableRow("$count", kb(whole), kb(ids))
                HorizontalDivider()
            }
            Text(
                "Vùng đệm Binder của cả process: khoảng 1 MB. Khuyến nghị cho saved state: dưới 50 KB.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text("Nhét thêm vào saved state, rồi bấm Home:")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HEAVY_CHOICES_KB.forEach { size ->
                    FilterChip(
                        selected = heavyKb == size,
                        onClick = { heavyKb = if (heavyKb == size) null else size },
                        label = { Text("$size KB") },
                    )
                }
            }
            heavyKb?.let { size -> key(size) { HeavyState(size) } }
        }
    }
}

// region heavy
@Composable
private fun HeavyState(sizeKb: Int) {
    // Cố ý nhét mảng lớn vào Bundle để tìm ngưỡng thật.
    val heavy = rememberSaveable { ByteArray(sizeKb * 1024) }
    Text("Đang giữ ${heavy.size / 1024} KB trong rememberSaveable.")
}
// endregion

private fun kb(bytes: Int) = if (bytes < 1024) "$bytes B" else "${bytes / 1024} KB"

@Composable
private fun TableRow(a: String, b: String, c: String, bold: Boolean = false) {
    val weight = if (bold) FontWeight.Bold else FontWeight.Normal
    Row(Modifier.fillMaxWidth()) {
        Text(a, Modifier.weight(1f), fontWeight = weight)
        Text(b, Modifier.weight(1f), fontWeight = weight)
        Text(c, Modifier.weight(1f), fontWeight = weight)
    }
}
