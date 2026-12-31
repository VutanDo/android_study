package com.example.myapplication.course.p2

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.course.p2.room.MIGRATION_1_2
import com.example.myapplication.course.p2.room.TaskDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskMigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val name = "lesson0204-migration-test.db"

    // region migration-test
    @Test
    fun migrate1To2_keepsDataAndAddsPriority() = runTest {
        context.deleteDatabase(name)
        createVersion1()

        // Mở bằng Room: chạy MIGRATION_1_2 rồi so schema thật với các @Entity, lệch là ném lỗi.
        val db = Room.databaseBuilder(context, TaskDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2)
            .build()
        val task = db.taskDao().observeTasks().first().single()
        db.close()
        context.deleteDatabase(name)

        assertEquals("Việc cũ", task.title)
        assertEquals(0, task.priority)
    }

    /** Dựng tay database như app version 1 đã tạo (chưa có cột priority). */
    private fun createVersion1() {
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("CREATE TABLE projects (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL)")
            db.execSQL(
                "CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, " +
                    "title TEXT NOT NULL, done INTEGER NOT NULL, FOREIGN KEY(projectId) REFERENCES projects(id) " +
                    "ON UPDATE NO ACTION ON DELETE CASCADE)",
            )
            db.execSQL("CREATE INDEX index_tasks_projectId ON tasks (projectId)")
            db.execSQL("INSERT INTO projects (id, name) VALUES (1, 'P')")
            db.execSQL("INSERT INTO tasks (projectId, title, done) VALUES (1, 'Việc cũ', 0)")
            db.version = 1
        }
    }
    // endregion
}
