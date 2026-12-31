package com.example.myapplication.course.p1.notes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteListScreen(
    notes: List<Note>,
    snackbarHostState: SnackbarHostState,
    onNoteClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onDelete: (Int) -> Unit,
    initialQuery: String = "",
) {
    // State của riêng màn này: từ khóa và màu đang lọc
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var filter by rememberSaveable { mutableStateOf<NoteColor?>(null) }
    // Không lưu kết quả lọc thành state riêng: luôn TÍNH từ dữ liệu gốc
    val visibleNotes = notes.filterNotes(query, filter)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Ghi chú (${notes.size})") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = "Thêm ghi chú")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            SearchField(query = query, onQueryChange = { query = it })
            ColorFilterRow(selected = filter, onSelect = { filter = it })

            when {
                notes.isEmpty() -> EmptyState(
                    Icons.Outlined.EditNote, "Chưa có ghi chú nào", "Bấm nút + để bắt đầu",
                )
                visibleNotes.isEmpty() -> EmptyState(
                    Icons.Filled.SearchOff, "Không tìm thấy", "Thử từ khóa hoặc màu khác",
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    // chừa đáy 88.dp để nút + không che thẻ cuối
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(visibleNotes, key = { it.id }) { note ->
                        SwipeableNoteCard(
                            note = note,
                            onClick = dropUnlessResumed { onNoteClick(note.id) },
                            onDelete = { onDelete(note.id) },
                            modifier = Modifier.animateItem(), // trượt mượt khi thêm/xóa
                        )
                    }
                }
            }
        }
    }
}

// endregion

// region search
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Tìm ghi chú...") },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Xóa từ khóa")
                }
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
}

@Composable
private fun ColorFilterRow(selected: NoteColor?, onSelect: (NoteColor?) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelect(null) },
            label = { Text("Tất cả") },
        )
        NoteColor.entries.filter { it != NoteColor.DEFAULT }.forEach { color ->
            FilterChip(
                selected = selected == color,
                // bấm lại chip đang chọn để bỏ lọc
                onClick = { onSelect(if (selected == color) null else color) },
                label = { Text(color.label) },
            )
        }
    }
}

// endregion

// region empty
@Composable
private fun EmptyState(icon: ImageVector, title: String, hint: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(hint)
    }
}
// endregion
