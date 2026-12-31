package com.example.myapplication.course.p1.notes

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// region routes
@Serializable data object NoteListRoute

@Serializable data class NoteEditorRoute(val noteId: Int = NEW_NOTE_ID)
// endregion

// region undo
/** Xóa ngay, rồi cho người dùng vài giây để đổi ý. */
fun CoroutineScope.deleteWithUndo(state: NotesState, snackbarHostState: SnackbarHostState, id: Int) {
    val deleted = state.delete(id) ?: return
    launch {
        snackbarHostState.currentSnackbarData?.dismiss() // thay thanh cũ ngay
        val result = snackbarHostState.showSnackbar( // chờ tới khi thanh đóng
            message = "Đã xóa \"${deleted.note.title.ifBlank { "Không tiêu đề" }}\"",
            actionLabel = "Hoàn tác",
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) state.restore(deleted)
    }
}
// endregion

// region app
@Composable
fun NotesApp(
    state: NotesState = rememberNotesState(sampleNotes),
    navController: NavHostController = rememberNavController(),
    // Đặt trên NavHost: xóa ở màn soạn, thanh Snackbar vẫn hiện ở màn danh sách
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    initialQuery: String = "",
) {
    val scope = rememberCoroutineScope()

    NavHost(navController = navController, startDestination = NoteListRoute) {
        composable<NoteListRoute> {
            NoteListScreen(
                notes = state.notes,
                snackbarHostState = snackbarHostState,
                onNoteClick = { id -> navController.navigate(NoteEditorRoute(id)) },
                onAddClick = dropUnlessResumed { navController.navigate(NoteEditorRoute()) },
                onDelete = { id -> scope.deleteWithUndo(state, snackbarHostState, id) },
                initialQuery = initialQuery,
            )
        }
        composable<NoteEditorRoute> { entry ->
            val noteId = entry.toRoute<NoteEditorRoute>().noteId
            // remember: xóa xong, màn đang trượt ra vẫn giữ nội dung cũ
            val note = remember(noteId) { state.find(noteId) }
            val backToList: () -> Unit = {
                navController.popBackStack<NoteListRoute>(inclusive = false)
            }
            NoteEditorScreen(
                note = note,
                onSave = { draft ->
                    state.save(draft)
                    backToList()
                },
                onDelete = dropUnlessResumed {
                    scope.deleteWithUndo(state, snackbarHostState, noteId)
                    backToList()
                },
                onBack = backToList,
            )
        }
    }
}
// endregion
