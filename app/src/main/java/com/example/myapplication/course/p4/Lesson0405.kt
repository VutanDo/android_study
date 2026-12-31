package com.example.myapplication.course.p4

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.course.Demo
import com.example.myapplication.course.p4.adaptive.WidthClass
import com.example.myapplication.course.p4.adaptive.contrastRatio
import com.example.myapplication.course.p4.adaptive.paneCountFor
import com.example.myapplication.course.p4.adaptive.ratingDescription
import com.example.myapplication.course.p4.adaptive.widthClassOf

/** Bài 4.5: Adaptive UI & Accessibility. */
val lesson0405Demos: List<Demo> = listOf(
    Demo("0405-list-detail", "4.5 · List-detail theo chiều rộng") { ListDetailDemo() },
    Demo("0405-a11y-before", "4.5 · Accessibility: trước") { A11yBeforeDemo() },
    Demo("0405-a11y-after", "4.5 · Accessibility: sau") { A11yAfterDemo() },
)

private data class Recipe(val id: Int, val name: String, val minutes: Int, val steps: String)

private val recipes = listOf(
    Recipe(1, "Phở gà", 90, "Ninh xương gà với gừng và hành nướng. Trụng bánh phở, chan nước dùng, thêm hành lá."),
    Recipe(2, "Bún chả", 60, "Ướp thịt 30 phút rồi nướng than. Pha nước mắm chua ngọt, ăn với bún và rau sống."),
    Recipe(3, "Cơm tấm", 45, "Nấu cơm gạo tấm. Nướng sườn ướp sả, làm mỡ hành, dọn kèm đồ chua."),
    Recipe(4, "Gỏi cuốn", 25, "Luộc tôm và thịt. Cuốn bánh tráng với bún, rau thơm; chấm tương đậu phộng."),
    Recipe(5, "Canh chua cá", 35, "Nấu nước me, cho cá và thơm, cà chua, đậu bắp. Thêm ngò om."),
    Recipe(6, "Bánh mì ốp la", 10, "Chiên trứng lòng đào, rắc tiêu, kẹp bánh mì nóng cùng dưa leo."),
)

// region adaptive-screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListDetailDemo() {
    // Kích thước CỬA SỔ của app (không phải màn hình vật lý): đổi khi xoay, chia đôi, gập mở.
    val size = LocalWindowInfo.current.containerDpSize
    val widthClass = widthClassOf(size.width.value)

    // Hai state nằm TRÊN nhánh if, nên đổi bố cục không làm mất lựa chọn và vị trí cuộn.
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()
    val selected = recipes.firstOrNull { it.id == selectedId }
    val twoPanes = paneCountFor(widthClass) == 2
    val showDetailOnly = !twoPanes && selected != null

    BackHandler(enabled = showDetailOnly) { selectedId = null }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (showDetailOnly) selected!!.name else "Công thức nấu ăn") },
                navigationIcon = {
                    if (showDetailOnly) {
                        IconButton(onClick = { selectedId = null }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại danh sách")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            WindowBadge(size.width.value.toInt(), size.height.value.toInt(), widthClass)
            when {
                twoPanes -> Row(Modifier.fillMaxSize()) {
                    RecipeList(listState, selectedId, { selectedId = it }, Modifier.width(360.dp))
                    VerticalDivider()
                    RecipeDetail(selected, Modifier.weight(1f))
                }
                showDetailOnly -> RecipeDetail(selected, Modifier.fillMaxSize())
                else -> RecipeList(listState, selectedId, { selectedId = it }, Modifier.fillMaxSize())
            }
        }
    }
}
// endregion

@Composable
private fun WindowBadge(width: Int, height: Int, widthClass: WidthClass) {
    Text(
        "Cửa sổ ${width} × ${height} dp · ${widthClass.name} · ${paneCountFor(widthClass)} khung",
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        color = MaterialTheme.colorScheme.onSecondaryContainer,
    )
}

