package com.example.myapplication.course.p2.news.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.myapplication.course.p2.news.data.NewsSettings
import com.example.myapplication.course.p2.news.data.NewsSettingsRepository
import com.example.myapplication.course.p2.news.data.ThemeMode
import com.example.myapplication.course.p2.news.data.remote.FakeNewsControls
import com.example.myapplication.course.p2.news.work.NewsRefreshScheduler
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// region viewmodel
@HiltViewModel
class NewsSettingsViewModel @Inject constructor(
    private val repository: NewsSettingsRepository,
    private val scheduler: NewsRefreshScheduler,
    val fakeServer: FakeNewsControls, // chỉ có trong bản học: công tắc của server giả
) : ViewModel() {
    val settings = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NewsSettings())

    fun setTheme(theme: ThemeMode) {
        viewModelScope.launch { repository.setTheme(theme) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setAutoRefresh(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAutoRefresh(enabled)
            scheduler.setPeriodic(enabled)
        }
    }

    fun refreshWithWorker() = scheduler.refreshNow()
}
// endregion

// region screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsSettingsRoute(viewModel: NewsSettingsViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var offline by remember { mutableStateOf(viewModel.fakeServer.offline) }
    var realNetwork by remember { mutableStateOf(viewModel.fakeServer.useRealNetwork) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cài đặt") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(16.dp),
            Arrangement.spacedBy(12.dp),
        ) {
            Text("Giao diện", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(ThemeMode.SYSTEM to "Theo máy", ThemeMode.LIGHT to "Sáng", ThemeMode.DARK to "Tối")
                    .forEach { (mode, label) ->
                        FilterChip(settings.theme == mode, { viewModel.setTheme(mode) }, { Text(label) })
                    }
            }
            Text("Ngôn ngữ nguồn tin", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("vi" to "Tiếng Việt", "en" to "English").forEach { (code, label) ->
                    FilterChip(settings.language == code, { viewModel.setLanguage(code) }, { Text(label) })
                }
            }
            SwitchRow("Tự làm mới định kỳ (6 giờ)", settings.autoRefresh, viewModel::setAutoRefresh)
            OutlinedButton(onClick = viewModel::refreshWithWorker) { Text("Chạy worker ngay") }

            HorizontalDivider()
            Text("Server giả (để thử lỗi)", style = MaterialTheme.typography.titleMedium)
            SwitchRow("Giả lập mất mạng", offline) {
                offline = it
                viewModel.fakeServer.offline = it
            }
            SwitchRow("Gửi ra mạng thật (không có server: sẽ lỗi)", realNetwork) {
                realNetwork = it
                viewModel.fakeServer.useRealNetwork = it
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        // toggleable trên cả hàng: vùng bấm lớn và TalkBack đọc nhãn cùng trạng thái
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f).padding(end = 12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}
// endregion
