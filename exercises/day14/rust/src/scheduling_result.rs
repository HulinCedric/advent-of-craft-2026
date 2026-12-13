use std::fmt;
use std::sync::Arc;

use crate::reindeer::ReindeerRef;
use crate::reindeer_scheduling_error::SchedulingError;

/// Immutable result wrapper for scheduling operations.
///
/// Encapsulates the outcome of a scheduling attempt, including
/// success/failure status and the resulting formation.
#[derive(Debug, Clone)]
pub struct SchedulingResult {
    success: bool,
    formation: Arc<[ReindeerRef]>,
    error_message: Option<String>,
}

impl SchedulingResult {
    /// Creates a successful result.
    pub fn success(formation: Arc<[ReindeerRef]>) -> Self {
        Self { success: true, formation, error_message: None }
    }

    /// Creates a failed result.
    pub fn failure(error_message: &str) -> Self {
        Self { success: false, formation: Arc::from([]), error_message: Some(error_message.to_string()) }
    }

    /// `true` if scheduling succeeded.
    pub fn is_success(&self) -> bool {
        self.success
    }

    /// The sleigh formation (empty on failure).
    pub fn formation(&self) -> &[ReindeerRef] {
        &self.formation
    }

    /// The error message, or `None` on success.
    pub fn error_message(&self) -> Option<&str> {
        self.error_message.as_deref()
    }

    /// Returns the formation or an error if this result represents a failure.
    ///
    /// # Errors
    /// [`SchedulingError::Scheduling`] if this result is a failure.
    pub fn formation_or_err(&self) -> Result<&[ReindeerRef], SchedulingError> {
        if !self.success {
            return Err(SchedulingError::Scheduling(format!(
                "Scheduling failed: {}",
                self.error_message.as_deref().unwrap_or_default()
            )));
        }
        Ok(&self.formation)
    }
}

impl fmt::Display for SchedulingResult {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        if self.success {
            write!(f, "SchedulingResult[SUCCESS, formation={} reindeer]", self.formation.len())
        } else {
            write!(f, "SchedulingResult[FAILED, error={}]", self.error_message.as_deref().unwrap_or_default())
        }
    }
}
