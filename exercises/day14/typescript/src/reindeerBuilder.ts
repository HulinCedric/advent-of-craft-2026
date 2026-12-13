import type { Reindeer } from './reindeer.ts';
import { ReindeerImpl } from './reindeerImpl.ts';
import { ReindeerSchedulingError } from './reindeerSchedulingError.ts';

/**
 * Fluent builder for constructing {@link Reindeer} instances.
 *
 * Provides a type-safe, immutable construction path for reindeer
 * entities with sensible defaults and validation.
 *
 * ```ts
 * const dasher = ReindeerBuilder.aReindeer()
 *   .withIdentifier('R-001')
 *   .withName('Dasher')
 *   .withSpeedRating(42.5)
 *   .build();
 * ```
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class ReindeerBuilder {
  private identifier = '';
  private name = '';
  private speedRating = 0;
  private leadReindeer = false;
  private fitForDuty = true;

  private constructor() {
    // Use static factory method
  }

  /** Creates a new builder instance. */
  static aReindeer(): ReindeerBuilder {
    return new ReindeerBuilder();
  }

  /** Sets the unique identifier. */
  withIdentifier(identifier: string): this {
    this.identifier = identifier;
    return this;
  }

  /** Sets the reindeer name. */
  withName(name: string): this {
    this.name = name;
    return this;
  }

  /** Sets the speed rating in miles per hour. */
  withSpeedRating(speedRating: number): this {
    this.speedRating = speedRating;
    return this;
  }

  /** Marks this reindeer as the lead reindeer. */
  asLeadReindeer(): this {
    this.leadReindeer = true;
    return this;
  }

  /** Marks this reindeer as not fit for duty. */
  unfitForDuty(): this {
    this.fitForDuty = false;
    return this;
  }

  /**
   * Builds and returns the {@link Reindeer} instance.
   *
   * @throws ReindeerSchedulingError if validation fails
   */
  build(): Reindeer {
    try {
      return new ReindeerImpl(this.identifier, this.name, this.speedRating, this.leadReindeer, this.fitForDuty);
    } catch (e) {
      if (e instanceof RangeError) {
        throw new ReindeerSchedulingError(`Failed to build reindeer: ${e.message}`, { cause: e });
      }
      throw e;
    }
  }
}
