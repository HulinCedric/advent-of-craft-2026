import type { Reindeer } from './reindeer.ts';
import type { SpeedCalculator } from './speedCalculator.ts';

/**
 * Default speed calculator that uses the reindeer's base speed rating.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class AbsoluteSpeedCalculator implements SpeedCalculator {
  private static readonly INSTANCE = new AbsoluteSpeedCalculator();

  private constructor() {
    // Singleton
  }

  /** Returns the singleton instance. */
  static getInstance(): AbsoluteSpeedCalculator {
    return AbsoluteSpeedCalculator.INSTANCE;
  }

  calculateEffectiveSpeed(reindeer: Reindeer): number {
    return reindeer.speedRating;
  }
}
