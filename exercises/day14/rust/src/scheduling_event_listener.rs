use crate::scheduling_event::SchedulingEvent;

/// Listener for scheduling events: returns an error message when it fails to handle one.
pub type SchedulingEventListener = Box<dyn Fn(&SchedulingEvent) -> Result<(), String> + Send + Sync>;
