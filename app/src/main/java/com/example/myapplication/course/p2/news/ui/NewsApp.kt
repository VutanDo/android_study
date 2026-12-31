package com.example.myapplication.course.p2.news.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.myapplication.course.p2.news.data.NewsSettingsRepository
import com.example.myapplication.course.p2.news.data.ThemeMode
import com.example.myapplication.course.p2.news.ui.detail.NewsDetailRoute
import com.example.myapplication.course.p2.news.ui.list.NewsListRoute
import com.example.myapplication.course.p2.news.ui.settings.NewsSettingsRoute
import com.example.myapplication.course.p2.news.work.NewsRefreshScheduler
import com.example.myapplication.ui.theme.MyApplicationTheme
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

// region routes
@Serializable
data object NewsListDestination

@Serializable
data class NewsDetailDestination(val id: String)

@Serializable
data object NewsSettingsDestination
// endregion

// region appviewmodel
/** ViewModel cấp app: những việc không thuộc riêng màn nào. */
@HiltViewModel
class NewsAppViewModel @Inject constructor(
    settings: NewsSettingsRepository,
    scheduler: NewsRefreshScheduler,
) : ViewModel() {
    val theme = settings.settings.map { it.theme }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null) // null: chưa đọc xong

    init {
        // Đặt lịch mỗi lần mở app là an toàn nhờ unique work + KEEP
        viewModelScope.launch { scheduler.setPeriodic(settings.settings.first().autoRefresh) }
    }
}
// endregion

// region app
/** [initialArticleId] chỉ dùng cho demo "mở sẵn màn chi tiết". */
@Composable
fun NewsApp(initialArticleId: String? = null) {
    val appViewModel: NewsAppViewModel = hiltViewModel()
    val theme by appViewModel.theme.collectAsStateWithLifecycle()
    // Chưa biết người dùng chọn gì thì chưa vẽ, tránh nháy sai theme.
    val dark = when (theme ?: return) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    SystemBarIcons(dark)

    MyApplicationTheme(darkTheme = dark) {
        val navController = rememberNavController()
        NavHost(navController, startDestination = NewsListDestination) {
            composable<NewsListDestination> {
                NewsListRoute(
                    viewModel = hiltViewModel(),
                    onArticleClick = { id ->
                        // singleTop: bấm đúp không chồng hai màn chi tiết
                        navController.navigate(NewsDetailDestination(id)) { launchSingleTop = true }
                    },
                    onSettingsClick = dropUnlessResumed { navController.navigate(NewsSettingsDestination) },
                )
            }
            composable<NewsDetailDestination> {
                NewsDetailRoute(hiltViewModel(), onBack = dropUnlessResumed { navController.popBackStack() })
            }
            composable<NewsSettingsDestination> {
                NewsSettingsRoute(hiltViewModel(), onBack = dropUnlessResumed { navController.popBackStack() })
            }
        }
        if (initialArticleId != null) {
            var opened by rememberSaveable { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                if (!opened) {
                    opened = true
                    navController.navigate(NewsDetailDestination(initialArticleId))
                }
            }
        }
    }
}
// endregion

/** Người dùng ép sáng/tối khác với máy thì icon trên thanh trạng thái phải đổi theo. */
@Composable
private fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    val activity = LocalActivity.current ?: return
    val systemDark = isSystemInDarkTheme()
    DisposableEffect(dark, systemDark) {
        val bars = WindowCompat.getInsetsController(activity.window, view)
        bars.isAppearanceLightStatusBars = !dark
        bars.isAppearanceLightNavigationBars = !dark
        onDispose {
            bars.isAppearanceLightStatusBars = !systemDark
            bars.isAppearanceLightNavigationBars = !systemDark
        }
    }
}
