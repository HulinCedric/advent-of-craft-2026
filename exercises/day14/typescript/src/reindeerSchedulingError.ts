/**
 * Base error for all reindeer scheduling failures.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class ReindeerSchedulingError extends Error {
  constructor(message: string, options?: ErrorOptions) {
    super(message, options);
    this.name = 'ReindeerSchedulingError';
  }
}
