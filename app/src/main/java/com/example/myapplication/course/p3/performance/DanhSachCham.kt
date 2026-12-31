package com.example.myapplication.course.p3.performance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DanhSachChamScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Bản chậm") }) }) { inner ->
        NoiDungCham(Modifier.padding(inner))
    }
}

// region slow
@Composable
private fun NoiDungCham(modifier: Modifier) {
    var sanPham by remember { mutableStateOf(sanPhamMau) }
    var gio by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    // Tự bấm "Thêm vào giỏ" 5 lần để vừa mở màn hình đã thấy kết quả.
    LaunchedEffect(Unit) {
        repeat(5) {
            delay(100)
            gio++
        }
    }

    val dong = taoDongCham(sanPham) // (1) object mới ở MỖI lần recompose
    Column(modifier.fillMaxSize()) {
        NhanSoLan("Màn hình", demSoLanChay())
        Text("Giỏ hàng: $gio") // (2) đọc state ngay ở scope của cả màn hình
        // (3) đọc vị trí cuộn trong composition: đổi theo từng pixel
        Text("Cuộn: ${listState.firstVisibleItemScrollOffset} px")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { gio++ }) { Text("Thêm vào giỏ") }
            OutlinedButton(onClick = { sanPham = chenDau(sanPham) }) { Text("Chèn đầu") }
        }
        LazyColumn(state = listState) {
            items(dong) { // (4) không có key
                DongChamItem(it)
            }
        }
    }
}

@Composable
private fun DongChamItem(dong: DongCham) {
    var daXem by remember { mutableStateOf(false) }
    val soLan = demSoLanChay() // đếm ở chính scope của dòng
    ListItem(
        headlineContent = { Text(dong.ten) },
        supportingContent = { Text(dong.nhan.joinToString() + if (daXem) " · đã xem" else "") },
        trailingContent = { NhanSoLan("vẽ", soLan) },
        modifier = Modifier.clickable { daXem = true },
    )
    HorizontalDivider()
}
// endregion
