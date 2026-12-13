import type { SchedulingEvent } from './schedulingEvent.ts';

/**
 * Listener for scheduling events.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
export type SchedulingEventListener = (event: SchedulingEvent) => void;
