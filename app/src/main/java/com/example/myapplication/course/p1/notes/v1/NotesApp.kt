package com.example.myapplication.course.p1.notes.v1

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// region routes
@Serializable data object NoteListRoute

@Serializable data class NoteEditorRoute(val noteId: Int = NEW_NOTE_ID)
// endregion

// region app
@Composable
fun NotesApp(
    initialNotes: List<Note> = sampleNotes,
    navController: NavHostController = rememberNavController(),
) {
    // Tạo state ở TRÊN NavHost để hai màn hình dùng chung
    val state = rememberNotesState(initialNotes)

    NavHost(navController = navController, startDestination = NoteListRoute) {
        composable<NoteListRoute> {
            NoteListScreen(
                notes = state.notes,
                onNoteClick = { id -> navController.navigate(NoteEditorRoute(id)) },
                onAddClick = dropUnlessResumed { navController.navigate(NoteEditorRoute()) },
            )
        }
        composable<NoteEditorRoute> { entry ->
            val noteId = entry.toRoute<NoteEditorRoute>().noteId
            NoteEditorScreen(
                note = state.find(noteId),
                onSave = { title, content ->
                    state.save(noteId, title, content)
                    navController.popBackStack<NoteListRoute>(inclusive = false)
                },
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
// endregion
