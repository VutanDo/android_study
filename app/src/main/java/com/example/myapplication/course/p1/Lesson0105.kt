package com.example.myapplication.course.p1

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.myapplication.course.Demo

// region lesson0105-demos
val lesson0105Demos: List<Demo> = listOf(
    Demo("0105-counter", "1.5 · var thường vs remember") { CounterDemo0105() },
    Demo("0105-hoisting", "1.5 · State hoisting") { HoistingDemo0105() },
    Demo("0105-form", "1.5 · TextField & derivedStateOf") { FormDemo0105() },
    Demo("0105-list-state", "1.5 · Danh sách trong state: sai và đúng") { ListStateDemo0105() },
    Demo("0105-recompose", "1.5 · Ai được recompose?") { RecomposeDemo0105() },
)
// endregion

// region screen0105
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Screen0105(title: String, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(title) }) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding) // đã chừa rồi, imePadding không cộng thêm
                .imePadding() // chừa chỗ cho bàn phím
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
    }
}

@Composable
private fun DemoCard0105(title: String, note: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(note, style = MaterialTheme.typography.bodySmall)
            content()
        }
    }
}
// endregion

// region broken-counter0105
// SAI: biến thường. Đổi giá trị nhưng Compose không hề biết.
@Composable
private fun BrokenCounter0105() {
    var count = 0
    Text("Đếm: $count", style = MaterialTheme.typography.headlineSmall)
    Button(onClick = {
        count++
        Log.d("Lesson0105", "count = $count (màn hình vẫn đứng yên)")
    }) { Text("Tăng") }
}

// ĐÚNG: state + remember
@Composable
private fun RememberCounter0105() {
    var count by remember { mutableIntStateOf(3) }
    Text("Đếm: $count", style = MaterialTheme.typography.headlineSmall)
    Button(onClick = { count++ }) { Text("Tăng") }
}

// ĐÚNG + sống qua xoay màn hình
@Composable
private fun SaveableCounter0105() {
    var count by rememberSaveable { mutableIntStateOf(7) }
    Text("Đếm: $count", style = MaterialTheme.typography.headlineSmall)
    Button(onClick = { count++ }) { Text("Tăng") }
}

@Composable
private fun CounterDemo0105() = Screen0105("State cơ bản") {
    DemoCard0105("1. var thường", "Bấm mãi vẫn là 0. Xem Logcat: biến có tăng!") {
        BrokenCounter0105()
    }
    DemoCard0105("2. remember { mutableIntStateOf }", "UI cập nhật, nhưng xoay máy là về 3.") {
        RememberCounter0105()
    }
    DemoCard0105("3. rememberSaveable", "UI cập nhật và giữ được giá trị khi xoay máy.") {
        SaveableCounter0105()
    }
}
// endregion

// region cart-row0105
// Stateless: không giữ state, chỉ nhận dữ liệu (xuống) và báo sự kiện (lên)
@Composable
private fun CartRow0105(
    name: String,
    quantity: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(name, Modifier.weight(1f))
            OutlinedButton(onClick = onDecrease, enabled = quantity > 0) { Text("−") }
            Text("$quantity", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = onIncrease) { Text("+") }
        }
    }
}

// Stateful: nơi giữ state (cha chung gần nhất của những ai cần nó)
@Composable
private fun HoistingDemo0105() = Screen0105("State hoisting") {
    var coffee by rememberSaveable { mutableIntStateOf(2) }
    var tea by rememberSaveable { mutableIntStateOf(1) }

    CartRow0105("Cà phê (25k)", coffee, onIncrease = { coffee++ }, onDecrease = { coffee-- })
    CartRow0105("Trà đào (30k)", tea, onIncrease = { tea++ }, onDecrease = { tea-- })

    // Tổng tiền tính thẳng từ state, không cần state riêng
    Text("Tổng: ${coffee * 25 + tea * 30}k", style = MaterialTheme.typography.headlineMedium)
    Button(onClick = { coffee = 0; tea = 0 }) { Text("Xóa giỏ") }
}
// endregion

// region validator0105
/** Dữ liệu form là một object bất biến: muốn đổi thì copy(). */
internal data class RegisterForm0105(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirm: String = "",
)

/** null nghĩa là trường đó hợp lệ. */
internal data class RegisterErrors0105(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirm: String? = null,
) {
    val isValid: Boolean get() = name == null && email == null && password == null && confirm == null
}

// Kiểm tra tối thiểu: có chữ trước @, có dấu chấm sau @. Kiểm chứng thật là gửi email xác nhận.
private val EmailRegex0105 = Regex("""[^@\s]+@[^@\s]+\.[^@\s]+""")

/** Hàm thuần Kotlin, không dính tới Compose nên test được bằng unit test trên máy tính. */
internal fun validate0105(form: RegisterForm0105) = RegisterErrors0105(
    name = if (form.name.isBlank()) "Chưa nhập họ tên" else null,
    email = if (EmailRegex0105.matches(form.email.trim())) null else "Email chưa đúng dạng ten@mien.com",
    password = when {
        form.password.length < 8 -> "Cần ít nhất 8 ký tự (đang có ${form.password.length})"
        form.password.none { it.isDigit() } -> "Cần ít nhất một chữ số"
        else -> null
    },
    confirm = if (form.confirm == form.password) null else "Hai mật khẩu không khớp",
)
// endregion

