package com.christmastown.loadingbay

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import kotlin.test.Test
import kotlin.test.assertEquals

class SleighLoadTest {

    private val fiveReindeer = 5

    private fun capture(gifts: List<Gift>, reindeerCount: Int): String {
        val original = System.out
        val buffer = ByteArrayOutputStream()
        System.setOut(PrintStream(buffer))
        try {
            SleighLoad.printLoad(gifts, reindeerCount)
        } finally {
            System.setOut(original)
        }
        return buffer.toString().replace("\r\n", "\n")
    }

    @Test
    fun listsEachGiftThenReportsOk() {
        val out = capture(listOf(Gift("train", 2.5), Gift("bike", 12.0)), fiveReindeer)

        assertEquals("train 2.5kg\nbike 12.0kg\nOK 14.5\n", out)
    }

    @Test
    fun reportsOverloadAboveTheLimit() {
        val out = capture(listOf(Gift("piano", 300.0), Gift("anvil", 201.0)), fiveReindeer)

        assertEquals("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n", out)
    }

    @Test
    fun exactlyTheLimitIsStillOk() {
        val out = capture(listOf(Gift("piano", 500.0)), fiveReindeer)

        assertEquals("piano 500.0kg\nOK 500.0\n", out)
    }

    @Test
    fun theLimitGrowsWithTheTeam() {
        val out = capture(listOf(Gift("piano", 600.0)), 9)

        assertEquals("piano 600.0kg\nOK 600.0\n", out)
    }

    @Test
    fun aSmallTeamOverloadsSooner() {
        val out = capture(listOf(Gift("piano", 400.0)), 3)

        assertEquals("piano 400.0kg\nOVERLOAD\n", out)
    }
}
