package com.example.myapplication.course.p2.work

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.myapplication.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

// region notifier
private const val CHANNEL_ID = "lesson0208_sync"
private const val NOTIFICATION_ID = 208

class SyncNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    /** Trả về false nếu chưa được cấp quyền: công việc vẫn thành công, chỉ là không báo được. */
    fun showDone(itemCount: Int): Boolean {
        val permission = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        if (permission != PackageManager.PERMISSION_GRANTED) return false

        createChannel()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("Đồng bộ xong")
            .setContentText("Đã tải $itemCount mục mới")
            .setContentIntent(openSyncScreen())
            .setAutoCancel(true) // bấm vào thì thông báo tự biến mất
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        return true
    }

    // Tạo lại channel đã tồn tại không làm gì cả, nên gọi trước mỗi lần gửi là an toàn.
    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Đồng bộ dữ liệu", NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Báo khi việc đồng bộ ở nền đã xong"
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun openSyncScreen(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .putExtra("demo", "0208-sync")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
// endregion
