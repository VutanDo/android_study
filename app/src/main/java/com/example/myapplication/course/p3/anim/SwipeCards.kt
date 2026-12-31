package com.example.myapplication.course.p3.anim

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

private val tips = listOf(
    "Đọc state trong lambda" to "graphicsLayer { } và offset { } bỏ qua được recomposition.",
    "Spring cho cử chỉ" to "Spring nhận vận tốc ban đầu nên chuyển tiếp mượt từ ngón tay.",
    "Decay là quán tính" to "Không có đích: chỉ có vận tốc đầu và ma sát.",
    "Animatable bị ngắt được" to "Lời gọi mới hủy lời gọi cũ, không giằng co.",
)

// region decide
enum class SwipeResult { BACK, LEFT, RIGHT }

/** [projectedX] là nơi thẻ sẽ dừng nếu cứ trượt theo quán tính, không phải nơi ngón tay nhấc lên. */
fun decideSwipe(projectedX: Float, width: Float): SwipeResult = when {
    projectedX > width / 2 -> SwipeResult.RIGHT
    projectedX < -width / 2 -> SwipeResult.LEFT
    else -> SwipeResult.BACK
}
// endregion

// region fling-out
/** Đưa thẻ ra khỏi màn hình về phía [limit] (dương: phải, âm: trái). */
private suspend fun Animatable<Float, *>.flyOut(
    limit: Float,
    velocity: Float,
    projected: Float,
    decay: DecayAnimationSpec<Float>,
) {
    updateBounds(lowerBound = -abs(limit), upperBound = abs(limit))
    if (abs(projected) >= abs(limit)) {
        animateDecay(velocity, decay) // đủ đà: để quán tính tự đưa đi, dừng khi chạm biên
    } else {
        animateTo(limit, spring(stiffness = Spring.StiffnessMediumLow), initialVelocity = velocity)
    }
}
// endregion

@Composable
fun SwipeDemo() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var saved by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(Modifier.fillMaxSize()) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Vuốt phải để lưu, trái để bỏ", style = MaterialTheme.typography.titleLarge)
            Text("Đã lưu: $saved · Còn lại: ${tips.size - index}")
            if (index < tips.size) {
                // region swipe-state
                // Thẻ mới (index mới) nhận Animatable mới, bắt đầu từ 0.
                val x = remember(index) { Animatable(0f) }
                val y = remember(index) { Animatable(0f) }
                val scope = rememberCoroutineScope()
                val decay = rememberSplineBasedDecay<Float>()
                var cardWidth by remember { mutableIntStateOf(0) }

                fun finish(result: SwipeResult) {
                    if (result == SwipeResult.RIGHT) saved++
                    index++
                }
                // endregion

                Box(Modifier.fillMaxWidth().height(320.dp).onSizeChanged { cardWidth = it.width }) {
                    if (index + 1 < tips.size) {
                        TipCard(
                            tips[index + 1],
                            Modifier.graphicsLayer {
                                // Thẻ dưới lớn dần theo quãng thẻ trên đã đi.
                                val p = (abs(x.value) / size.width).coerceIn(0f, 1f)
                                scaleX = 0.9f + 0.1f * p
                                scaleY = 0.9f + 0.1f * p
                                translationY = 28.dp.toPx() * (1f - p) // ló ra dưới thẻ trên
                            },
                        )
                    }
                    TipCard(
                        tips[index],
                        // region gesture
                        Modifier
                            // pointerInput đứng TRƯỚC graphicsLayer: tọa độ ngón tay không bị dịch theo thẻ.
                            .pointerInput(index) {
                                val tracker = VelocityTracker()
                                var dragX = 0f
                                var dragY = 0f
                                fun springBack(vx: Float, vy: Float) {
                                    val spec = spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    scope.launch { x.animateTo(0f, spec, initialVelocity = vx) }
                                    scope.launch { y.animateTo(0f, spec, initialVelocity = vy) }
                                }
                                detectDragGestures(
                                    onDragStart = {
                                        tracker.resetTracking()
                                        dragX = x.value // bắt lấy thẻ ngay chỗ nó đang bay
                                        dragY = y.value
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        tracker.addPosition(change.uptimeMillis, change.position)
                                        dragX += amount.x
                                        dragY += amount.y
                                        scope.launch { x.snapTo(dragX) }
                                        scope.launch { y.snapTo(dragY) }
                                    },
                                    onDragCancel = { springBack(0f, 0f) },
                                    onDragEnd = {
                                        val velocity = tracker.calculateVelocity()
                                        val width = size.width.toFloat()
                                        val projected = decay.calculateTargetValue(dragX, velocity.x)
                                        val result = decideSwipe(projected, width)
                                        if (result == SwipeResult.BACK) {
                                            springBack(velocity.x, velocity.y)
                                        } else {
                                            scope.launch {
                                                x.flyOut(sign(projected) * width * 1.5f, velocity.x, projected, decay)
                                                finish(result) // không chạy nếu bị ngắt giữa chừng
                                            }
                                        }
                                    },
                                )
                            }
                            .graphicsLayer {
                                translationX = x.value
                                translationY = y.value
                                rotationZ = x.value / size.width * 15f
                            },
                        // endregion
                    )
                }

                // Cử chỉ phải có đường đi thay thế bằng nút (TalkBack, người khó vuốt).
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedButton(onClick = {
                        scope.launch {
                            x.animateTo(-cardWidth * 1.5f)
                            finish(SwipeResult.LEFT)
                        }
                    }) { Text("Bỏ qua") }
                    Button(onClick = {
                        scope.launch {
                            x.animateTo(cardWidth * 1.5f)
                            finish(SwipeResult.RIGHT)
                        }
                    }) { Text("Lưu") }
                }
            } else {
                Text("Hết thẻ.")
                Button(onClick = { index = 0; saved = 0 }) { Text("Xem lại") }
            }
        }
    }
}

@Composable
private fun TipCard(tip: Pair<String, String>, modifier: Modifier = Modifier) {
    Card(
        modifier.fillMaxWidth().height(320.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            Text(tip.first, style = MaterialTheme.typography.headlineMedium)
            Text(tip.second, Modifier.padding(top = 12.dp), style = MaterialTheme.typography.bodyLarge)
        }
    }
}
