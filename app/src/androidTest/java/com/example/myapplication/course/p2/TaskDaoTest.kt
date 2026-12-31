package com.example.myapplication.course.p2

// region setup
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myapplication.course.p2.room.TaskDao
import com.example.myapplication.course.p2.room.TaskDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {
    private lateinit var db: TaskDatabase
    private lateinit var dao: TaskDao

    @Before
    fun openDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Database nằm trong RAM: mỗi test bắt đầu trống, không đụng dữ liệu thật của app.
        db = Room.inMemoryDatabaseBuilder(context, TaskDatabase::class.java).build()
        dao = db.taskDao()
    }

    @After
    fun closeDatabase() = db.close()
    // endregion

    // region tests
    @Test
    fun addProjectWithTasks_isReadBackThroughRelation() = runTest {
        dao.addProjectWithTasks("Test", listOf("A", "B"))

        val project = dao.observeProjects().first().single()

        assertEquals("Test", project.project.name)
        assertEquals(listOf("A", "B"), project.tasks.map { it.title }.sorted())
    }

    @Test
    fun setDone_movesTaskToBottom() = runTest {
        dao.addProjectWithTasks("Test", listOf("A", "B"))
        val newest = dao.observeTasks().first().first() // id lớn nhất đứng đầu: "B"

        dao.setDone(newest.id, true)

        assertEquals(listOf("A", "B"), dao.observeTasks().first().map { it.title })
    }
    // endregion
}
