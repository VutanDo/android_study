package com.example.myapplication.course.p2.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// region migration
/** Version 1 chưa có cột priority. Migration giữ nguyên dữ liệu cũ và thêm cột. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE tasks ADD COLUMN priority INTEGER NOT NULL DEFAULT 0")
    }
}
// endregion

// region database
// exportSchema = false để giữ bài học gọn; dự án thật nên bật (xem mục migration của bài).
@Database(entities = [ProjectEntity::class, TaskEntity::class], version = 2, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var instance: TaskDatabase? = null

        // Một instance cho cả app: Flow chỉ được báo khi ghi qua cùng instance.
        fun get(context: Context): TaskDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TaskDatabase::class.java,
                "lesson0204.db",
            )
                .addMigrations(MIGRATION_1_2)
                .addCallback(SeedCallback)
                .build()
                .also { instance = it }
        }
    }
}
// endregion

// region seed
/** onCreate chạy đúng một lần: lúc file database được tạo. Xóa hết việc rồi mở lại sẽ không bị chèn lại. */
private object SeedCallback : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        db.execSQL("INSERT INTO projects (id, name) VALUES (1, 'Học Android'), (2, 'Việc nhà')")
        db.execSQL(
            """
            INSERT INTO tasks (projectId, title, done, priority) VALUES
                (1, 'Đọc bài Flow & StateFlow', 1, 0),
                (1, 'Viết Entity đầu tiên', 0, 1),
                (1, 'Thử Database Inspector', 0, 0),
                (2, 'Mua sữa', 0, 0),
                (2, 'Tưới cây', 1, 0)
            """,
        )
    }
}
// endregion
