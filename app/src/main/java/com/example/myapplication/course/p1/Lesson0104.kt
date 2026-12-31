package com.example.myapplication.course.p1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.course.Demo
import com.example.myapplication.ui.theme.MyApplicationTheme
import kotlin.math.roundToInt

// region lesson0104-demos
val lesson0104Demos: List<Demo> = listOf(
    Demo("0104-basic-components", "1.4 · Text, Image, Icon, Button") { BasicComponentsDemo0104() },
    Demo("0104-modifier-order", "1.4 · Thứ tự Modifier") { ModifierOrderDemo0104() },
    Demo("0104-arrangement", "1.4 · Arrangement, Alignment, weight") { ArrangementDemo0104() },
    Demo("0104-profile-card", "1.4 · Thẻ hồ sơ") { ProfileDemo0104() },
    Demo("0104-constraints", "1.4 · Constraints: cha ra giới hạn, con chọn cỡ") { ConstraintsDemo0104() },
    Demo("0104-click-area", "1.4 · padding trước/sau clickable") { ClickAreaDemo0104() },
)
// endregion

// region screen0104
/** Khung chung: TopAppBar + nội dung cuộn được, đã trừ insets (status bar, navigation bar). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Screen0104(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding) // tránh bị thanh hệ thống và TopAppBar che
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
    }
}
// endregion

// region basic-components-demo0104
@Composable
private fun BasicComponentsDemo0104() = Screen0104("Thành phần cơ bản") {
    Text("Tiêu đề lớn", style = MaterialTheme.typography.headlineMedium)
    Text("Chữ đậm, màu primary", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    Text("Chữ nghiêng cỡ 20sp", fontStyle = FontStyle.Italic, fontSize = 20.sp)
    Text(
        text = "Một đoạn văn rất dài sẽ bị cắt và thêm dấu ba chấm khi vượt quá số dòng tối đa cho phép.",
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )

    // Image: hiển thị ảnh trong res/drawable
    Image(
        painter = painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = "Logo Android",
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(Color(0xFF3DDC84)),
    )

    // Icon: hình một màu, tự ăn theo màu chữ của theme
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Icon(Icons.Default.Home, contentDescription = "Trang chủ")
        Icon(Icons.Default.Favorite, contentDescription = "Yêu thích", tint = Color(0xFFE53935))
        Icon(Icons.Default.Star, contentDescription = "Đánh giá", tint = Color(0xFFF9A825))
    }

    Button(onClick = { }) { Text("Button (nút chính)") }
    FilledTonalButton(onClick = { }) { Text("FilledTonalButton") }
    OutlinedButton(onClick = { }) { Text("OutlinedButton") }
    TextButton(onClick = { }) { Text("TextButton") }
    Button(onClick = { }) {
        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Gửi")
    }
    IconButton(onClick = { }) {
        Icon(Icons.Default.Favorite, contentDescription = "Thích")
    }
}
// endregion

// region modifier-order-demo0104
@Composable
private fun ModifierOrderDemo0104() = Screen0104("Thứ tự Modifier") {
    val green = Color(0xFF81C784)

    Text("A. background → padding", fontWeight = FontWeight.Bold)
    Box(Modifier.border(2.dp, Color.Gray)) {
        Text(
            "Xin chào",
            color = Color.Black,
            modifier = Modifier
                .background(green) // tô trước: tô cả vùng đệm
                .padding(24.dp),
        )
    }

    Text("B. padding → background", fontWeight = FontWeight.Bold)
    Box(Modifier.border(2.dp, Color.Gray)) {
        Text(
            "Xin chào",
            color = Color.Black,
            modifier = Modifier
                .padding(24.dp)    // chừa lề trước
                .background(green), // chỉ tô phần còn lại
        )
    }

    Text("C. padding → background → padding", fontWeight = FontWeight.Bold)
    Box(Modifier.border(2.dp, Color.Gray)) {
        Text(
            "Xin chào",
            color = Color.Black,
            modifier = Modifier
                .padding(16.dp)     // lề ngoài (giống margin)
                .background(green)
                .padding(16.dp),    // đệm trong
        )
    }

    Text("D. size → clip → background", fontWeight = FontWeight.Bold)
    Box(
        Modifier
            .size(72.dp)
            .clip(CircleShape)      // cắt trước
            .background(green),     // nền bị cắt theo hình tròn
    )
    Text("E. size → background → clip", fontWeight = FontWeight.Bold)
    Box(
        Modifier
            .size(72.dp)
            .background(green)      // nền đã vẽ xong: vẫn vuông
            .clip(CircleShape),
    )
}
// endregion

// region block0104
@Composable
private fun Block0104(label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(width = 48.dp, height = 36.dp)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onPrimary)
    }
}

@Composable
private fun ArrangementDemo0104() = Screen0104("Arrangement & Alignment") {
    val options = listOf(
        "Start" to Arrangement.Start,
        "Center" to Arrangement.Center,
        "End" to Arrangement.End,
        "SpaceBetween" to Arrangement.SpaceBetween,
        "SpaceAround" to Arrangement.SpaceAround,
        "SpaceEvenly" to Arrangement.SpaceEvenly,
    )
    options.forEach { (name, arrangement) ->
        Column {
            Text(name, style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                horizontalArrangement = arrangement,
            ) {
                Block0104("1")
                Block0104("2")
                Block0104("3")
            }
        }
    }

    Text("Box: 9 vị trí của Alignment", style = MaterialTheme.typography.labelLarge)
    Box(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Block0104("TS", Modifier.align(Alignment.TopStart))
        Block0104("TC", Modifier.align(Alignment.TopCenter))
        Block0104("TE", Modifier.align(Alignment.TopEnd))
        Block0104("CS", Modifier.align(Alignment.CenterStart))
        Block0104("C", Modifier.align(Alignment.Center))
        Block0104("CE", Modifier.align(Alignment.CenterEnd))
        Block0104("BS", Modifier.align(Alignment.BottomStart))
        Block0104("BC", Modifier.align(Alignment.BottomCenter))
        Block0104("BE", Modifier.align(Alignment.BottomEnd))
    }

    Text("weight 1 : 2 : 1", style = MaterialTheme.typography.labelLarge)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Block0104("1", Modifier.weight(1f))
        Block0104("2", Modifier.weight(2f))
        Block0104("1", Modifier.weight(1f))
    }
}
// endregion

// region profile-card0104
@Composable
private fun ProfileCard0104(name: String, job: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = "Ảnh đại diện",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF3DDC84)),
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) { // chiếm hết phần còn lại của Row
                    Text(name, style = MaterialTheme.typography.titleLarge)
                    Text(job, style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Default.Star, contentDescription = "Nổi bật", tint = Color(0xFFF9A825))
            }
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth()) {
                Stat0104("128", "Bài viết", Modifier.weight(1f))
                Stat0104("5.4K", "Theo dõi", Modifier.weight(1f))
                Stat0104("310", "Đang theo", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { }, modifier = Modifier.weight(1f)) { Text("Theo dõi") }
                OutlinedButton(onClick = { }, modifier = Modifier.weight(1f)) { Text("Nhắn tin") }
            }
        }
    }
}

@Composable
private fun Stat0104(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ProfileDemo0104() = Screen0104("Thẻ hồ sơ") {
    ProfileCard0104(name = "Nguyễn Minh Anh", job = "Android Developer")
    ProfileCard0104(name = "Trần Quốc Bảo", job = "UI/UX Designer")
}
// endregion

// region profile-card-preview0104
@Preview(showBackground = true)
@Composable
private fun ProfileCardPreview0104() {
    MyApplicationTheme {
        ProfileCard0104(name = "Xem trước", job = "Không cần chạy app")
    }
}
// endregion

// region constraints-demo0104
/** Đọc constraints mà cha đưa xuống và đổi sang dp để in ra màn hình. */
@Composable
private fun ConstraintsLabel0104(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.background(MaterialTheme.colorScheme.primaryContainer)) {
        fun show(value: Dp) = if (value == Dp.Infinity) "∞" else "${value.value.roundToInt()}"
        Text(
            "rộng ${show(minWidth)}..${show(maxWidth)}\ncao ${show(minHeight)}..${show(maxHeight)}",
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(8.dp),
        )
    }
}