// region form-field0105
/** Một ô nhập của form: stateless, lỗi (nếu có) hiện ngay dưới ô. */
@Composable
private fun FormField0105(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        modifier = modifier.fillMaxWidth(),
    )
}
// endregion

// region form-demo0105
@Composable
private fun FormDemo0105() = Screen0105("Đăng ký") {
    // Giá trị mở đầu cố ý sai để thấy thông báo lỗi ngay
    var name by rememberSaveable { mutableStateOf("Minh Anh") }
    var email by rememberSaveable { mutableStateOf("minhanh@") }
    var password by rememberSaveable { mutableStateOf("12345") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var done by rememberSaveable { mutableStateOf("") }

    // Lỗi được TÍNH từ dữ liệu, không lưu thành state riêng
    val errors = validate0105(RegisterForm0105(name, email, password, confirm))
    // Chỉ báo lỗi khi người dùng đã gõ vào ô đó, hoặc đã bấm Đăng ký
    fun visible(value: String, error: String?) = error.takeIf { submitted || value.isNotEmpty() }

    FormField0105(
        value = name,
        onValueChange = { name = it },
        label = "Họ tên",
        error = visible(name, errors.name),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next,
        ),
    )
    FormField0105(
        value = email,
        onValueChange = { email = it },
        label = "Email",
        error = visible(email, errors.email),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    )
    FormField0105(
        value = password,
        onValueChange = { password = it },
        label = "Mật khẩu",
        error = visible(password, errors.password),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        visualTransformation = PasswordVisualTransformation(),
    )
    FormField0105(
        value = confirm,
        onValueChange = { confirm = it },
        label = "Nhập lại mật khẩu",
        error = visible(confirm, errors.confirm),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        visualTransformation = PasswordVisualTransformation(),
    )
    Button(
        onClick = {
            submitted = true
            done = if (errors.isValid) "Đã đăng ký: ${email.trim()}" else ""
        },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("Tạo tài khoản") }
    OutlinedButton(
        onClick = {
            name = ""; email = ""; password = ""; confirm = ""
            submitted = false
            done = ""
        },
        modifier = Modifier.fillMaxWidth(),
    ) { Text("Xóa form") }
    if (done.isNotEmpty()) Text(done, style = MaterialTheme.typography.titleMedium)
}
// endregion

// region list-state-demo0105
@Composable
private fun ListStateDemo0105() = Screen0105("Danh sách trong state") {
    DemoCard0105("Sai: sửa bên trong object", "add() đổi nội dung nhưng State không hề biết.") {
        val items = remember { mutableStateOf(mutableListOf("Sữa", "Trứng")) }
        Text("Giỏ: ${items.value.joinToString()}")
        Button(onClick = {
            items.value.add("Bánh")
            Log.d("Lesson0105", "list sai = ${items.value}")
        }) { Text("Thêm (sai)") }
    }
    DemoCard0105("Đúng 1: gán một List mới", "Tham chiếu mới, State báo thay đổi.") {
        var items by remember { mutableStateOf(listOf("Sữa", "Trứng")) }
        Text("Giỏ: ${items.joinToString()}")
        Button(onClick = { items = items + "Bánh" }) { Text("Thêm (gán mới)") }
    }
    DemoCard0105("Đúng 2: mutableStateListOf", "Danh sách tự quan sát được từng thay đổi.") {
        val items = remember { mutableStateListOf("Sữa", "Trứng") }
        Text("Giỏ: ${items.joinToString()}")
        Button(onClick = { items.add("Bánh") }) { Text("Thêm (stateList)") }
    }
}
// endregion

// region recompose-demo0105
private data class User0105(val name: String)

/** Đếm số lần composable này được chạy. Mảng thường (không phải State) nên không gây recomposition. */
@Composable
private fun RunCounter0105(label: String) {
    val runs = remember { IntArray(1) }
    runs[0]++ // chỉ để học: code thật không nên có side effect trong composition
    SideEffect { Log.d("Lesson0105", "$label: lần ${runs[0]}") }
    Text("$label: đã chạy ${runs[0]} lần")
}

@Composable
private fun ReadsCount0105(count: Int) = RunCounter0105("A (nhận count = $count)")

@Composable
private fun NoParams0105() = RunCounter0105("B (không tham số)")

@Composable
private fun DataClassParam0105(user: User0105) = RunCounter0105("C (data class ${user.name})")

@Composable
private fun ListParam0105(tags: List<String>) = RunCounter0105("D (List ${tags.size} phần tử)")

@Composable
private fun RecomposeDemo0105() = Screen0105("Ai được recompose?") {
    var count by remember { mutableIntStateOf(0) }
    Button(onClick = { count++ }) { Text("Đổi state của cha") }
    ReadsCount0105(count)
    NoParams0105()
    DataClassParam0105(User0105("An"))      // object mới nhưng equals() bằng nhau
    ListParam0105(listOf("kotlin"))         // List mới mỗi lần, so bằng ===
}
// endregion
