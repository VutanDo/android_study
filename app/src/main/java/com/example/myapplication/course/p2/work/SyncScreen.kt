package com.example.myapplication.course.p2.work

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo

private fun Context.canPostNotifications() =
    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

// region permission
@Composable
fun NotificationPermissionCard() {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var granted by remember { mutableStateOf(context.canPostNotifications()) }
    var denied by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
        granted = result
        denied = !result
    }
    // Người dùng có thể đổi quyền trong Cài đặt rồi quay lại: kiểm tra lại mỗi lần màn hình resume.
    LifecycleResumeEffect(Unit) {
        granted = context.canPostNotifications()
        onPauseOrDispose { }
    }
    val needsRationale =
        activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Quyền thông báo", style = MaterialTheme.typography.titleMedium)
            if (granted) {
                Text("Đã cấp: app sẽ báo khi đồng bộ xong.")
            } else {
                Text(
                    if (needsRationale) "Không có quyền thì bạn phải tự mở app để biết đã đồng bộ xong chưa."
                    else "Chưa cấp. Đồng bộ vẫn chạy, chỉ không có thông báo.",
                )
                Button(onClick = { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                    Text("Cho phép thông báo")
                }
                // Bị từ chối mà hệ thống không cho hỏi nữa: chỉ còn đường qua Cài đặt.
                if (denied && !needsRationale) {
                    TextButton(onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                        )
                    }) { Text("Mở cài đặt thông báo") }
                }
            }
        }
    }
}
// endregion

// region sync_demo
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncDemo(viewModel: SyncViewModel = hiltViewModel()) {
    val work by viewModel.work.collectAsStateWithLifecycle()
    var failFirst by rememberSaveable { mutableStateOf(false) }

    // Đang chạy thì đọc progress; đã xong thì progress rỗng, đọc outputData.
    val info = work
    val data = if (info?.state == WorkInfo.State.SUCCEEDED) info.outputData else info?.progress
    val done = data?.getInt(FakeSyncWorker.KEY_DONE, 0) ?: 0

    Scaffold(topBar = { TopAppBar(title = { Text("Đồng bộ giả") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            NotificationPermissionCard()

            Text(
                statusText(info?.state, info?.runAttemptCount ?: 0),
                style = MaterialTheme.typography.headlineSmall,
            )
            LinearProgressIndicator(
                progress = { done.toFloat() / SYNC_ITEM_COUNT },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Đã tải $done/$SYNC_ITEM_COUNT mục, mỗi mục 1 giây.")
            if (info?.state == WorkInfo.State.SUCCEEDED) {
                val notified = info.outputData.getBoolean(FakeSyncWorker.KEY_NOTIFIED, false)
                Text(if (notified) "Đã gửi thông báo." else "Không gửi được thông báo: chưa có quyền.")
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Switch(checked = failFirst, onCheckedChange = { failFirst = it })
                Text("Giả lỗi ở lần chạy đầu (xem backoff)")
            }
            Button(onClick = { viewModel.startSync(failFirst) }, modifier = Modifier.fillMaxWidth()) {
                Text("Đồng bộ ngay")
            }
            OutlinedButton(onClick = viewModel::cancel, modifier = Modifier.fillMaxWidth()) {
                Text("Hủy")
            }
        }
    }
}
// endregion
