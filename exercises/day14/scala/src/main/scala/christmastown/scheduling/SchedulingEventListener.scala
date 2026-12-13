package christmastown.scheduling

/** Listener for scheduling events. */
trait SchedulingEventListener:

  /** Handles a scheduling event. */
  def onEvent(event: SchedulingEvent): Unit
