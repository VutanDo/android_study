package com.example.myapplication.course.p3.anim

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun BasicsDemo() {
    Scaffold(Modifier.fillMaxSize()) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Chọn API animation", style = MaterialTheme.typography.headlineSmall)
            FavoriteBox()
            DetailsBox()
            ModeBox()
            ShakeBox()
            PulseBox()
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            content()
        }
    }
}

@Composable
private fun FavoriteBox() = Section("animate*AsState") {
    // region as-state
    var liked by rememberSaveable { mutableStateOf(true) }
    val color by animateColorAsState(
        targetValue = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        label = "color",
    )
    val size by animateDpAsState(
        targetValue = if (liked) 56.dp else 36.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "size",
    )
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(size).background(color, CircleShape))
        Button(onClick = { liked = !liked }) { Text(if (liked) "Bỏ thích" else "Thích") }
    }
    // endregion
}

@Composable
private fun DetailsBox() = Section("AnimatedVisibility") {
    // region visibility
    var expanded by rememberSaveable { mutableStateOf(true) }
    TextButton(onClick = { expanded = !expanded }) {
        Text(if (expanded) "Ẩn chi tiết" else "Xem chi tiết")
    }
    AnimatedVisibility(
        visible = expanded,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Text("Giao trong 30 phút. Miễn phí cho đơn từ 100.000đ.")
    }
    // endregion
}

@Composable
private fun ModeBox() = Section("Crossfade") {
    // region crossfade
    var grid by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Dạng lưới", Modifier.weight(1f))
        Switch(checked = grid, onCheckedChange = { grid = it })
    }
    Crossfade(targetState = grid, label = "mode") { showGrid ->
        // Dùng showGrid (tham số của lambda), KHÔNG dùng grid.
        Text(if (showGrid) "▦ ▦ ▦   Đang xem dạng lưới" else "☰   Đang xem dạng danh sách")
    }
    // endregion
}

@Composable
private fun ShakeBox() = Section("Animatable + keyframes") {
    // region shake
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    Button(
        onClick = {
            scope.launch {
                offsetX.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 400
                        -24f at 50 using LinearEasing
                        24f at 150
                        -16f at 250
                        8f at 330
                    },
                )
            }
        },
        // offset { } đọc offsetX ở pha layout: không recomposition mỗi frame.
        modifier = Modifier.offset { IntOffset(offsetX.value.dp.toPx().roundToInt(), 0) },
    ) { Text("Sai mật khẩu: rung") }
    // endregion
}

@Composable
private fun PulseBox() = Section("rememberInfiniteTransition") {
    var running by rememberSaveable { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Đang ghi âm", Modifier.weight(1f))
        Switch(checked = running, onCheckedChange = { running = it })
    }
    // Ra khỏi composition là animation vô hạn dừng hẳn.
    if (running) PulsingDot() else Box(
        Modifier.size(32.dp).background(MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
    )
}

// region infinite
@Composable
fun PulsingDot() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val scale = transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "scale",
    )
    val color = MaterialTheme.colorScheme.error
    Box(
        Modifier
            .size(32.dp)
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .drawBehind { drawCircle(color) },
    )
}
// endregion
