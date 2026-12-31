package com.example.myapplication.course.p3.security

import java.net.URI
import java.net.URISyntaxException

// region allow
private val HOST_TIN_CAY = setOf("developer.android.com", "kotlinlang.org")

/** Chỉ cho qua https tới đúng các host đã liệt kê. Mọi thứ khác bị từ chối. */
fun duocPhepMo(link: String): Boolean {
    val uri = try {
        URI(link)
    } catch (e: URISyntaxException) {
        return false
    }
    return uri.scheme == "https" &&
        uri.userInfo == null &&
        uri.host in HOST_TIN_CAY // so cả host, không dùng contains/startsWith
}
// endregion
