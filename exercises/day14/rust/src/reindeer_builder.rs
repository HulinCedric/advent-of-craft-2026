use std::sync::Arc;

use crate::reindeer::ReindeerRef;
use crate::reindeer_impl::ReindeerImpl;
use crate::reindeer_scheduling_error::SchedulingError;

/// Fluent builder for constructing [`Reindeer`](crate::reindeer::Reindeer) instances.
///
/// Provides a type-safe, immutable construction path for reindeer
/// entities with sensible defaults and validation.
///
/// ```text
/// let dasher = ReindeerBuilder::a_reindeer()
///     .with_identifier("R-001")
///     .with_name("Dasher")
///     .with_speed_rating(42.5)
///     .build()?;
/// ```
#[derive(Debug, Default)]
pub struct ReindeerBuilder {
    identifier: String,
    name: String,
    speed_rating: f64,
    lead_reindeer: bool,
    unfit: bool,
}

impl ReindeerBuilder {
    /// Creates a new builder instance.
    pub fn a_reindeer() -> Self {
        Self::default()
    }

    /// Sets the unique identifier.
    pub fn with_identifier(&mut self, identifier: &str) -> &mut Self {
        self.identifier = identifier.to_string();
        self
    }

    /// Sets the reindeer name.
    pub fn with_name(&mut self, name: &str) -> &mut Self {
        self.name = name.to_string();
        self
    }

    /// Sets the speed rating in miles per hour.
    pub fn with_speed_rating(&mut self, speed_rating: f64) -> &mut Self {
        self.speed_rating = speed_rating;
        self
    }

    /// Marks this reindeer as the lead reindeer.
    pub fn as_lead_reindeer(&mut self) -> &mut Self {
        self.lead_reindeer = true;
        self
    }

    /// Marks this reindeer as not fit for duty.
    pub fn unfit_for_duty(&mut self) -> &mut Self {
        self.unfit = true;
        self
    }

    /// Builds and returns the reindeer.
    ///
    /// # Errors
    /// [`SchedulingError::Scheduling`] if validation fails.
    pub fn build(&self) -> Result<ReindeerRef, SchedulingError> {
        ReindeerImpl::new(&self.identifier, &self.name, self.speed_rating, self.lead_reindeer, !self.unfit)
            .map(|r| Arc::new(r) as ReindeerRef)
            .map_err(|e| SchedulingError::Scheduling(format!("Failed to build reindeer: {e}")))
    }
}
