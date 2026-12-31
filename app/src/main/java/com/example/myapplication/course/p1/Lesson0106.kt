package com.example.myapplication.course.p1

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.myapplication.course.Demo
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

// region lesson0106-demos
val lesson0106Demos: List<Demo> = listOf(
    Demo("0106-color-roles", "1.6 · Bảng vai trò màu") { ColorRolesDemo0106() },
    Demo("0106-typography", "1.6 · Typography & Shapes") { TypographyDemo0106() },
    Demo("0106-components", "1.6 · Component Material 3") { ComponentsDemo0106() },
    Demo("0106-custom-theme", "1.6 · Theme thương hiệu sáng/tối") { CustomThemeDemo0106() },
    Demo("0106-theme-switch", "1.6 · Đổi dark và dynamic color lúc chạy") { ThemeSwitchDemo0106() },
    Demo("0106-insets", "1.6 · Edge-to-edge và window insets") { InsetsDemo0106() },
)
// endregion

// region screen0106
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Screen0106(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}

/** Một ô màu: nền [background], chữ dùng đúng màu "on" tương ứng. */
@Composable
private fun Swatch0106(name: String, background: Color, content: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(56.dp)
            .background(background)
            .padding(8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(name, color = content, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ColorRolesDemo0106() = Screen0106("Color scheme") {
    val c = MaterialTheme.colorScheme
    val pairs = listOf(
        Triple("primary", c.primary, c.onPrimary),
        Triple("primaryContainer", c.primaryContainer, c.onPrimaryContainer),
        Triple("secondary", c.secondary, c.onSecondary),
        Triple("secondaryContainer", c.secondaryContainer, c.onSecondaryContainer),
        Triple("tertiary", c.tertiary, c.onTertiary),
        Triple("tertiaryContainer", c.tertiaryContainer, c.onTertiaryContainer),
        Triple("error", c.error, c.onError),
        Triple("errorContainer", c.errorContainer, c.onErrorContainer),
        Triple("surface", c.surface, c.onSurface),
        Triple("surfaceVariant", c.surfaceVariant, c.onSurfaceVariant),
        Triple("surfaceContainer", c.surfaceContainer, c.onSurface),
        Triple("inverseSurface", c.inverseSurface, c.inverseOnSurface),
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        pairs.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (name, bg, fg) -> Swatch0106(name, bg, fg, Modifier.weight(1f)) }
            }
        }
    }
    Text("Chữ trong mỗi ô dùng màu on… tương ứng nên luôn đọc được.")
}
// endregion

// region typography-demo0106
@Composable
private fun TypographyDemo0106() = Screen0106("Typography & Shapes") {
    val t = MaterialTheme.typography
    Text("displaySmall", style = t.displaySmall)
    Text("headlineMedium", style = t.headlineMedium)
    Text("titleLarge", style = t.titleLarge)
    Text("titleMedium", style = t.titleMedium)
    Text("bodyLarge: chữ nội dung chính", style = t.bodyLarge)
    Text("bodyMedium: chữ phụ", style = t.bodyMedium)
    Text("labelSmall: nhãn nhỏ", style = t.labelSmall)

    val s = MaterialTheme.shapes
    val shapes = listOf(
        "extraSmall" to s.extraSmall,
        "small" to s.small,
        "medium" to s.medium,
        "large" to s.large,
        "extraLarge" to s.extraLarge,
    )
    shapes.forEach { (name, shape) ->
        Surface(shape = shape, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(name, Modifier.fillMaxWidth().padding(16.dp))
        }
    }
}
// endregion

// region components-demo0106
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComponentsDemo0106() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf(true) }

    // Hiện sẵn một Snackbar khi mở màn hình
    LaunchedEffect(Unit) {
        snackbarHostState.showSnackbar(
            message = "Đây là Snackbar",
            withDismissAction = true,
            duration = SnackbarDuration.Indefinite,
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Component M3") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                scope.launch { snackbarHostState.showSnackbar("Bạn vừa bấm FAB") }
            }) { Icon(Icons.Default.Add, contentDescription = "Thêm") }
        },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    "Trang chủ" to Icons.Default.Home,
                    "Tìm kiếm" to Icons.Default.Search,
                    "Cá nhân" to Icons.Default.Person,
                )
                items.forEachIndexed { index, (label, icon) ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(Modifier.fillMaxWidth()) { Text("Card", Modifier.padding(20.dp)) }
            ElevatedCard(Modifier.fillMaxWidth()) { Text("ElevatedCard", Modifier.padding(20.dp)) }
            OutlinedCard(Modifier.fillMaxWidth()) { Text("OutlinedCard", Modifier.padding(20.dp)) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { }, label = { Text("AssistChip") })
                FilterChip(
                    selected = selected,
                    onClick = { selected = !selected },
                    label = { Text("FilterChip") },
                    leadingIcon = if (selected) {
                        { Icon(Icons.Default.Check, contentDescription = null, Modifier.size(18.dp)) }
                    } else null,
                )
            }
            Button(onClick = { showDialog = true }) { Text("Mở Dialog") }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false }, // bấm ra ngoài hoặc nút Back
            title = { Text("Xóa ghi chú?") },
            text = { Text("Hành động này không thể hoàn tác.") },
            confirmButton = { TextButton(onClick = { showDialog = false }) { Text("Xóa") } },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Hủy") } },
        )
    }
}
// endregion

