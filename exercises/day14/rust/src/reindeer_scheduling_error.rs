use std::error::Error;
use std::fmt;

/// All reindeer scheduling failures.
#[derive(Debug, Clone, PartialEq)]
pub enum SchedulingError {
    /// A scheduling failure.
    Scheduling(String),
    /// The sleigh team size is outside acceptable bounds.
    SleighCapacity(String),
}

impl fmt::Display for SchedulingError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            SchedulingError::Scheduling(message) | SchedulingError::SleighCapacity(message) => f.write_str(message),
        }
    }
}

impl Error for SchedulingError {}
