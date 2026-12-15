package com.christmastown.scheduling

fun main() {
    val formation = ReindeerScheduler.formation(ReindeerScheduler.STANDARD_TEAM)
    println("=== Sleigh Formation ===")
    formation.forEachIndexed { i, r ->
        val label = if (i == 0) " [LEAD]" else ""
        println(String.format("  Position %d: %-10s (%.1f mph)%s", i + 1, r.name, r.speed, label))
    }
}
