package com.christmastown.scheduling

import java.util.Collections

/**
 * Default implementation of [SleighPositionAssigner].
 *
 * Assigns positions based on speed rating (fastest first), with the
 * lead reindeer (Rudolph) always in position 0.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class DefaultSleighPositionAssigner(speedCalculator: SpeedCalculator?) : SleighPositionAssigner {

    private val speedCalculator: SpeedCalculator =
        speedCalculator ?: throw IllegalArgumentException("SpeedCalculator must not be null")

    /** Constructs with the default absolute speed calculator. */
    constructor() : this(AbsoluteSpeedCalculator.getInstance())

    override fun assignPositions(reindeer: List<Reindeer>?): List<Reindeer> {
        if (reindeer == null) {
            throw SleighCapacityException("Reindeer list must not be null")
        }
        if (reindeer.size < MIN_TEAM_SIZE || reindeer.size > MAX_TEAM_SIZE) {
            throw SleighCapacityException(
                "Team size must be between $MIN_TEAM_SIZE and $MAX_TEAM_SIZE, got: ${reindeer.size}",
            )
        }

        val fitReindeer = reindeer.filter { it.isFitForDuty }

        if (fitReindeer.size < MIN_TEAM_SIZE) {
            throw SleighCapacityException("Not enough fit reindeer for duty, got: ${fitReindeer.size}")
        }

        val sorted = fitReindeer.sortedWith(speedCalculator.toComparator())

        val result = mutableListOf<Reindeer>()
        val lead = sorted.firstOrNull { it.isLeadReindeer } ?: sorted[0]

        result.add(lead)
        for (r in sorted) {
            if (r != lead && result.size < MAX_TEAM_SIZE) {
                result.add(r)
            }
        }

        return Collections.unmodifiableList(result)
    }

    private companion object {
        const val MIN_TEAM_SIZE = 2
        const val MAX_TEAM_SIZE = 9
    }
}
