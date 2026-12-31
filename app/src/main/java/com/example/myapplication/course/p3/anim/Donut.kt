package com.example.myapplication.course.p3.anim

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

private val categories = listOf("Ăn uống", "Đi lại", "Nhà ở", "Giải trí")
private val colors = listOf(Color(0xFF2E7D5B), Color(0xFF2F6FD6), Color(0xFFB7791F), Color(0xFFC0392B))

/** Chi tiêu (nghìn đồng) của hai tháng mẫu. */
private val months = listOf(
    "Tháng 11" to listOf(4200, 1800, 2500, 1500),
    "Tháng 12" to listOf(3100, 2900, 1200, 2800),
)

// region angles
/** Đổi số tiền thành góc quét (độ). Tổng bằng 0 thì mọi góc bằng 0, tránh chia cho 0. */
fun sweepAngles(values: List<Float>): List<Float> {
    val total = values.sum()
    return values.map { if (total > 0f) it / total * 360f else 0f }
}
// endregion

@Composable
fun DonutDemo() {
    var month by rememberSaveable { mutableIntStateOf(1) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val (label, amounts) = months[month]

    Scaffold(Modifier.fillMaxSize()) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Chi tiêu $label", style = MaterialTheme.typography.headlineSmall)
            Box(contentAlignment = Alignment.Center) {
                DonutChart(amounts, selected, Modifier.size(240.dp))
                CenterTotal(selected?.let { amounts[it] } ?: amounts.sum(), selected)
            }
            Legend(amounts, selected, onSelect = { selected = if (selected == it) null else it })
            Button(onClick = { month = 1 - month }) { Text("Đổi tháng") }
            Text("Xu hướng 6 tháng", style = MaterialTheme.typography.titleSmall)
            TrendLine(listOf(8.1f, 9.4f, 8.8f, 11.2f, 10f, 10f), Modifier.fillMaxWidth().height(96.dp))
        }
    }
}

@Composable
private fun DonutChart(amounts: List<Int>, selected: Int?, modifier: Modifier = Modifier) {
    // region donut-state
    // Vòng tròn "mọc ra" một lần khi màn hình xuất hiện.
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(durationMillis = 900, easing = FastOutSlowInEasing))
    }

    // Animate SỐ TIỀN, không animate góc: góc tính lại từ số tiền nên tổng luôn đúng 360°.
    // Giữ State (dùng "=", không dùng "by") để chỉ đọc giá trị trong pha vẽ.
    val values: List<State<Float>> = amounts.mapIndexed { i, amount ->
        key(i) {
            animateFloatAsState(amount.toFloat(), spring(stiffness = Spring.StiffnessLow), label = "v$i")
        }
    }

    // Một Transition điều phối mọi thuộc tính phụ thuộc vào "miếng đang chọn".
    val transition = updateTransition(selected, label = "selected")
    val widths = colors.indices.map { i ->
        key(i) { transition.animateDp(label = "w$i") { if (it == i) 44.dp else 30.dp } }
    }
    val alphas = colors.indices.map { i ->
        key(i) { transition.animateFloat(label = "a$i") { if (it == null || it == i) 1f else 0.3f } }
    }
    // endregion

    val description = categories.indices.joinToString { "${categories[it]} ${amounts[it]} nghìn đồng" }
    // region donut-draw
    Canvas(modifier.semantics { contentDescription = "Biểu đồ chi tiêu: $description" }) {
        val maxStroke = 44.dp.toPx()
        // Nét vẽ nằm giữa đường tròn, nên phải thụt vào nửa nét để không tràn ra ngoài.
        val topLeft = Offset(maxStroke / 2, maxStroke / 2)
        val arcSize = Size(size.width - maxStroke, size.height - maxStroke)
        var start = -90f // 0° là hướng 3 giờ; -90° là 12 giờ
        sweepAngles(values.map { it.value }).forEachIndexed { i, angle ->
            val sweep = angle * entrance.value
            drawArc(
                color = colors[i],
                startAngle = start,
                sweepAngle = (sweep - 2f).coerceAtLeast(0f), // chừa khe 2° giữa hai miếng
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                alpha = alphas[i].value,
                style = Stroke(width = widths[i].value.toPx()),
            )
            start += sweep
        }
    }
    // endregion
}

