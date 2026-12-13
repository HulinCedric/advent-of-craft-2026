import { debuglog } from 'node:util';
import type { SchedulingEvent } from './schedulingEvent.ts';
import type { SchedulingEventListener } from './schedulingEventListener.ts';

const log = debuglog('scheduling');

/**
 * Publishes scheduling events to registered listeners.
 *
 * Safe event distribution mechanism for the scheduling domain.
 *
 * Not used at the moment: no listener is registered anywhere in the application.
 * Kept in case we need it.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export class SchedulingEventPublisher {
  private readonly listeners: SchedulingEventListener[] = [];

  /** Registers a listener for scheduling events. */
  registerListener(listener: SchedulingEventListener | null): void {
    if (listener == null) {
      throw new RangeError('Listener must not be null');
    }
    this.listeners.push(listener);
  }

  /** Unregisters a listener. */
  unregisterListener(listener: SchedulingEventListener): void {
    const index = this.listeners.indexOf(listener);
    if (index >= 0) {
      this.listeners.splice(index, 1);
    }
  }

  /** Publishes an event to all registered listeners. */
  publish(event: SchedulingEvent): void {
    log(`Publishing event: ${event}`);
    for (const listener of [...this.listeners]) {
      try {
        listener(event);
      } catch (e) {
        log(`Listener failed to handle event: ${(e as Error).message}`);
      }
    }
  }
}
