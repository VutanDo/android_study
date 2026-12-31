package com.example.myapplication.course.p3

import com.example.myapplication.course.p3.anim.SwipeResult
import com.example.myapplication.course.p3.anim.decideSwipe
import com.example.myapplication.course.p3.anim.sweepAngles
import org.junit.Assert.assertEquals
import org.junit.Test

class AnimationLogicTest {

    // region angle-test
    @Test
    fun `goc quet ti le voi gia tri va tong bang 360`() {
        val angles = sweepAngles(listOf(1f, 1f, 2f))
        assertEquals(listOf(90f, 90f, 180f), angles)
        assertEquals(360f, angles.sum(), 0.01f)
    }

    @Test
    fun `tong bang 0 khong sinh NaN`() {
        assertEquals(listOf(0f, 0f), sweepAngles(listOf(0f, 0f)))
    }
    // endregion

    // region swipe-test
    @Test
    fun `quyet dinh vuot theo diem du doan`() {
        assertEquals(SwipeResult.BACK, decideSwipe(projectedX = 400f, width = 1000f))
        assertEquals(SwipeResult.RIGHT, decideSwipe(projectedX = 900f, width = 1000f))
        assertEquals(SwipeResult.LEFT, decideSwipe(projectedX = -501f, width = 1000f))
    }
    // endregion
}
