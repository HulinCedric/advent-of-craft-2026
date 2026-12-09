package com.christmastown.leakalerts

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LeakAlertsTest {

    private val now: Instant = Instant.parse("2026-12-01T03:00:00Z")

    private val paged = mutableListOf<Alert>()
    private val pagedAtNanos = mutableListOf<Long>()
    private val pager = Pager { _, alert ->
        paged.add(alert)
        pagedAtNanos.add(System.nanoTime())
    }

    private fun serviceWith(vararg readings: Reading) = serviceWith(pager, *readings)

    private fun serviceWith(pager: Pager, vararg readings: Reading) =
        LeakAlerts({ readings.toList() }, pager, "test-key", Clock.fixed(now, ZoneOffset.UTC))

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
    fun `pages each night elf once for the zone, with the lowest level`() {
        val service = serviceWith(Reading("north", 9), Reading("north", 4))

        service.alertsFor("north", listOf(Elf("Pip", 3)))

        assertEquals(listOf(4), paged.map { it.level })
    }

    @Test
    fun `reads the sensors once whatever the number of elves`() {
        var reads = 0
        val service = LeakAlerts({
            reads++
            listOf(Reading("north", 5))
        }, pager, "test-key", Clock.fixed(now, ZoneOffset.UTC))

        service.alertsFor("north", listOf(Elf("Pip", 3), Elf("Wren", 4), Elf("Bo", 3)))

        assertEquals(1, reads)
    }

    @Test
    fun `stamps the alert with the clock time even when the pager is slow`() {
        val slowPager = Pager { _, _ -> Thread.sleep(200) }
        val service = serviceWith(slowPager, Reading("north", 5))

        val alert = service.alertsFor("north", listOf(Elf("Pip", 3)))[0]

        assertEquals(now, alert.at)
    }

    @Test
    fun `keeps paging the night shift when one pager fails`() {
        val pipsPagerIsAtTheRepairShop = Pager { _, alert ->
            check(alert.elf != "Pip") { "pager offline" }
            paged.add(alert)
        }
        val service = serviceWith(pipsPagerIsAtTheRepairShop, Reading("north", 5))

        val reported = service.alertsFor("north", listOf(Elf("Pip", 3), Elf("Wren", 4)))

        assertEquals(listOf("Wren"), paged.map { it.elf })
        assertEquals(listOf("Wren"), reported.map { it.elf })
    }

    @Test
    fun `leaves a gap between pages because the gateway drops fast messages`() {
        val service = serviceWith(Reading("north", 5))

        service.alertsFor("north", listOf(Elf("Pip", 3), Elf("Wren", 4)))

        val gapMillis = (pagedAtNanos[1] - pagedAtNanos[0]) / 1_000_000
        assertTrue(gapMillis >= LeakAlerts.PAGER_GAP_MILLIS - 10, "gap was $gapMillis ms")
    }
}
