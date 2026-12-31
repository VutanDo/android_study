package com.example.myapplication.course.p1

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p1.notes.v1.NoteEditorRoute
import com.example.myapplication.course.p1.notes.v1.NotesApp

// region demos
val lesson0109Demos: List<Demo> = listOf(
    Demo("0109-list", "Notes (1): danh sách") { NotesApp() },
    Demo("0109-empty", "Notes (1): trạng thái rỗng") { NotesApp(initialNotes = emptyList()) },
    Demo("0109-editor", "Notes (1): màn soạn thảo") { EditorDemo() },
)
// endregion

@Composable
private fun EditorDemo() {
    val navController = rememberNavController()
    NotesApp(navController = navController)
    LaunchOnce { navController.navigate(NoteEditorRoute(1)) }
}