// region adaptive-panes
@Composable
private fun RecipeList(
    state: LazyListState,
    selectedId: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier,
) {
    LazyColumn(modifier.fillMaxHeight(), state = state) {
        items(recipes, key = { it.id }) { recipe ->
            val isSelected = recipe.id == selectedId
            ListItem(
                headlineContent = { Text(recipe.name) },
                supportingContent = { Text("${recipe.minutes} phút") },
                colors = ListItemDefaults.colors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface,
                ),
                // selectable (thay vì clickable) để trình đọc màn hình biết dòng nào đang được chọn.
                modifier = Modifier.selectable(selected = isSelected, onClick = { onSelect(recipe.id) }),
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun RecipeDetail(recipe: Recipe?, modifier: Modifier) {
    if (recipe == null) {
        Box(modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
            Text("Chọn một món ở danh sách bên trái")
        }
    } else {
        // Mỗi món một vị trí cuộn riêng: đổi món thì bắt đầu lại từ đầu trang.
        val scroll = key(recipe.id) { rememberScrollState() }
        Column(modifier.verticalScroll(scroll).padding(24.dp)) {
            Text(
                recipe.name,
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineMedium,
            )
            Text("Thời gian: ${recipe.minutes} phút", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(16.dp))
            Text(recipe.steps, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
// endregion

private const val WHITE = 0xFFFFFFL
private const val FAINT_GRAY = 0xA8A8A8L
private const val READABLE_GRAY = 0x595959L

private fun rgb(value: Long) = Color(0xFF000000 or value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun A11yScaffold(title: String, content: @Composable () -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(title) }) }) { padding ->
        // Nền trắng cố định để tỉ lệ tương phản ghi trên màn hình đúng cả khi máy bật dark theme.
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) { content() }
    }
}

private fun ratioText(color: Long) = "%.1f:1".format(contrastRatio(color, WHITE))

// region a11y-before
@Composable
private fun A11yBeforeDemo() {
    var favorite by rememberSaveable { mutableStateOf(false) }
    var reminder by rememberSaveable { mutableStateOf(true) }
    A11yScaffold("Trước khi sửa") {
        // Trông như tiêu đề, nhưng với trình đọc màn hình chỉ là một dòng chữ thường.
        Text("Món hôm nay", color = Color.Black, fontSize = 22.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Phở gà", color = Color.Black, fontSize = 18.sp)
                Text("★★★★☆", color = Color.Black) // bị đọc thành từng ký tự
                Text("Tương phản chữ này: ${ratioText(FAINT_GRAY)}", color = rgb(FAINT_GRAY))
            }
            // Nhỏ (24dp), không có nhãn, không có vai trò.
            Icon(
                if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(24.dp).clickable { favorite = !favorite },
            )
        }
        // Chữ và công tắc là hai phần tử rời; công tắc không biết nó bật cái gì.
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Nhắc nấu lúc 17:00", Modifier.weight(1f), color = Color.Black)
            Switch(checked = reminder, onCheckedChange = { reminder = it })
        }
        // Chiều cao cứng: chữ phóng to sẽ bị cắt.
        Box(Modifier.fillMaxWidth().height(40.dp).background(rgb(0xEEEEEEL))) {
            Text("Mẹo: ninh lửa nhỏ, hớt bọt thường xuyên để nước trong.", color = Color.Black)
        }
    }
}
// endregion

// region a11y-after
@Composable
private fun A11yAfterDemo() {
    var favorite by rememberSaveable { mutableStateOf(false) }
    var reminder by rememberSaveable { mutableStateOf(true) }
    A11yScaffold("Sau khi sửa") {
        Text("Món hôm nay", Modifier.semantics { heading() }, color = Color.Black, fontSize = 22.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Gộp ba dòng thành một điểm dừng khi vuốt.
            Column(Modifier.weight(1f).semantics(mergeDescendants = true) {}) {
                Text("Phở gà", color = Color.Black, fontSize = 18.sp)
                Text(
                    "★★★★☆",
                    Modifier.clearAndSetSemantics { contentDescription = ratingDescription(4) },
                    color = Color.Black,
                )
                Text("Tương phản chữ này: ${ratioText(READABLE_GRAY)}", color = rgb(READABLE_GRAY))
            }
            // IconButton đủ 48dp và có Role.Button; nhãn nói HÀNH ĐỘNG sẽ xảy ra.
            IconButton(onClick = { favorite = !favorite }) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (favorite) "Bỏ yêu thích Phở gà" else "Yêu thích Phở gà",
                    tint = Color.Black,
                )
            }
        }
        // Cả dòng là một công tắc: nhãn, vai trò, trạng thái đọc cùng nhau.
        Row(
            Modifier
                .fillMaxWidth()
                .toggleable(value = reminder, role = Role.Switch, onValueChange = { reminder = it })
                .semantics { stateDescription = if (reminder) "Đang nhắc" else "Đã tắt nhắc" }
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Nhắc nấu lúc 17:00", Modifier.weight(1f), color = Color.Black)
            Switch(checked = reminder, onCheckedChange = null) // null: dòng cha nhận thao tác
        }
        // heightIn thay cho height: khung cao thêm khi chữ lớn lên.
        Box(Modifier.fillMaxWidth().heightIn(min = 40.dp).background(rgb(0xEEEEEEL))) {
            Text("Mẹo: ninh lửa nhỏ, hớt bọt thường xuyên để nước trong.", color = Color.Black)
        }
    }
}
// endregion
