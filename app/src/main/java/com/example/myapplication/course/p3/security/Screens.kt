package com.example.myapplication.course.p3.security

import android.util.Base64
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeystoreScreen() {
    var chu by remember { mutableStateOf("token-phien-abc123") }
    // Demo gọi Keystore ngay trong composition cho gọn; app thật làm ở tầng dữ liệu, trên Dispatchers.IO.
    var banMa by remember { mutableStateOf(maHoa(chu, layKhoa())) }

    Scaffold(topBar = { TopAppBar(title = { Text("Android Keystore") }) }) { inner ->
        Column(
            Modifier.padding(inner).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(chu, { chu = it }, label = { Text("Bí mật") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = { banMa = maHoa(chu, layKhoa()) }) { Text("Mã hóa lại") }
            Muc("IV (Base64)", Base64.encodeToString(banMa.iv, Base64.NO_WRAP))
            Muc("Bản mã (Base64)", Base64.encodeToString(banMa.duLieu, Base64.NO_WRAP))
            Muc("Giải mã lại", giaiMa(banMa, layKhoa()))
        }
    }
}

@Composable
private fun Muc(ten: String, giaTri: String) {
    Column {
        Text(ten, style = MaterialTheme.typography.labelLarge)
        Text(giaTri, fontFamily = FontFamily.Monospace)
    }
}

private val LINK_MAU = listOf(
    "https://developer.android.com/privacy-and-security",
    "http://developer.android.com/",
    "https://developer.android.com.evil.example/",
    "https://kotlinlang.org@evil.example/",
    "javascript:alert(document.cookie)",
    "file:///data/data/com.example.myapplication/",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KiemTraLinkScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Link nào được mở?") }) }) { inner ->
        Column(Modifier.padding(inner).verticalScroll(rememberScrollState())) {
            LINK_MAU.forEach { link ->
                val ok = duocPhepMo(link)
                ListItem(
                    headlineContent = { Text(link, fontFamily = FontFamily.Monospace) },
                    supportingContent = {
                        Text(
                            if (ok) "✅ Cho mở" else "⛔ Từ chối",
                            color = if (ok) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        )
                    },
                )
                HorizontalDivider()
            }
        }
    }
}
