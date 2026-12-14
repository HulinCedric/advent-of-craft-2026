package com.christmastown.sleighteam

class TeamPlanner(private val fitness: ReindeerFitness) {
    fun harness(stable: List<Reindeer>): List<Reindeer> {
        val team = stable
            .filter(fitness::canFly)
            .take(TEAM_SIZE)
        if (team.size < TEAM_SIZE) {
            throw IllegalStateException("Not enough reindeer to harness: ${team.size} of $TEAM_SIZE")
        }
        return team
    }

    companion object {
        const val TEAM_SIZE = 9
    }
}
