package com.example.myapplication.course.p4.compose

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key

// Ba hàm nhỏ để đọc bytecode. Không dùng trong giao diện demo.
// region bytecode-source
@Composable
fun Greeting(name: String, suffix: String = "!") {
    Text("Chào $name$suffix")
}

@Composable
fun Branch(show: Boolean) {
    if (show) Greeting("bật") else Text("tắt")
}

@Composable
fun Tags(ids: List<Int>) {
    for (id in ids) {
        key(id) { Text("#$id") }
    }
}
// endregion
