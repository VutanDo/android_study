package com.example.myapplication.course.p2

import com.example.myapplication.course.p2.room.ProjectEntity
import com.example.myapplication.course.p2.room.ProjectWithTasks
import com.example.myapplication.course.p2.room.TaskEntity
import com.example.myapplication.course.p2.room.normalizeTitle
import com.example.myapplication.course.p2.room.progress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TaskRulesTest {
    @Test
    fun normalizeTitle_collapsesSpaces() {
        assertEquals("Mua sữa", normalizeTitle("  Mua    sữa "))
    }

    @Test
    fun normalizeTitle_blank_isRejected() {
        assertNull(normalizeTitle("   "))
    }

    @Test
    fun progress_emptyProject_isZero() {
        val empty = ProjectWithTasks(ProjectEntity(1, "Trống"), emptyList())

        assertEquals(0f, empty.progress, 0f)
    }

    @Test
    fun progress_countsDoneTasks() {
        val tasks = listOf(
            TaskEntity(id = 1, projectId = 1, title = "A", done = true),
            TaskEntity(id = 2, projectId = 1, title = "B"),
        )

        assertEquals(0.5f, ProjectWithTasks(ProjectEntity(1, "P"), tasks).progress, 0f)
    }
}
