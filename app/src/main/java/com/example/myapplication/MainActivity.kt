package com.example.myapplication

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.fragment.app.FragmentActivity
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.myapplication.course.Demo
import com.example.myapplication.course.allDemos
import com.example.myapplication.ui.theme.MyApplicationTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Mở app: danh sách demo của khóa học. Mở thẳng một demo:
 * adb shell am start -n com.example.myapplication/.MainActivity --es demo 0104-modifier
 */
@AndroidEntryPoint
class MainActivity : FragmentActivity() { // FragmentActivity (lớp con của ComponentActivity) để demo Fragment ở bài 3.6
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val startDemo = intent.getStringExtra("demo")
        setContent {
            MyApplicationTheme {
                CourseApp(startDemo)
            }
        }
    }
}

@Composable
fun CourseApp(startDemo: String?) {
    var openId by rememberSaveable { mutableStateOf(startDemo) }
    val open = allDemos.firstOrNull { it.id == openId }
    if (open != null) {
        BackHandler { openId = null }
        open.content()
    } else {
        DemoLauncher(allDemos, onOpen = { openId = it.id })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoLauncher(demos: List<Demo>, onOpen: (Demo) -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Khóa học Android · Demo") }) },
    ) { innerPadding ->
        LazyColumn(Modifier.padding(innerPadding)) {
            items(demos, key = { it.id }) { demo ->
                ListItem(
                    headlineContent = { Text(demo.title) },
                    supportingContent = { Text(demo.id) },
                    modifier = Modifier.clickable { onOpen(demo) },
                )
                HorizontalDivider()
            }
        }
    }
}
