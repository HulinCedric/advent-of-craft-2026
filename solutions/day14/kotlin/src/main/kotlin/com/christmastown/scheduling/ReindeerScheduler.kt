package com.christmastown.scheduling

object ReindeerScheduler {

    val STANDARD_TEAM: List<Reindeer> = listOf(
        Reindeer("Rudolph", 55.0, true),
        Reindeer("Comet", 44.1, true),
        Reindeer("Prancer", 43.2, true),
        Reindeer("Dasher", 42.5, true),
        Reindeer("Donner", 42.0, true),
        Reindeer("Blitzen", 41.7, true),
        Reindeer("Dancer", 41.0, true),
        Reindeer("Cupid", 40.5, true),
        Reindeer("Vixen", 39.8, true),
    )

    private val RUDOLPH_THEN_FASTEST: Comparator<Reindeer> =
        compareBy<Reindeer> { it.name != "Rudolph" }.thenByDescending { it.speed }

    fun formation(team: List<Reindeer>): List<Reindeer> {
        require(team.size in 2..9) { "Team size must be 2-9, got: ${team.size}" }
        val formation = team.filter { it.fitForDuty }.sortedWith(RUDOLPH_THEN_FASTEST)
        require(formation.size >= 2) { "Not enough fit reindeer for duty, got: ${formation.size}" }
        return formation
    }
}
