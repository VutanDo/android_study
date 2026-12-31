package com.example.myapplication.course.p1.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed

// region draft
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    note: Note?,
    onSave: (Note) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(note?.title.orEmpty()) }
    var content by rememberSaveable { mutableStateOf(note?.content.orEmpty()) }
    var color by rememberSaveable { mutableStateOf(note?.color ?: NoteColor.DEFAULT) }
    var pinned by rememberSaveable { mutableStateOf(note?.pinned ?: false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    // Bản nháp = dữ liệu đang gõ. So với bản gốc để biết có thay đổi không.
    val original = note ?: Note(NEW_NOTE_ID, "", "")
    val draft = original.copy(title = title, content = content, color = color, pinned = pinned)
    val isDirty = draft != original
    val error = validateNote(title, content)
    val titleError = error == NoteError.TITLE_TOO_LONG
    // Đang chuyển màn thì bỏ qua cú bấm: bấm đúp ✓ không lưu 2 lần
    val save = dropUnlessResumed { onSave(draft) }

    // Chỉ chặn nút Back khi có thay đổi chưa lưu
    BackHandler(enabled = isDirty) { showDiscardDialog = true }

    // endregion

    // region editor-ui
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (note == null) "Ghi chú mới" else "Sửa ghi chú") },
                navigationIcon = {
                    IconButton(onClick = { if (isDirty) showDiscardDialog = true else onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
                actions = {
                    IconButton(onClick = { pinned = !pinned }) {
                        Icon(
                            if (pinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (pinned) "Bỏ ghim" else "Ghim",
                        )
                    }
                    if (note != null) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Filled.Delete, contentDescription = "Xóa")
                        }
                    }
                    IconButton(onClick = save, enabled = error == null) {
                        Icon(Icons.Filled.Check, contentDescription = "Lưu")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ColorPicker(selected = color, onSelect = { color = it })
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Tiêu đề") },
                singleLine = true,
                isError = titleError,
                supportingText = if (titleError) {
                    { Text(NoteError.TITLE_TOO_LONG.message) }
                } else {
                    null
                },
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Nội dung") },
                modifier = Modifier.fillMaxWidth().weight(1f),
            )
        }
    }

    // endregion

    // region dialog
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Bỏ thay đổi?") },
            text = { Text("Nội dung vừa sửa sẽ không được lưu.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                ) { Text("Bỏ") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Viết tiếp") }
            },
        )
    }
    // endregion
}

// region color-picker
@Composable
private fun ColorPicker(selected: NoteColor, onSelect: (NoteColor) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NoteColor.entries.forEach { color ->
            val isSelected = color == selected
            Box(
                modifier = Modifier
                    .size(48.dp) // vùng chạm tối thiểu 48dp
                    .clip(CircleShape)
                    .background(color.container())
                    .border(
                        width = if (isSelected) 3.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(color) },
                    )
                    .semantics { contentDescription = color.label }, // cho TalkBack
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) Icon(Icons.Filled.Check, contentDescription = null)
            }
        }
    }
}
// endregion
