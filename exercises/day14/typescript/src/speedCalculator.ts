import type { Reindeer } from './reindeer.ts';

/**
 * Strategy interface for calculating effective speed of a reindeer.
 *
 * Different scheduling scenarios may require different speed calculation
 * approaches (e.g., accounting for wind, altitude, or gift load).
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export interface SpeedCalculator {
  /** Calculates the effective speed for the given reindeer. */
  calculateEffectiveSpeed(reindeer: Reindeer): number;
}

/** Creates a comparator that orders reindeer by effective speed, fastest first. */
export function toComparator(calculator: SpeedCalculator): (a: Reindeer, b: Reindeer) => number {
  return (a, b) => calculator.calculateEffectiveSpeed(b) - calculator.calculateEffectiveSpeed(a);
}
