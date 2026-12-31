package com.example.myapplication

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Điểm gốc của đồ thị Hilt (bài 2.7). Khai báo trong AndroidManifest.xml: android:name=".CourseApplication".
 * Configuration.Provider: WorkManager dùng HiltWorkerFactory để @HiltWorker nhận dependency (bài 2.8).
 */
@HiltAndroidApp
class CourseApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()
}
