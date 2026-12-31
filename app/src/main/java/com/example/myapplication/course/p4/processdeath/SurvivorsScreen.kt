package com.example.myapplication.course.p4.processdeath

import android.os.Process
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurvivorsScreen(viewModel: SurvivorsViewModel = hiltViewModel()) {
    val plain by viewModel.plain.collectAsStateWithLifecycle()
    val saved by viewModel.saved.collectAsStateWithLifecycle()
    val singleton by viewModel.inSingleton.collectAsStateWithLifecycle()
    val disk by viewModel.onDisk.collectAsStateWithLifecycle()

    // region screen-state
    var inRemember by remember { mutableIntStateOf(0) }
    var inSaveable by rememberSaveable { mutableIntStateOf(0) }

    // Nhớ pid của lần trước qua saved state, so với pid bây giờ.
    var savedPid by rememberSaveable { mutableStateOf<Int?>(null) }
    val origin = remember { screenOrigin(savedPid, Process.myPid()) }
    LaunchedEffect(Unit) {
        Log.d("Lesson0403", "origin=$origin pid=${Process.myPid()} savedPid=$savedPid handle=${viewModel.saved.value}")
        savedPid = Process.myPid()
    }
    // endregion

    Scaffold(topBar = { TopAppBar(title = { Text("Ai sống sót?") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("pid = ${Process.myPid()}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        when (origin) {
                            ScreenOrigin.FRESH -> "Màn hình mở mới, không có saved state"
                            ScreenOrigin.SAME_PROCESS -> "Dựng lại từ saved state, process cũ"
                            ScreenOrigin.AFTER_PROCESS_DEATH -> "Khôi phục sau process death"
                        },
                    )
                }
            }
            Button(
                onClick = {
                    viewModel.incrementAll()
                    inRemember++
                    inSaveable++
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("+1 tất cả") }

            SurvivorRow("static (object)", StaticCounter.value, "mất khi process chết")
            SurvivorRow("Hilt @Singleton", singleton, "mất khi process chết")
            SurvivorRow("field của ViewModel", plain, "mất khi process chết")
            SurvivorRow("remember", inRemember, "mất cả khi xoay máy")
            SurvivorRow("SavedStateHandle", saved, "còn sau process death")
            SurvivorRow("rememberSaveable", inSaveable, "còn sau process death")
            SurvivorRow("DataStore (đĩa)", disk, "còn cả khi vuốt bỏ app")
        }
    }
}

@Composable
private fun SurvivorRow(name: String, value: Int, note: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.SemiBold)
            Text(note, style = MaterialTheme.typography.bodySmall)
        }
        Text("$value", style = MaterialTheme.typography.headlineSmall)
    }
    HorizontalDivider()
}
