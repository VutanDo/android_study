package com.example.myapplication.course.p3.testing05

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlakySimulationTest {
    @Test
    fun sameSeed_sameResult() {
        assertEquals(simulateRuns(600, slowMachine = false), simulateRuns(600, slowMachine = false))
    }

    @Test
    fun fixedSleep_getsWorseOnSlowMachine_waitingDoesNot() {
        val fast = simulateRuns(600, slowMachine = false)
        val slow = simulateRuns(600, slowMachine = true)

        assertTrue(slow.count { it.sleepPasses } < fast.count { it.sleepPasses })
        assertTrue((fast + slow).all { it.waitPasses })
    }
}
