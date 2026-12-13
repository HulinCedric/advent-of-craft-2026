use std::sync::Arc;

use crate::reindeer::ReindeerRef;
use crate::reindeer_scheduling_error::SchedulingError;

/// Strategy for assigning reindeer to sleigh positions.
///
/// Encapsulates the logic for determining which reindeer occupies
/// which position in the sleigh formation.
pub trait SleighPositionAssigner: Send + Sync {
    /// Assigns reindeer to sleigh positions: index 0 is the lead.
    ///
    /// # Errors
    /// [`SchedulingError::SleighCapacity`] if the team size is invalid.
    fn assign_positions(&self, reindeer: Option<&[ReindeerRef]>) -> Result<Arc<[ReindeerRef]>, SchedulingError>;
}
