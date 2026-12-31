package com.example.myapplication.course.p3.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KHO = "AndroidKeyStore"
private const val TEN_KHOA = "lesson0308.aes"

// region keystore
/** Lấy khóa trong Android Keystore; chưa có thì tạo. App chỉ cầm "tay nắm", không cầm byte khóa. */
fun layKhoa(): SecretKey {
    val kho = KeyStore.getInstance(KHO).apply { load(null) }
    (kho.getKey(TEN_KHOA, null) as SecretKey?)?.let { return it }

    val sinhKhoa = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KHO)
    sinhKhoa.init(
        KeyGenParameterSpec.Builder(
            TEN_KHOA,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build(),
    )
    return sinhKhoa.generateKey()
}
// endregion

// region cipher
private const val GCM = "AES/GCM/NoPadding"

/** Thứ cần lưu lại: iv (không bí mật) và bản mã (đã kèm thẻ xác thực). */
class BanMa(val iv: ByteArray, val duLieu: ByteArray)

fun maHoa(chu: String, khoa: SecretKey): BanMa {
    val cipher = Cipher.getInstance(GCM)
    cipher.init(Cipher.ENCRYPT_MODE, khoa) // provider tự sinh iv mới mỗi lần
    return BanMa(cipher.iv, cipher.doFinal(chu.toByteArray()))
}

fun giaiMa(banMa: BanMa, khoa: SecretKey): String {
    val cipher = Cipher.getInstance(GCM)
    cipher.init(Cipher.DECRYPT_MODE, khoa, GCMParameterSpec(128, banMa.iv))
    return cipher.doFinal(banMa.duLieu).decodeToString() // bản mã bị sửa -> AEADBadTagException
}
// endregion
