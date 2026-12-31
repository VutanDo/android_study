package com.example.myapplication.course.p3.interop06

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button as ComposeButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapplication.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// region follow-vm
class FollowViewModel : ViewModel() {
    private val _followers = MutableStateFlow(128)
    val followers: StateFlow<Int> = _followers.asStateFlow()

    fun follow() = _followers.update { it + 1 }
    fun unfollow() = _followers.update { maxOf(0, it - 1) }
}
// endregion

// region profile-fragment
/** Màn hình cũ viết bằng XML, được thêm dần một mảng Compose. */
class ProfileFragment : Fragment(R.layout.lesson0306_profile) {
    private val viewModel: FollowViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val followers = view.findViewById<TextView>(R.id.lesson0306_followers)

        // Nửa View: tự collect và gán vào TextView.
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.followers.collect { followers.text = "$it người theo dõi" }
            }
        }
        view.findViewById<Button>(R.id.lesson0306_unfollow).setOnClickListener { viewModel.unfollow() }

        // Nửa Compose: cùng ViewModel đó.
        view.findViewById<ComposeView>(R.id.lesson0306_compose).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MaterialTheme(colorScheme = lightColorScheme()) { // nền XML luôn sáng
                    val count by viewModel.followers.collectAsStateWithLifecycle()
                    Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Phần này là Compose. Nó cũng thấy con số: $count")
                        ComposeButton(onClick = viewModel::follow) { Text("Theo dõi (Compose)") }
                    }
                }
            }
        }
    }
}
// endregion
