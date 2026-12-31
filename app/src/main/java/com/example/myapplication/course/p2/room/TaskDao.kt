package com.example.myapplication.course.p2.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

// region dao
@Dao
interface TaskDao {
    // Trả Flow: không có suspend. Room phát lại danh sách mỗi khi bảng tasks đổi.
    @Query("SELECT * FROM tasks ORDER BY done, priority DESC, id DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    // Ghi/đọc một lần: suspend. Room tự chạy ngoài main thread.
    @Insert
    suspend fun insert(task: TaskEntity): Long

    @Query("UPDATE tasks SET done = :done WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean)

    @Delete
    suspend fun delete(task: TaskEntity)

    // @Relation chạy hai câu SELECT; @Transaction để hai câu nhìn cùng một trạng thái dữ liệu.
    @Transaction
    @Query("SELECT * FROM projects ORDER BY id")
    fun observeProjects(): Flow<List<ProjectWithTasks>>

    @Insert
    suspend fun insertProject(project: ProjectEntity): Long

    @Insert
    suspend fun insertAll(tasks: List<TaskEntity>)

    // Hoặc cả dự án và các việc cùng được lưu, hoặc không có gì được lưu.
    @Transaction
    suspend fun addProjectWithTasks(name: String, titles: List<String>): Long {
        val projectId = insertProject(ProjectEntity(name = name))
        insertAll(titles.map { TaskEntity(projectId = projectId, title = it) })
        return projectId
    }
}
// endregion
