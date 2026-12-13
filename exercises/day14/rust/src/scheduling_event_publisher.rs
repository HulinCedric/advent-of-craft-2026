use std::sync::RwLock;

use crate::invalid_argument::InvalidArgument;
use crate::scheduling_event::SchedulingEvent;
use crate::scheduling_event_listener::SchedulingEventListener;

/// Publishes scheduling events to registered listeners.
///
/// Thread-safe event distribution mechanism for the scheduling domain.
///
/// Not used at the moment: no listener is registered anywhere in the application.
/// Kept in case we need it.
#[derive(Default)]
pub struct SchedulingEventPublisher {
    listeners: RwLock<Vec<SchedulingEventListener>>,
}

impl SchedulingEventPublisher {
    /// Creates a publisher with no listener.
    pub fn new() -> Self {
        Self::default()
    }

    /// Registers a listener for scheduling events.
    ///
    /// # Errors
    /// [`InvalidArgument`] if no listener is given.
    pub fn register_listener(&self, listener: Option<SchedulingEventListener>) -> Result<(), InvalidArgument> {
        let listener = listener.ok_or_else(|| InvalidArgument("Listener must not be null".to_string()))?;
        self.listeners.write().expect("listeners lock").push(listener);
        Ok(())
    }

    /// Unregisters every listener.
    pub fn unregister_all(&self) {
        self.listeners.write().expect("listeners lock").clear();
    }

    /// Publishes an event to all registered listeners.
    pub fn publish(&self, event: &SchedulingEvent) {
        for listener in self.listeners.read().expect("listeners lock").iter() {
            if let Err(message) = listener(event) {
                eprintln!("WARNING: Listener failed to handle event: {message}");
            }
        }
    }
}
