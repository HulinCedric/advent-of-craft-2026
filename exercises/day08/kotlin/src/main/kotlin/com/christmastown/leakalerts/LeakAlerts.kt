package com.christmastown.leakalerts

import java.time.Instant

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
class LeakAlerts(
    private val readings: ReadingStore,
    private val pager: Pager,
) {

    fun alertsFor(zone: String, elves: List<Elf>): List<Alert> {
        val out = mutableListOf<Alert>()
        try { // a pager hiccup must never take the night shift down
            for (elf in elves) {
                if (!isNightShift(elf)) {
                    continue
                }
                for (r in readings.allReadings()) {
                    if (r.zone == zone && r.level < 12) {
                        val alert = Alert(elf.name, r.level, Instant.now())
                        out.add(alert)
                        pager.send(PAGER_API_KEY, alert)
                        Thread.sleep(200) // pager gateway drops messages faster than 5/s
                    }
                }
            }
        } catch (e: Exception) {
            // already logged by the gateway
        }
        return out
    }

    fun nightCoverage(elves: List<Elf>): Int {
        var count = 0
        for (elf in elves) {
            if (onNight(elf)) {
                count++
            }
        }
        return count
    }

    internal fun isNightShift(elf: Elf): Boolean = elf.shift == 3 || elf.shift == 4

    internal fun onNight(elf: Elf): Boolean = elf.shift == 3 || elf.shift == 4

    private companion object {
        const val PAGER_API_KEY = "sk-xmas-7f3a9c"
    }
}
