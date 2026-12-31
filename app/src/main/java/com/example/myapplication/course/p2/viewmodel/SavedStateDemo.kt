package com.example.myapplication.course.p2.viewmodel

import android.os.Process
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel

// region saved-vm
class DraftViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
    // Chỉ nằm trong bộ nhớ: sống qua xoay máy, mất khi process bị giết.
    var plain by mutableStateOf("Bản nháp A")
        private set

    // Được chép vào Bundle của hệ thống: còn lại cả khi process bị giết.
    var saved by mutableStateOf(savedStateHandle["saved"] ?: "Bản nháp B")
        private set

    fun onPlainChange(text: String) {
        plain = text
    }

    fun onSavedChange(text: String) {
        saved = text
        savedStateHandle["saved"] = text
    }
}
// endregion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedStateDemo(
    viewModel: DraftViewModel = viewModel { DraftViewModel(createSavedStateHandle()) },
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Process death") }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Process id: ${Process.myPid()}", style = MaterialTheme.typography.titleMedium)
            Text("Sửa cả hai ô, bấm Home, cho hệ thống giết process, rồi mở lại app.")
            OutlinedTextField(
                value = viewModel.plain,
                onValueChange = viewModel::onPlainChange,
                label = { Text("Chỉ trong ViewModel") },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = viewModel.saved,
                onValueChange = viewModel::onSavedChange,
                label = { Text("ViewModel + SavedStateHandle") },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
