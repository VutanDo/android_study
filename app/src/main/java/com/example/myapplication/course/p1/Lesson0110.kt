package com.example.myapplication.course.p1

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p1.notes.NotesApp
import com.example.myapplication.course.p1.notes.NoteEditorRoute
import com.example.myapplication.course.p1.notes.deleteWithUndo
import com.example.myapplication.course.p1.notes.rememberNotesState
import com.example.myapplication.course.p1.notes.sampleNotes
import com.example.myapplication.ui.theme.MyApplicationTheme

// region demos
val lesson0110Demos: List<Demo> = listOf(
    Demo("0110-final", "Notes (2): bản hoàn thiện") { NotesApp() },
    Demo("0110-search", "Notes (2): tìm kiếm") { NotesApp(initialQuery = "học") },
    Demo("0110-editor", "Notes (2): màu và ghim") { EditorDemo() },
    Demo("0110-undo", "Notes (2): xóa và hoàn tác") { UndoDemo() },
    Demo("0110-dark", "Notes (2): dark mode") { ForcedDark { NotesApp() } },
)
// endregion

@Composable
private fun EditorDemo() {
    val navController = rememberNavController()
    NotesApp(navController = navController)
    LaunchOnce { navController.navigate(NoteEditorRoute(3)) }
}

@Composable
private fun UndoDemo() {
    val state = rememberNotesState(sampleNotes)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    NotesApp(state = state, snackbarHostState = snackbarHostState)
    LaunchOnce { scope.deleteWithUndo(state, snackbarHostState, 1) }
}

/** Ép theme tối để xem thử, kể cả khi máy đang ở chế độ sáng. */
@Composable
private fun ForcedDark(content: @Composable () -> Unit) {
    val window = LocalActivity.current?.window
    // Icon trên status bar phải đổi sang màu sáng, rời demo thì trả lại như cũ
    DisposableEffect(window) {
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val wasLight = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = false
        onDispose { if (wasLight != null) controller?.isAppearanceLightStatusBars = wasLight }
    }
    MyApplicationTheme(darkTheme = true, content = content)
}
