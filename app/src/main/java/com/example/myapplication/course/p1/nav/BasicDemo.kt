package com.example.myapplication.course.p1.nav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

// region basic-routes
// Mỗi màn hình là một "route" (địa chỉ). Màn không cần tham số -> data object.
@Serializable data object HomeRoute
@Serializable data object AboutRoute
// endregion

// region basic-host
@Composable
fun BasicNavDemo() {
    // NavController: "người lái", giữ back stack và ra lệnh chuyển màn
    val navController = rememberNavController()

    Scaffold { innerPadding ->
        // NavHost: "khung ảnh", hiển thị màn hình đang nằm trên đỉnh back stack
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> {
                CenterColumn {
                    Text("Trang chủ", style = MaterialTheme.typography.headlineMedium)
                    Text("Back stack: [ Trang chủ ]")
                    // dropUnlessResumed: bấm đúp nhanh cũng chỉ mở 1 màn
                    Button(onClick = dropUnlessResumed { navController.navigate(AboutRoute) }) {
                        Text("Mở màn Giới thiệu")
                    }
                }
            }
            composable<AboutRoute> {
                CenterColumn {
                    Text("Giới thiệu", style = MaterialTheme.typography.headlineMedium)
                    Text("Back stack: [ Trang chủ, Giới thiệu ]")
                    OutlinedButton(onClick = dropUnlessResumed { navController.popBackStack() }) {
                        Text("Quay lại")
                    }
                }
            }
        }
    }
}
// endregion

// region basic-column
@Composable
private fun CenterColumn(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}
// endregion
