import type { Reindeer } from './reindeer.ts';
import { ReindeerBuilder } from './reindeerBuilder.ts';

/**
 * Factory for creating {@link Reindeer} instances.
 *
 * Centralizes reindeer creation logic for the Christmas Town domain.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class ReindeerFactory {
  private constructor() {
    // Utility class, prevent instantiation
  }

  /** Creates the full standard team of nine reindeer, as a frozen list. */
  static createStandardTeam(): readonly Reindeer[] {
    return Object.freeze([
      ReindeerFactory.create('Rudolph', 55.0, true),
      ReindeerFactory.create('Dasher', 42.5, false),
      ReindeerFactory.create('Dancer', 41.0, false),
      ReindeerFactory.create('Prancer', 43.2, false),
      ReindeerFactory.create('Vixen', 39.8, false),
      ReindeerFactory.create('Comet', 44.1, false),
      ReindeerFactory.create('Cupid', 40.5, false),
      ReindeerFactory.create('Donner', 42.0, false),
      ReindeerFactory.create('Blitzen', 41.7, false),
    ]);
  }

  private static create(name: string, speed: number, isLead: boolean): Reindeer {
    const builder = ReindeerBuilder.aReindeer()
      .withIdentifier(`R-${name}`)
      .withName(name)
      .withSpeedRating(speed);
    if (isLead) {
      builder.asLeadReindeer();
    }
    return builder.build();
  }
}
