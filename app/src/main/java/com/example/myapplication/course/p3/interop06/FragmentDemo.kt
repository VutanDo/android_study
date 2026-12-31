package com.example.myapplication.course.p3.interop06

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.compose.AndroidFragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FragmentScreen(log: LifecycleLogViewModel = viewModel()) {
    var shown by rememberSaveable { mutableStateOf(true) }
    val entries by log.entries.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Fragment trong Compose") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Hiện Fragment", Modifier.weight(1f))
                Switch(checked = shown, onCheckedChange = { shown = it })
                TextButton(onClick = log::clear) { Text("Xóa log") }
            }
            // region android-fragment
            if (shown) {
                // Vào composition thì Fragment được add; rời composition thì được remove.
                AndroidFragment<HostFragment>(Modifier.fillMaxWidth().height(220.dp))
            }
            // endregion
            Text("Callback (mới nhất ở trên):")
            LazyColumn(Modifier.fillMaxSize()) {
                items(entries.asReversed()) { entry -> Text(entry, fontSize = 13.sp) }
            }
        }
    }
}
