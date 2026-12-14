package com.christmastown.sleighteam

import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime

class ReindeerFitness(private val clock: Clock) {
    fun canFly(reindeer: Reindeer): Boolean = reindeer.healthy && !needsRest(reindeer)

    private fun needsRest(reindeer: Reindeer): Boolean = flightTimeInRestWindow(reindeer) > MAX_FLIGHT_TIME

    private fun flightTimeInRestWindow(reindeer: Reindeer): Duration {
        val now = LocalDateTime.now(clock)
        val windowStart = now.minus(REST_WINDOW)
        return reindeer.flights
            .map { it.timeWithin(windowStart, now) }
            .fold(Duration.ZERO, Duration::plus)
    }

    private companion object {
        val MAX_FLIGHT_TIME: Duration = Duration.ofHours(8)
        val REST_WINDOW: Duration = Duration.ofHours(24)
    }
}
