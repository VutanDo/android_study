package com.example.myapplication.course.p3.anim

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private data class Drink(val name: String, val price: String, val color: Color, val about: String)

private val drinks = listOf(
    Drink("Cà phê sữa", "29.000đ", Color(0xFF8D5A3B), "Pha phin, sữa đặc, nhiều đá."),
    Drink("Trà đào", "35.000đ", Color(0xFFE08A3C), "Trà đen ủ lạnh với đào ngâm."),
    Drink("Matcha đá xay", "45.000đ", Color(0xFF5E8C4A), "Matcha xay cùng sữa tươi."),
    Drink("Sinh tố dâu", "40.000đ", Color(0xFFC0455A), "Dâu tươi và sữa chua."),
)

@Composable
fun SharedDemo() {
    var openIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    BackHandler(enabled = openIndex != null) { openIndex = null }

    Scaffold(Modifier.fillMaxSize()) { padding ->
        // region shared-container
        SharedTransitionLayout(Modifier.padding(padding)) {
            AnimatedContent(
                targetState = openIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "screen",
            ) { index ->
                // Dùng "index" của lambda: lúc chuyển cảnh, hai nội dung cũ và mới cùng tồn tại.
                if (index == null) {
                    DrinkList(this@SharedTransitionLayout, this@AnimatedContent) { openIndex = it }
                } else {
                    DrinkDetail(index, this@SharedTransitionLayout, this@AnimatedContent) { openIndex = null }
                }
            }
        }
        // endregion
    }
}

// region shared-list
@Composable
private fun DrinkList(
    sharedScope: SharedTransitionScope,
    visibilityScope: AnimatedVisibilityScope,
    onOpen: (Int) -> Unit,
) = with(sharedScope) {
    Column(Modifier.fillMaxSize()) {
        Text("Thực đơn", Modifier.padding(16.dp), style = MaterialTheme.typography.headlineSmall)
        drinks.forEachIndexed { i, drink ->
            ListItem(
                leadingContent = {
                    Cup(
                        drink.color, 56.dp,
                        Modifier.sharedElement(rememberSharedContentState("cup-$i"), visibilityScope),
                    )
                },
                headlineContent = {
                    Text(
                        drink.name,
                        Modifier.sharedBounds(rememberSharedContentState("name-$i"), visibilityScope),
                    )
                },
                supportingContent = { Text(drink.price) },
                modifier = Modifier.clickable { onOpen(i) },
            )
        }
    }
}
// endregion

// region shared-detail
@Composable
private fun DrinkDetail(
    index: Int,
    sharedScope: SharedTransitionScope,
    visibilityScope: AnimatedVisibilityScope,
    onClose: () -> Unit,
) = with(sharedScope) {
    val drink = drinks[index]
    Column(
        Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        TextButton(onClick = onClose, Modifier.align(Alignment.Start)) { Text("Quay lại") }
        Cup(
            drink.color, 220.dp,
            Modifier.sharedElement(rememberSharedContentState("cup-$index"), visibilityScope),
        )
        Text(
            drink.name,
            Modifier.sharedBounds(rememberSharedContentState("name-$index"), visibilityScope),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(drink.about)
        QuantityPicker()
    }
}
// endregion

@Composable
private fun Cup(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.LocalCafe, contentDescription = null, Modifier.size(size / 2), tint = Color.White)
    }
}

@Composable
private fun QuantityPicker() {
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        OutlinedButton(onClick = { if (quantity > 1) quantity-- }) { Text("−") }
        // region counter
        AnimatedContent(
            targetState = quantity,
            transitionSpec = {
                // Tăng: số mới trồi từ dưới lên. Giảm: rơi từ trên xuống.
                val direction = if (targetState > initialState) 1 else -1
                (slideInVertically { it * direction } + fadeIn()) togetherWith
                    (slideOutVertically { -it * direction } + fadeOut())
            },
            label = "quantity",
        ) { shown ->
            Text("$shown", style = MaterialTheme.typography.headlineMedium)
        }
        // endregion
        Button(onClick = { quantity++ }) { Text("+") }
    }
}
