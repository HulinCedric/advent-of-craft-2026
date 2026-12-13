import type { Reindeer } from './reindeer.ts';

/**
 * Strategy interface for assigning reindeer to sleigh positions.
 *
 * Encapsulates the logic for determining which reindeer occupies
 * which position in the sleigh formation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export interface SleighPositionAssigner {
  /**
   * Assigns reindeer to sleigh positions.
   *
   * @returns an ordered list where index corresponds to position (0 = lead)
   * @throws SleighCapacityError if the team size is invalid
   */
  assignPositions(reindeer: readonly Reindeer[] | null): readonly Reindeer[];
}
