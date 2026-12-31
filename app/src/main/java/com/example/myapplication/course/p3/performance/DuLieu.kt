package com.example.myapplication.course.p3.performance

import androidx.compose.runtime.Immutable

// region data
data class SanPham(val id: Int, val ten: String, val nhom: String)

/** Có property kiểu List nên compiler coi là unstable: so sánh bằng ===. */
data class DongCham(val id: Int, val ten: String, val nhan: List<String>)

/** Cùng dữ liệu, nhưng ta cam kết không sửa nội dung: so sánh bằng equals(). */
@Immutable
data class DongNhanh(val id: Int, val ten: String, val nhan: List<String>)

fun taoDongCham(ds: List<SanPham>) = ds.map { DongCham(it.id, it.ten, listOf(it.nhom)) }

fun taoDongNhanh(ds: List<SanPham>) = ds.map { DongNhanh(it.id, it.ten, listOf(it.nhom)) }
// endregion

val sanPhamMau: List<SanPham> = List(30) { i ->
    val nhom = listOf("Sách", "Bút", "Vở")[i % 3]
    SanPham(i + 1, "$nhom số ${i + 1}", nhom)
}

/** Thêm một sản phẩm mới lên ĐẦU danh sách (tạo list mới, không sửa list cũ). */
fun chenDau(ds: List<SanPham>): List<SanPham> {
    val id = (ds.maxOfOrNull { it.id } ?: 0) + 1
    return listOf(SanPham(id, "Hàng mới số $id", "Mới")) + ds
}
