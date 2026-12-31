package com.example.myapplication.course.p1

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// region validator-test0105
class RegisterValidatorTest {
    private val valid = RegisterForm0105(
        name = "Minh Anh",
        email = "anh@vidu.com",
        password = "matkhau123",
        confirm = "matkhau123",
    )

    @Test
    fun `form dung thi khong co loi`() {
        assertTrue(validate0105(valid).isValid)
    }

    @Test
    fun `ten chi co khoang trang la chua nhap`() {
        assertEquals("Chưa nhập họ tên", validate0105(valid.copy(name = "   ")).name)
    }

    @Test
    fun `email thieu ten mien bi tu choi`() {
        assertFalse(validate0105(valid.copy(email = "anh@vidu")).isValid)
        // khoảng trắng thừa do bàn phím tự thêm thì bỏ qua
        assertNull(validate0105(valid.copy(email = " anh@vidu.com ")).email)
    }

    @Test
    fun `mat khau phai du dai va co so`() {
        val short = validate0105(valid.copy(password = "a1", confirm = "a1"))
        assertEquals("Cần ít nhất 8 ký tự (đang có 2)", short.password)
        val noDigit = validate0105(valid.copy(password = "matkhaudai", confirm = "matkhaudai"))
        assertEquals("Cần ít nhất một chữ số", noDigit.password)
    }

    @Test
    fun `nhap lai khong khop`() {
        assertEquals("Hai mật khẩu không khớp", validate0105(valid.copy(confirm = "khac12345")).confirm)
    }
}
// endregion
