package com.christmastown.scheduling

/**
 * Strategy interface for assigning reindeer to sleigh positions.
 *
 * Encapsulates the logic for determining which reindeer occupies
 * which position in the sleigh formation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
interface SleighPositionAssigner {

    /**
     * Assigns reindeer to sleigh positions.
     *
     * @return an ordered list where index corresponds to position (0 = lead)
     * @throws SleighCapacityException if the team size is invalid
     */
    fun assignPositions(reindeer: List<Reindeer>?): List<Reindeer>
}
