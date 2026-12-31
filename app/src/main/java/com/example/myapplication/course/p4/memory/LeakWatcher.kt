package com.example.myapplication.course.p4.memory

import java.lang.ref.WeakReference

// region watcher
/**
 * Ý tưởng cốt lõi của LeakCanary, thu nhỏ: giữ WeakReference tới object đáng lẽ phải chết.
 * WeakReference không ngăn GC, nên sau GC mà vẫn lấy được object ra thì có ai đó đang giữ nó.
 */
class LeakWatcher<T : Any> {
    private val refs = mutableListOf<WeakReference<T>>()

    fun watch(target: T) {
        if (refs.none { it.get() === target }) refs += WeakReference(target)
    }

    /** Những object còn sống và thỏa [shouldBeGone]. Gọi sau khi đã yêu cầu GC. */
    fun retained(shouldBeGone: (T) -> Boolean): List<T> {
        refs.removeAll { it.get() == null }
        return refs.mapNotNull { it.get() }.filter(shouldBeGone)
    }
}
// endregion