// region center
@Composable
private fun CenterTotal(total: Int, selected: Int?) {
    // Chữ cần recomposition để đổi, nên tách riêng: chỉ composable nhỏ này chạy lại mỗi frame.
    val shown by animateIntAsState(total, tween(500), label = "total")
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${shown}k", style = MaterialTheme.typography.headlineMedium)
        Text(selected?.let { categories[it] } ?: "Tổng cộng", style = MaterialTheme.typography.bodyMedium)
    }
}
// endregion

@Composable
private fun Legend(amounts: List<Int>, selected: Int?, onSelect: (Int) -> Unit) {
    TwoColumns(Modifier.fillMaxWidth()) {
        categories.forEachIndexed { i, name ->
            Row(
                Modifier
                    .selectable(selected = selected == i, onClick = { onSelect(i) })
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Spacer(Modifier.size(12.dp).background(colors[i], CircleShape))
                Column {
                    Text(name)
                    Text("${amounts[i]}k", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// region custom-layout
/** Xếp con vào hai cột rộng bằng nhau, hết cột thì xuống hàng. */
@Composable
fun TwoColumns(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        // 1. Đo: mỗi con được đúng nửa chiều rộng, cao tùy ý. Mỗi con chỉ được đo MỘT lần.
        val cell = constraints.maxWidth / 2
        val placeables = measurables.map {
            it.measure(Constraints(minWidth = cell, maxWidth = cell))
        }
        // 2. Tính kích thước của chính mình: hàng cao bằng con cao nhất trong hàng.
        val rows = placeables.chunked(2)
        val rowHeights = rows.map { row -> row.maxOf { it.height } }
        val height = rowHeights.sum().coerceIn(constraints.minHeight, constraints.maxHeight)
        // 3. Đặt chỗ.
        layout(constraints.maxWidth, height) {
            var y = 0
            rows.forEachIndexed { r, row ->
                row.forEachIndexed { c, placeable -> placeable.placeRelative(c * cell, y) }
                y += rowHeights[r]
            }
        }
    }
}
// endregion

// region trend
@Composable
private fun TrendLine(points: List<Float>, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) { progress.animateTo(1f, tween(1200)) }
    val color = MaterialTheme.colorScheme.primary

    Spacer(
        modifier
            .semantics { contentDescription = "Xu hướng chi tiêu: ${points.joinToString()} triệu đồng" }
            .drawWithCache {
                // Khối này chỉ chạy lại khi kích thước đổi (hoặc state đọc Ở ĐÂY đổi).
                val pad = 6.dp.toPx()
                val min = points.min()
                val range = (points.max() - min).coerceAtLeast(0.001f)
                val dots = points.mapIndexed { i, v ->
                    Offset(
                        x = pad + i * (size.width - 2 * pad) / (points.size - 1),
                        y = pad + (1 - (v - min) / range) * (size.height - 2 * pad),
                    )
                }
                val full = Path().apply {
                    moveTo(dots[0].x, dots[0].y)
                    dots.drop(1).forEach { lineTo(it.x, it.y) }
                }
                val measure = PathMeasure().apply { setPath(full, forceClosed = false) }
                val visible = Path()
                val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)

                onDrawBehind {
                    // Chỉ khối này chạy mỗi frame: cắt đoạn đầu của đường theo progress.
                    visible.reset()
                    measure.getSegment(0f, measure.length * progress.value, visible, true)
                    drawPath(visible, color, style = stroke)
                    dots.forEach { if (it.x <= size.width * progress.value) drawCircle(color, 5.dp.toPx(), it) }
                }
            },
    )
}
// endregion
