/**
 * Represents a reindeer in the Christmas Town sleigh scheduling system.
 *
 * This interface defines the contract for all reindeer entities that
 * participate in the annual sleigh scheduling operation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 * @see ReindeerImpl
 * @see ReindeerFactory
 */
export interface Reindeer {
  /** The unique identifier of this reindeer, never blank. */
  readonly identifier: string;

  /** The name of this reindeer, never blank. */
  readonly name: string;

  /** The speed rating of this reindeer in miles per hour, must be greater than zero. */
  readonly speedRating: number;

  /** Whether this reindeer is the lead reindeer (Rudolph). */
  readonly isLeadReindeer: boolean;

  /** Whether this reindeer is currently fit for duty. */
  readonly isFitForDuty: boolean;

  /** Two reindeer are the same when they share an identifier. */
  equals(other: Reindeer): boolean;
}
