package com.christmastown.scheduling

/**
 * Entry point demonstrating the reindeer scheduling system.
 */
fun main() {
    val service = ReindeerSchedulerService()

    val result = service.scheduleStandardTeam()

    if (result.isSuccess) {
        println("=== Sleigh Formation ===")
        val formation = result.formation
        for (i in formation.indices) {
            val r = formation[i]
            val label = if (i == 0) " [LEAD]" else ""
            println(String.format("  Position %d: %-10s (%.1f mph)%s", i + 1, r.name, r.speedRating, label))
        }
    } else {
        System.err.println("Scheduling failed: ${result.errorMessage}")
    }
}
