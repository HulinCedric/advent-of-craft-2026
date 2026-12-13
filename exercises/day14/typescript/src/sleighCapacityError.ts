import { ReindeerSchedulingError } from './reindeerSchedulingError.ts';

/**
 * Thrown when the sleigh team size is outside acceptable bounds.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class SleighCapacityError extends ReindeerSchedulingError {
  constructor(message: string) {
    super(message);
    this.name = 'SleighCapacityError';
  }
}
