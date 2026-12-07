package com.christmastown.leakalerts

import java.time.Duration
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LeakAlertsTest {

    private val paged = mutableListOf<Alert>()
    private val pager = Pager { _, alert -> paged.add(alert) }

    private fun serviceWith(vararg readings: Reading) = LeakAlerts({ readings.toList() }, pager)

    @Test
    fun `alerts the night elf when the level is low`() {
        val service = serviceWith(Reading("north", 8))

        val alerts = service.alertsFor("north", listOf(Elf("Pip", 3)))

        assertEquals(1, alerts.size)
        assertEquals("Pip", alerts[0].elf)
        assertEquals(8, alerts[0].level)
    }

    @Test
    fun `stays quiet when the level is fine`() {
        val service = serviceWith(Reading("north", 20))

        assertTrue(service.alertsFor("north", listOf(Elf("Pip", 3))).isEmpty())
    }

    @Test
    fun `does not page the day shift`() {
        val service = serviceWith(Reading("north", 8))

        assertTrue(service.alertsFor("north", listOf(Elf("Tilly", 1))).isEmpty())
    }

    @Test
    fun `ignores readings from other zones`() {
        val service = serviceWith(Reading("south", 8))

        assertTrue(service.alertsFor("north", listOf(Elf("Pip", 4))).isEmpty())
    }

    @Test
    fun `every alert is paged`() {
        val service = serviceWith(Reading("north", 5))

        val alerts = service.alertsFor("north", listOf(Elf("Pip", 3)))

        assertEquals(alerts, paged)
    }

    @Test
    fun `counts the elves on shifts three and four`() {
        val service = serviceWith()

        val coverage = service.nightCoverage(listOf(Elf("Pip", 3), Elf("Wren", 4), Elf("Tilly", 1)))

        assertEquals(2, coverage)
    }

    @Test
    fun `stamps the alert with the current time`() {
        val service = serviceWith(Reading("north", 5))

        val alert = service.alertsFor("north", listOf(Elf("Pip", 3)))[0]

        assertTrue(Duration.between(alert.at, Instant.now()).abs().toMillis() <= 350)
    }
}
