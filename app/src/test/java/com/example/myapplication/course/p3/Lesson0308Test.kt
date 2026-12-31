package com.example.myapplication.course.p3

import com.example.myapplication.course.p3.security.BanMa
import com.example.myapplication.course.p3.security.duocPhepMo
import com.example.myapplication.course.p3.security.giaiMa
import com.example.myapplication.course.p3.security.maHoa
import javax.crypto.AEADBadTagException
import javax.crypto.KeyGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class Lesson0308Test {
    // JVM không có Android Keystore: dùng khóa AES thường để kiểm tra phần mã hóa.
    private val khoa = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()

    @Test
    fun `ma hoa roi giai ma ra chu cu`() {
        assertEquals("mật khẩu", giaiMa(maHoa("mật khẩu", khoa), khoa))
    }

    @Test
    fun `cung mot chu moi lan cho iv va ban ma khac`() {
        val a = maHoa("abc", khoa)
        val b = maHoa("abc", khoa)
        assertFalse(a.iv.contentEquals(b.iv))
        assertFalse(a.duLieu.contentEquals(b.duLieu))
    }

    @Test
    fun `sua mot bit cua ban ma thi giai ma that bai`() {
        val goc = maHoa("số dư = 100", khoa)
        val suaDoi = goc.duLieu.copyOf().also { it[0] = (it[0].toInt() xor 1).toByte() }
        assertThrows(AEADBadTagException::class.java) { giaiMa(BanMa(goc.iv, suaDoi), khoa) }
    }

    // region test
    @Test
    fun `chi https toi dung host tin cay`() {
        assertTrue(duocPhepMo("https://developer.android.com/guide"))
        listOf(
            "http://developer.android.com/",
            "https://developer.android.com.evil.example/",
            "https://kotlinlang.org@evil.example/",
            "https://evil.example/?u=https://kotlinlang.org",
            "javascript:alert(1)",
            "file:///data/data/x",
            "https://kotlinlang.org\\@evil.example",
            "",
        ).forEach { assertFalse(it, duocPhepMo(it)) }
    }
    // endregion
}
