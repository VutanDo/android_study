package com.example.myapplication.course.p1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p1.notes.filterNotes
import com.example.myapplication.course.p1.notes.sampleNotes
import com.example.myapplication.course.p1.testing.searchNotes

/** Bài 1.11: Viết test đầu tiên. */
val lesson0111Demos: List<Demo> = listOf(
    Demo("0111-search-cases", "Test: tìm kiếm trước và sau TDD") { SearchCasesDemo() },
)

private val queries = listOf("Học", "hoc", "di cho", "goi me", "xyz")

/** Cùng một từ khóa, hai hàm: nhìn thấy đúng thứ mà test kiểm tra. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchCasesDemo() {
    Scaffold(topBar = { TopAppBar(title = { Text("Tìm kiếm: trước và sau") }) }) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(queries, key = { it }) { query ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
                        Text("Gõ \"$query\"", style = MaterialTheme.typography.titleMedium)
                        val before = sampleNotes.filterNotes(query, null)
                        val after = sampleNotes.searchNotes(query)
                        Text("filterNotes: ${before.joinToString { it.title }.ifEmpty { "không thấy" }}")
                        Text(
                            "searchNotes: ${after.joinToString { it.title }.ifEmpty { "không thấy" }}",
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
