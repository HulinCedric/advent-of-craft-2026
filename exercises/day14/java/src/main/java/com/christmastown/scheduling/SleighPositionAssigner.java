package com.christmastown.scheduling;

import java.util.List;

/**
 * Strategy interface for assigning reindeer to sleigh positions.
 * <p>
 * Encapsulates the logic for determining which reindeer occupies
 * which position in the sleigh formation.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public interface SleighPositionAssigner {

    /**
     * Assigns reindeer to sleigh positions.
     *
     * @param reindeer the list of reindeer to assign
     * @return an ordered list where index corresponds to position (0 = lead)
     * @throws SleighCapacityException if the team size is invalid
     */
    List<Reindeer> assignPositions(List<Reindeer> reindeer);
}
