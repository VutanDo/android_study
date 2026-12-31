package com.example.myapplication.course.p2.viewmodel

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel

// region route
/** Tầng "biết ViewModel": lấy ViewModel, gom state, nối sự kiện. Không vẽ gì. */
@Composable
fun TodoRoute(
    viewModel: TodoViewModel = viewModel { TodoViewModel(createSavedStateHandle()) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TodoScreen(
        uiState = uiState,
        draft = viewModel.draft,
        onDraftChange = viewModel::onDraftChange,
        onAddClick = viewModel::onAddClick,
        onToggle = viewModel::onToggle,
        onFilterChange = viewModel::onFilterChange,
        onMessageShown = viewModel::onMessageShown,
    )
}
// endregion

// region screen
/** Tầng "chỉ vẽ": nhận dữ liệu và lambda, không biết ViewModel nào tồn tại. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    uiState: TodoUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onToggle: (Int) -> Unit,
    onFilterChange: (TodoFilter) -> Unit,
    onMessageShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Hiện thông báo xong thì báo lại cho ViewModel, để xoay máy không hiện lại.
    uiState.message?.let { message ->
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Việc cần làm") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding).imePadding().padding(horizontal = 16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = onDraftChange,
                    label = { Text("Việc mới") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onAddClick, enabled = draft.isNotBlank() && !uiState.isSaving) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Thêm")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TodoFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = filter == uiState.filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter.label) },
                    )
                }
            }
            LazyColumn(Modifier.fillMaxWidth()) {
                items(uiState.visibleItems, key = { it.id }) { item ->
                    ListItem(
                        headlineContent = { Text(item.title) },
                        leadingContent = { Checkbox(checked = item.done, onCheckedChange = null) },
                        modifier = Modifier.toggleable(
                            value = item.done,
                            role = Role.Checkbox,
                            onValueChange = { onToggle(item.id) },
                        ),
                    )
                }
            }
        }
    }
}
// endregion