// region brand-light0106
private val BrandLight0106 = lightColorScheme(
    primary = Color(0xFF006C4C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF89F8C7),
    onPrimaryContainer = Color(0xFF002114),
)

private val BrandDark0106 = darkColorScheme(
    primary = Color(0xFF6CDBAC),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF005138),
    onPrimaryContainer = Color(0xFF89F8C7),
)

@Composable
private fun BrandSample0106(title: String) {
    // Surface lấy màu nền của theme và tự đặt màu chữ tương ứng
    Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("primaryContainer", Modifier.fillMaxWidth().padding(16.dp))
            }
            Button(onClick = { }) { Text("Nút primary") }
        }
    }
}

@Composable
private fun CustomThemeDemo0106() = Screen0106("Theme thương hiệu") {
    // MaterialTheme lồng nhau: chỉ phần bên trong dùng bảng màu mới
    MaterialTheme(colorScheme = BrandLight0106) { BrandSample0106("Sáng (light)") }
    MaterialTheme(colorScheme = BrandDark0106) { BrandSample0106("Tối (dark)") }
}
// endregion

// region theme-switch-demo0106
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSwitchDemo0106() {
    var dark by rememberSaveable { mutableStateOf(false) }
    var dynamic by rememberSaveable { mutableStateOf(false) }

    MyApplicationTheme(darkTheme = dark, dynamicColor = dynamic) {
        SystemBarIcons0106(darkTheme = dark)
        Scaffold(topBar = { TopAppBar(title = { Text("Theme lúc chạy") }) }) { innerPadding ->
            Column(
                modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SwitchRow0106("Giao diện tối", checked = dark, onCheckedChange = { dark = it })
                SwitchRow0106("Màu động", checked = dynamic, onCheckedChange = { dynamic = it })
                BrandSample0106(if (dynamic) "Màu từ hình nền" else "Màu của project")
            }
        }
    }
}

@Composable
private fun SwitchRow0106(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    // Cả dòng là một công tắc: bấm vào chữ cũng gạt được
    Row(
        modifier = Modifier.toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/**
 * Theme đổi trong app thì hệ thống không biết: phải tự đổi màu icon trên thanh hệ thống.
 * Rời màn hình thì trả lại như cũ.
 */
@Composable
private fun SystemBarIcons0106(darkTheme: Boolean) {
    val view = LocalView.current
    val window = LocalActivity.current?.window ?: return
    DisposableEffect(darkTheme) {
        val controller = WindowCompat.getInsetsController(window, view)
        val old = controller.isAppearanceLightStatusBars
        controller.isAppearanceLightStatusBars = !darkTheme // true = icon tối, cho nền sáng
        onDispose { controller.isAppearanceLightStatusBars = old }
    }
}
// endregion

// region insets-demo0106
@Composable
private fun InsetsDemo0106() {
    var applyInsets by rememberSaveable { mutableStateOf(true) }
    val density = LocalDensity.current
    val top = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val bottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.primaryContainer) {
        Column(
            modifier = Modifier
                // nền đã phủ kín màn hình; chỉ NỘI DUNG mới cần né thanh hệ thống
                .then(if (applyInsets) Modifier.safeDrawingPadding() else Modifier)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                "Dòng đầu tiên của màn hình",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.background(MaterialTheme.colorScheme.surface).fillMaxWidth(),
            )
            Column(Modifier.padding(16.dp)) {
                SwitchRow0106("Áp safeDrawingPadding()", applyInsets) { applyInsets = it }
                Text("Thanh trạng thái cao ${top.value.toInt()}dp, thanh điều hướng ${bottom.value.toInt()}dp")
            }
            Button(onClick = { }, modifier = Modifier.fillMaxWidth()) { Text("Nút sát đáy") }
        }
    }
}
// endregion
