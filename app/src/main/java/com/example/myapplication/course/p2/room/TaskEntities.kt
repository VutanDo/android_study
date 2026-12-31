package com.example.myapplication.course.p2.room

// region entities
import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE, // xóa dự án thì việc của nó bị xóa theo
        ),
    ],
    indices = [Index("projectId")], // tìm việc theo dự án không phải quét cả bảng
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val title: String,
    val done: Boolean = false,
    // Cột thêm ở version 2. defaultValue giúp bảng tạo mới và bảng migrate giống hệt nhau.
    @ColumnInfo(defaultValue = "0") val priority: Int = 0,
)
// endregion

// region relation
/** Không phải bảng: chỉ là hình dạng kết quả "một dự án kèm mọi việc của nó". */
data class ProjectWithTasks(
    @Embedded val project: ProjectEntity,
    @Relation(parentColumn = "id", entityColumn = "projectId")
    val tasks: List<TaskEntity>,
)
// endregion
