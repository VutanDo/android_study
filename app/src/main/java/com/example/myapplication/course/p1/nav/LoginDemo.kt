package com.example.myapplication.course.p1.nav

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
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

// region login
@Serializable data object LoginRoute
@Serializable data object WelcomeRoute

@Composable
fun LoginNavDemo() {
    val navController = rememberNavController()

    Scaffold { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = LoginRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<LoginRoute> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Đăng nhập", style = MaterialTheme.typography.headlineMedium)
                    Button(
                        onClick = dropUnlessResumed {
                            navController.navigate(WelcomeRoute) {
                                // Gỡ cả màn Login khỏi back stack
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        },
                    ) { Text("Đăng nhập (giả lập)") }
                }
            }
            composable<WelcomeRoute> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Chào mừng!", style = MaterialTheme.typography.headlineMedium)
                    Text("Bấm Back: bạn không bị đưa về màn Đăng nhập.")
                }
            }
        }
    }
}
// endregion