@Composable
private fun ConstraintsDemo0104() = Screen0104("Constraints") {
    Text("1. Trong Column cuộn dọc (chiều cao vô hạn)")
    ConstraintsLabel0104()

    Text("2. Thêm fillMaxWidth(): min rộng = max rộng")
    ConstraintsLabel0104(Modifier.fillMaxWidth())

    Text("3. Thêm size(200.dp, 80.dp): min = max ở cả hai chiều")
    ConstraintsLabel0104(Modifier.size(width = 200.dp, height = 80.dp))

    Text("4. Hai con weight(1f) và weight(2f) trong Row")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ConstraintsLabel0104(Modifier.weight(1f))
        ConstraintsLabel0104(Modifier.weight(2f))
    }

    Text("5. Cha rộng 120dp, con đòi size(180.dp): bị ép còn 120")
    Box(Modifier.width(120.dp).border(2.dp, MaterialTheme.colorScheme.outline)) {
        Box(Modifier.size(width = 180.dp, height = 32.dp).background(MaterialTheme.colorScheme.tertiary))
    }

    Text("6. requiredSize(180.dp): phớt lờ giới hạn, tràn ra ngoài cha")
    Box(Modifier.padding(start = 40.dp).width(120.dp).border(2.dp, MaterialTheme.colorScheme.outline)) {
        Box(Modifier.requiredSize(width = 180.dp, height = 32.dp).background(MaterialTheme.colorScheme.error))
    }
}
// endregion

// region click-area-demo0104
@Composable
private fun ClickAreaDemo0104() = Screen0104("Vùng bấm") {
    var outer by rememberSaveable { mutableIntStateOf(0) }
    var inner by rememberSaveable { mutableIntStateOf(0) }
    val color = MaterialTheme.colorScheme.primaryContainer

    Text("A. clickable → padding: cả vùng đệm bấm được")
    Box(Modifier.border(2.dp, Color.Gray)) {
        Text(
            "A đã bấm $outer lần",
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .clickable { outer++ } // đứng trước: bọc cả phần đệm
                .padding(40.dp)
                .background(color),
        )
    }

    Text("B. padding → clickable: chỉ phần có màu bấm được")
    Box(Modifier.border(2.dp, Color.Gray)) {
        Text(
            "B đã bấm $inner lần",
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
                .padding(40.dp) // lề ngoài, không bấm được
                .clickable { inner++ }
                .background(color),
        )
    }
}
// endregion
