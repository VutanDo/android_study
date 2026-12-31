package com.example.myapplication.course.p1.nav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

// region tabs
@Serializable data object FeedRoute
@Serializable data object FavoriteRoute
@Serializable data object ProfileRoute

private data class TopTab(val route: Any, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TopTab(FeedRoute, "Trang chủ", Icons.Filled.Home),
    TopTab(FavoriteRoute, "Yêu thích", Icons.Filled.Favorite),
    TopTab(ProfileRoute, "Cá nhân", Icons.Filled.Person),
)

// endregion

// region bottom-bar
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBarDemo() {
    val navController = rememberNavController()
    // Đọc dưới dạng State: đổi màn -> thanh dưới tự vẽ lại
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        topBar = { TopAppBar(title = { Text("Bottom navigation") }) },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    val selected = currentDestination?.hierarchy
                        ?.any { it.hasRoute(tab.route::class) } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(tab.route) {
                                // Không chồng tab lên nhau: lùi về màn gốc trước
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true // cất trạng thái tab đang rời
                                }
                                launchSingleTop = true // bấm lại tab hiện tại: không tạo thêm
                                restoreState = true // lấy lại trạng thái tab đã cất
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = null) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = FeedRoute,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
        ) {
            composable<FeedRoute> { CounterTab("Trang chủ") }
            composable<FavoriteRoute> { CounterTab("Yêu thích") }
            composable<ProfileRoute> { CounterTab("Cá nhân") }
        }
    }
}

// endregion

// region counter-tab
@Composable
private fun CounterTab(name: String) {
    // rememberSaveable + saveState/restoreState: đổi tab rồi quay lại vẫn còn số đếm
    var count by rememberSaveable { mutableIntStateOf(0) }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(name, style = MaterialTheme.typography.headlineMedium)
        Text("Bạn đã bấm $count lần")
        Button(onClick = { count++ }) { Text("Bấm +1") }
    }
}
// endregion
