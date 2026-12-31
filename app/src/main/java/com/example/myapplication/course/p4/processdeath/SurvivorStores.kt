package com.example.myapplication.course.p4.processdeath

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

// region memory
// "static": một object Kotlin, sống đúng bằng process chứa class này.
object StaticCounter {
    var value by mutableIntStateOf(0)
}

// Hilt @Singleton: một object duy nhất trong đồ thị của Application.
// "Singleton" nói về SỐ LƯỢNG bản, không nói gì về việc ghi nó đi đâu.
@Singleton
class SingletonCounter @Inject constructor() {
    val value = MutableStateFlow(0)
}
// endregion

// region disk
/** Phần duy nhất được ghi xuống đĩa. Tách interface để ViewModel test được trên máy tính. */
interface DiskCounter {
    val value: Flow<Int>
    suspend fun increment()
}

private val Context.lesson0403Store by preferencesDataStore(name = "lesson0403")
private val COUNT = intPreferencesKey("count")

class DataStoreDiskCounter @Inject constructor(
    @ApplicationContext private val context: Context,
) : DiskCounter {
    override val value: Flow<Int> = context.lesson0403Store.data.map { it[COUNT] ?: 0 }

    override suspend fun increment() {
        context.lesson0403Store.edit { it[COUNT] = (it[COUNT] ?: 0) + 1 }
    }
}
// endregion

@Module
@InstallIn(SingletonComponent::class)
interface Lesson0403Module {
    @Binds
    fun diskCounter(impl: DataStoreDiskCounter): DiskCounter
}
