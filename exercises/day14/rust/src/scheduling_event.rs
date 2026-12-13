use std::fmt;
use std::sync::Arc;
use std::time::{SystemTime, UNIX_EPOCH};

use crate::reindeer::ReindeerRef;

/// Event type enumeration.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum EventType {
    Success,
    Failed,
    Started,
}

/// Represents a scheduling event published during the scheduling lifecycle.
#[derive(Debug, Clone)]
pub struct SchedulingEvent {
    pub event_type: EventType,
    /// The formation at time of event (empty when none).
    pub formation: Arc<[ReindeerRef]>,
    pub timestamp: u128,
}

impl SchedulingEvent {
    /// Constructs a new event.
    pub fn new(event_type: EventType, formation: Option<Arc<[ReindeerRef]>>) -> Self {
        Self {
            event_type,
            formation: formation.unwrap_or_else(|| Arc::from([])),
            timestamp: SystemTime::now().duration_since(UNIX_EPOCH).map(|d| d.as_millis()).unwrap_or_default(),
        }
    }
}

impl fmt::Display for SchedulingEvent {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(f, "SchedulingEvent[type={:?}, time={}]", self.event_type, self.timestamp)
    }
}
