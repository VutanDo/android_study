package com.example.myapplication.course.p4.processdeath

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestoreScreen(viewModel: RestoreViewModel = viewModel { RestoreViewModel(createSavedStateHandle()) }) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(topBar = { TopAppBar(title = { Text("Lưu id, dựng lại object") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NoteSource.notes.forEach { note ->
                val selected = note.id == state.selected?.id
                ListItem(
                    headlineContent = { Text(note.title) },
                    leadingContent = { RadioButton(selected = selected, onClick = null) },
                    modifier = Modifier.selectable(selected = selected) { viewModel.select(note.id) },
                )
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(state.selected?.title ?: "Ghi chú không còn", style = MaterialTheme.typography.titleMedium)
                    Text(state.selected?.body.orEmpty())
                }
            }
            OutlinedTextField(
                value = state.draft,
                onValueChange = viewModel::onDraftChange,
                label = { Text("Bình luận đang gõ dở") },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "Trong Bundle: selectedId=${state.selected?.id}, draft=${state.draft.length} ký tự",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
