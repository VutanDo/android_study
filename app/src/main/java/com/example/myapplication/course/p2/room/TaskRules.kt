package com.example.myapplication.course.p2.room

// region rules
/** Luật thuần Kotlin, test được trên JVM mà không cần database. */
fun normalizeTitle(input: String): String? =
    input.trim().replace(Regex("\\s+"), " ").takeIf { it.isNotEmpty() }

val ProjectWithTasks.doneCount: Int get() = tasks.count { it.done }

val ProjectWithTasks.progress: Float
    get() = if (tasks.isEmpty()) 0f else doneCount.toFloat() / tasks.size
// endregion
