package com.example.myapplication.course.p2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p2.room.ProjectWithTasks
import com.example.myapplication.course.p2.room.TaskDatabase
import com.example.myapplication.course.p2.room.TaskEntity
import com.example.myapplication.course.p2.room.TaskViewModel
import com.example.myapplication.course.p2.room.doneCount
import com.example.myapplication.course.p2.room.progress

/** Bài 2.4: Room: cơ sở dữ liệu. */
val lesson0204Demos: List<Demo> = listOf(
    Demo("0204-tasks", "2.4 Room: danh sách công việc") { TasksScreen() },
    Demo("0204-relation", "2.4 Room: quan hệ và transaction") { ProjectsScreen() },
)

// region wiring
// Chưa có Hilt (bài 2.7): tự lấy database rồi đưa DAO vào ViewModel.
@Composable
private fun taskViewModel(): TaskViewModel {
    val context = LocalContext.current.applicationContext
    return viewModel { TaskViewModel(TaskDatabase.get(context).taskDao()) }
}
// endregion

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen() {
    val viewModel = taskViewModel()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Công việc (Room)") }) }) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            AddTaskRow(onAdd = viewModel::add)
            val list = tasks ?: return@Column // đang đọc lần đầu: chưa vẽ gì
            Text(
                "Còn ${list.count { !it.done }} / ${list.size} việc",
                Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleMedium,
            )
            LazyColumn {
                items(list, key = { it.id }) { task ->
                    TaskRow(task, onToggle = { viewModel.toggle(task) }, onDelete = { viewModel.delete(task) })
                }
            }
        }
    }
}

@Composable
private fun TaskRow(task: TaskEntity, onToggle: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        leadingContent = { Checkbox(checked = task.done, onCheckedChange = { onToggle() }) },
        headlineContent = {
            Text(task.title, textDecoration = if (task.done) TextDecoration.LineThrough else null)
        },
        supportingContent = if (task.priority > 0) ({ Text("Ưu tiên") }) else null,
        trailingContent = {
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Xóa ${task.title}") }
        },
    )
}
// endregion

@Composable
private fun AddTaskRow(onAdd: (String) -> Unit) {
    val input = rememberTextFieldState()
    Row(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(state = input, label = { Text("Việc mới") }, modifier = Modifier.weight(1f))
        Button(onClick = { onAdd(input.text.toString()); input.clearText() }) { Text("Thêm") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen() {
    val viewModel = taskViewModel()
    val projects by viewModel.projects.collectAsStateWithLifecycle()

    Scaffold(topBar = { TopAppBar(title = { Text("Dự án và việc") }) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Button(onClick = viewModel::addSampleProject) { Text("Thêm dự án mẫu (transaction)") }
            }
            items(projects.orEmpty(), key = { it.project.id }) { ProjectCard(it) }
        }
    }
}

@Composable
private fun ProjectCard(item: ProjectWithTasks) {
    val tasks = remember(item) { item.tasks.sortedBy { it.id } } // @Relation không hứa thứ tự
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(item.project.name, style = MaterialTheme.typography.titleMedium)
            Text("${item.doneCount}/${item.tasks.size} việc đã xong")
            LinearProgressIndicator(progress = { item.progress }, modifier = Modifier.fillMaxWidth())
            tasks.forEach { Text((if (it.done) "✓ " else "○ ") + it.title) }
        }
    }
}
