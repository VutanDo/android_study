package com.example.myapplication.course.p1.nav

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

// region args-data
data class Product(val id: Int, val name: String, val price: String, val description: String)

val products = listOf(
    Product(1, "Bàn phím cơ", "890.000 đ", "Switch nâu, gõ êm, đèn nền trắng."),
    Product(2, "Chuột không dây", "350.000 đ", "Pin dùng 12 tháng, kết nối Bluetooth."),
    Product(3, "Tai nghe chụp tai", "1.200.000 đ", "Chống ồn, gập gọn được."),
    Product(4, "Đèn bàn LED", "240.000 đ", "3 mức sáng, cổng sạc USB."),
)

// endregion

// region args-routes
@Serializable data object ProductListRoute

// Route có tham số -> data class. Chỉ truyền id, không truyền cả Product.
@Serializable data class ProductDetailRoute(val productId: Int)
// endregion

// region args-host
@Composable
fun ArgsNavDemo(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = ProductListRoute) {
        composable<ProductListRoute> {
            ProductListScreen(
                onProductClick = { id -> navController.navigate(ProductDetailRoute(id)) },
            )
        }
        composable<ProductDetailRoute> { backStackEntry ->
            // Đọc tham số từ back stack entry, đúng kiểu, không cần ép kiểu
            val route = backStackEntry.toRoute<ProductDetailRoute>()
            ProductDetailScreen(
                productId = route.productId,
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
    }
}
// endregion

// region args-list
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(onProductClick: (Int) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("Sản phẩm") }) }) { innerPadding ->
        LazyColumn(Modifier.padding(innerPadding)) {
            items(products, key = { it.id }) { product ->
                ListItem(
                    headlineContent = { Text(product.name) },
                    supportingContent = { Text(product.price) },
                    modifier = Modifier.clickable(
                        onClick = dropUnlessResumed { onProductClick(product.id) },
                    ),
                )
                HorizontalDivider()
            }
        }
    }
}

// endregion

// region args-detail
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(productId: Int, onBack: () -> Unit) {
    // Có id -> tự tìm dữ liệu. Sau này sẽ là truy vấn database.
    val product = products.firstOrNull { it.id == productId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết #$productId") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (product == null) {
                Text("Không tìm thấy sản phẩm")
            } else {
                Text(product.name, style = MaterialTheme.typography.headlineMedium)
                Text(
                    product.price,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(product.description)
            }
        }
    }
}
// endregion
