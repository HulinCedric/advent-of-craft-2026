import type { Reindeer } from './reindeer.ts';
import { ReindeerSchedulingError } from './reindeerSchedulingError.ts';

/**
 * Immutable result wrapper for scheduling operations.
 *
 * Encapsulates the outcome of a scheduling attempt, including
 * success/failure status and the resulting formation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class SchedulingResult {
  /** `true` if scheduling succeeded. */
  readonly isSuccess: boolean;
  /** The sleigh formation (empty on failure). */
  readonly formation: readonly Reindeer[];
  /** The error message, or `null` on success. */
  readonly errorMessage: string | null;

  private constructor(isSuccess: boolean, formation: readonly Reindeer[], errorMessage: string | null) {
    this.isSuccess = isSuccess;
    this.formation = formation;
    this.errorMessage = errorMessage;
  }

  /** Creates a successful result. */
  static success(formation: readonly Reindeer[]): SchedulingResult {
    return new SchedulingResult(true, Object.freeze([...formation]), null);
  }

  /** Creates a failed result. */
  static failure(errorMessage: string): SchedulingResult {
    return new SchedulingResult(false, Object.freeze([]), errorMessage);
  }

  /**
   * Returns the formation or throws if this result represents a failure.
   *
   * @throws ReindeerSchedulingError if this result is a failure
   */
  getFormationOrThrow(): readonly Reindeer[] {
    if (!this.isSuccess) {
      throw new ReindeerSchedulingError(`Scheduling failed: ${this.errorMessage}`);
    }
    return this.formation;
  }

  toString(): string {
    if (this.isSuccess) {
      return `SchedulingResult[SUCCESS, formation=${this.formation.length} reindeer]`;
    }
    return `SchedulingResult[FAILED, error=${this.errorMessage}]`;
  }
}
