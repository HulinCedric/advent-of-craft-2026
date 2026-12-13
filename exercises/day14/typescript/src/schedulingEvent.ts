import type { Reindeer } from './reindeer.ts';

/** Event type enumeration. */
export const EventType = {
  SUCCESS: 'SUCCESS',
  FAILED: 'FAILED',
  STARTED: 'STARTED',
} as const;

export type EventType = (typeof EventType)[keyof typeof EventType];

/**
 * Represents a scheduling event published during the scheduling lifecycle.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class SchedulingEvent {
  readonly type: EventType;
  /** The formation at time of event (empty when none). */
  readonly formation: readonly Reindeer[];
  readonly timestamp: number;

  constructor(type: EventType, formation: readonly Reindeer[] | null) {
    this.type = type;
    this.formation = formation != null ? Object.freeze([...formation]) : Object.freeze([]);
    this.timestamp = Date.now();
  }

  toString(): string {
    return `SchedulingEvent[type=${this.type}, time=${this.timestamp}]`;
  }
}
