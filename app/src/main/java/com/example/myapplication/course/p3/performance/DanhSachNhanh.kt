package com.example.myapplication.course.p3.performance

import androidx.activity.compose.ReportDrawnWhen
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
import androidx.compose.runtime.derivedStateOf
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
fun DanhSachNhanhScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Bản đã sửa") }) }) { inner ->
        NoiDungNhanh(Modifier.padding(inner))
    }
}

// region fast
@Composable
private fun NoiDungNhanh(modifier: Modifier) {
    var sanPham by remember { mutableStateOf(sanPhamMau) }
    var gio by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()
    val daCuon by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(Unit) {
        repeat(5) {
            delay(100)
            gio++
        }
    }

    val dong = remember(sanPham) { taoDongNhanh(sanPham) } // (1)
    ReportDrawnWhen { dong.isNotEmpty() } // báo "đã vẽ đầy đủ" khi có dữ liệu
    Column(modifier.fillMaxSize()) {
        NhanSoLan("Màn hình", demSoLanChay())
        DongGioHang(soLuong = { gio }) // (2) chỉ composable con đọc gio
        Text(if (daCuon) "Đã cuộn khỏi đầu" else "Đang ở đầu danh sách") // (3)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { gio++ }) { Text("Thêm vào giỏ") }
            OutlinedButton(onClick = { sanPham = chenDau(sanPham) }) { Text("Chèn đầu") }
        }
        LazyColumn(state = listState) {
            items(dong, key = { it.id }) { // (4)
                DongNhanhItem(it)
            }
        }
    }
}

@Composable
private fun DongGioHang(soLuong: () -> Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Giỏ hàng: ${soLuong()}")
        NhanSoLan("ô giỏ", demSoLanChay())
    }
}

@Composable
private fun DongNhanhItem(dong: DongNhanh) {
    var daXem by remember { mutableStateOf(false) }
    val soLan = demSoLanChay()
    ListItem(
        headlineContent = { Text(dong.ten) },
        supportingContent = { Text(dong.nhan.joinToString() + if (daXem) " · đã xem" else "") },
        trailingContent = { NhanSoLan("vẽ", soLan) },
        modifier = Modifier.clickable { daXem = true },
    )
    HorizontalDivider()
}
// endregion
