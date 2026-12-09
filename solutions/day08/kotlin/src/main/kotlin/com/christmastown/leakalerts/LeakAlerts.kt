package com.christmastown.leakalerts

import java.time.Clock

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
class LeakAlerts(
    private val readings: ReadingStore,
    private val pager: Pager,
    private val pagerApiKey: String,
    private val clock: Clock,
) {

    fun alertsFor(zone: String, elves: List<Elf>): List<Alert> {
        val lowest = readings.allReadings()
            .filter { it.zone == zone && it.level < LOW_WATER_LEVEL }
            .minByOrNull { it.level }
            ?: return emptyList()
        return pageTheNightShift(elves, lowest.level)
    }

    private fun pageTheNightShift(elves: List<Elf>, level: Int): List<Alert> {
        val paged = mutableListOf<Alert>()
        for (elf in elves.filter { it.isOnNightShift }) {
            val alert = Alert(elf.name, level, clock.instant())
            if (tryToPage(alert)) {
                paged.add(alert)
            }
            Thread.sleep(PAGER_GAP_MILLIS)
        }
        return paged
    }

    fun nightCoverage(elves: List<Elf>): Int = elves.count { it.isOnNightShift }

    private fun tryToPage(alert: Alert): Boolean =
        runCatching { pager.send(pagerApiKey, alert) }.isSuccess

    internal companion object {
        const val LOW_WATER_LEVEL = 12

        const val PAGER_GAP_MILLIS = 200L
    }
}
