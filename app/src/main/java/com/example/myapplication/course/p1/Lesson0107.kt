package com.example.myapplication.course.p1

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.course.Demo
import kotlinx.coroutines.launch

// region lesson0107-demos
val lesson0107Demos: List<Demo> = listOf(
    Demo("0107-contacts", "1.7 · LazyColumn + sticky header") { ContactsDemo0107() },
    Demo("0107-grid", "1.7 · LazyRow + LazyVerticalGrid") { GridDemo0107() },
    Demo("0107-staggered", "1.7 · Staggered grid") { StaggeredDemo0107() },
    Demo("0107-select-delete", "1.7 · Chọn và xóa") { SelectDeleteDemo0107() },
    Demo("0107-keys", "1.7 · Có key và không có key") { KeysDemo0107() },
)
// endregion

// region contact0107
private data class Contact0107(val id: Int, val name: String)

private val contacts0107: List<Contact0107> = listOf(
    "An", "Anh", "Bảo", "Bình", "Bích", "Châu", "Chi", "Cường", "Dũng",
    "Duy", "Dương", "Giang", "Hà", "Hải", "Hạnh", "Khánh", "Khoa", "Lan", "Linh",
    "Long", "Mai", "Minh", "My", "Nam", "Nga", "Ngọc", "Phúc", "Phương", "Quân", "Quỳnh",
).mapIndexed { index, name -> Contact0107(index, name) }
// endregion

// region contacts-demo0107
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContactsDemo0107() {
    // Mở sẵn ở giữa danh sách để thấy sticky header và nút "lên đầu"
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 5)
    val scope = rememberCoroutineScope()
    val showTopButton by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }
    val groups = remember { contacts0107.groupBy { it.name.first() } }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Danh bạ") }) },
        floatingActionButton = {
            if (showTopButton) {
                SmallFloatingActionButton(onClick = {
                    scope.launch { listState.animateScrollToItem(0) }
                }) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Lên đầu") }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // contentPadding: nội dung cuộn "chui" xuống dưới thanh hệ thống nhưng không bị che
            contentPadding = innerPadding,
        ) {
            groups.forEach { (letter, people) ->
                stickyHeader(key = "header-$letter", contentType = "header") {
                    Text(
                        "$letter",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }
                items(people, key = { it.id }, contentType = { "contact" }) { person ->
                    ListItem(
                        headlineContent = { Text(person.name) },
                        supportingContent = { Text("09xx xxx ${100 + person.id}") },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
// endregion

// region palette0107
private val palette0107 = listOf(
    Color(0xFFEF9A9A), Color(0xFF90CAF9), Color(0xFFA5D6A7),
    Color(0xFFFFCC80), Color(0xFFCE93D8), Color(0xFF80CBC4),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GridDemo0107() {
    Scaffold(topBar = { TopAppBar(title = { Text("Thư viện ảnh") }) }) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 110.dp), // tự tính số cột theo bề rộng
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Một item chiếm trọn hàng, bên trong là danh sách ngang
            item(span = { GridItemSpan(maxLineSpan) }) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Tất cả", "Du lịch", "Gia đình", "Món ăn", "Thú cưng")) { tag ->
                        AssistChip(onClick = { }, label = { Text(tag) })
                    }
                }
            }
            items((1..60).toList(), key = { it }) { number ->
                Box(
                    modifier = Modifier
                        .aspectRatio(1f) // ô vuông
                        .background(palette0107[number % palette0107.size]),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$number", color = Color.Black)
                }
            }
        }
    }
}
// endregion

// region staggered-demo0107
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaggeredDemo0107() {
    Scaffold(topBar = { TopAppBar(title = { Text("Ghi chú (staggered)") }) }) { innerPadding ->
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalItemSpacing = 8.dp,
        ) {
            items((1..40).toList(), key = { it }) { number ->
                // Chiều cao khác nhau để thấy hiệu ứng so le
                Card(Modifier.fillMaxWidth().height((80 + (number * 47) % 120).dp)) {
                    Text("Ghi chú $number", Modifier.padding(12.dp))
                }
            }
        }
    }
}
// endregion

// region select-delete-demo0107
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectDeleteDemo0107() {
    var tasks by remember { mutableStateOf((1..20).map { Contact0107(it, "Công việc số $it") }) }
    var selected by remember { mutableStateOf(setOf(2, 4)) } // chọn sẵn 2 dòng

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đã chọn ${selected.size}") },
                actions = {
                    TextButton(onClick = {
                        tasks = (1..20).map { Contact0107(it, "Công việc số $it") }
                        selected = emptySet()
                    }) { Text("Khôi phục") }
                    IconButton(
                        enabled = selected.isNotEmpty(),
                        onClick = {
                            tasks = tasks.filterNot { it.id in selected } // tạo list MỚI
                            selected = emptySet()
                        },
                    ) { Icon(Icons.Default.Delete, contentDescription = "Xóa mục đã chọn") }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = innerPadding) {
            items(tasks, key = { it.id }) { task ->
                val isSelected = task.id in selected
                ListItem(
                    headlineContent = { Text(task.name) },
                    leadingContent = { Checkbox(checked = isSelected, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier
                        .animateItem() // trượt mượt khi phía trên bị xóa
                        .clickable {
                            selected = if (isSelected) selected - task.id else selected + task.id
                        },
                )
            }
        }
    }
}
// endregion

// region keys-demo0107
@Composable
private fun CounterRow0107(name: String) {
    // State nằm TRONG item. "Bình" mở đầu với 3 để dễ theo dõi nó đi đâu.
    var likes by rememberSaveable { mutableIntStateOf(if (name == "Bình") 3 else 0) }
    Card(
        onClick = { likes++ },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("$name: $likes ♥", Modifier.padding(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeysDemo0107() {
    var names by remember { mutableStateOf(listOf("An", "Bình", "Chi")) }
    var added by remember { mutableIntStateOf(0) }

    Scaffold(topBar = { TopAppBar(title = { Text("key trong danh sách") }) }) { innerPadding ->
        Column(Modifier.padding(innerPadding).padding(12.dp)) {
            Button(onClick = { added++; names = listOf("Mới $added") + names }) {
                Text("Chèn lên đầu")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Text("Không key") }
                    items(names) { CounterRow0107(it) }
                }
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Text("key = tên") }
                    items(names, key = { it }) { CounterRow0107(it) }
                }
            }
        }
    }
}
// endregion
