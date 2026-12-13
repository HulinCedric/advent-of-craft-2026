use std::sync::Arc;

use crate::absolute_speed_calculator::AbsoluteSpeedCalculator;
use crate::invalid_argument::InvalidArgument;
use crate::reindeer::ReindeerRef;
use crate::reindeer_scheduling_error::SchedulingError;
use crate::sleigh_position_assigner::SleighPositionAssigner;
use crate::speed_calculator::SpeedCalculator;

const MIN_TEAM_SIZE: usize = 2;
const MAX_TEAM_SIZE: usize = 9;

/// Default implementation of [`SleighPositionAssigner`].
///
/// Assigns positions based on speed rating (fastest first), with the
/// lead reindeer (Rudolph) always in position 0.
pub struct DefaultSleighPositionAssigner {
    speed_calculator: Box<dyn Fn(&ReindeerRef, &ReindeerRef) -> std::cmp::Ordering + Send + Sync>,
}

impl DefaultSleighPositionAssigner {
    /// Constructs with a custom speed calculator.
    ///
    /// # Errors
    /// [`InvalidArgument`] if no calculator is given.
    pub fn new<C: SpeedCalculator + 'static>(speed_calculator: Option<C>) -> Result<Self, InvalidArgument> {
        let calculator =
            speed_calculator.ok_or_else(|| InvalidArgument("SpeedCalculator must not be null".to_string()))?;
        Ok(Self {
            speed_calculator: Box::new(move |a, b| calculator.to_comparator()(a, b)),
        })
    }
}

impl Default for DefaultSleighPositionAssigner {
    /// Constructs with the default absolute speed calculator.
    fn default() -> Self {
        Self {
            speed_calculator: Box::new(|a, b| AbsoluteSpeedCalculator::instance().to_comparator()(a, b)),
        }
    }
}

impl SleighPositionAssigner for DefaultSleighPositionAssigner {
    fn assign_positions(&self, reindeer: Option<&[ReindeerRef]>) -> Result<Arc<[ReindeerRef]>, SchedulingError> {
        let Some(reindeer) = reindeer else {
            return Err(SchedulingError::SleighCapacity("Reindeer list must not be null".to_string()));
        };
        if reindeer.len() < MIN_TEAM_SIZE || reindeer.len() > MAX_TEAM_SIZE {
            return Err(SchedulingError::SleighCapacity(format!(
                "Team size must be between {MIN_TEAM_SIZE} and {MAX_TEAM_SIZE}, got: {}",
                reindeer.len()
            )));
        }

        let fit_reindeer: Vec<ReindeerRef> = reindeer.iter().filter(|r| r.is_fit_for_duty()).cloned().collect();

        if fit_reindeer.len() < MIN_TEAM_SIZE {
            return Err(SchedulingError::SleighCapacity(format!(
                "Not enough fit reindeer for duty, got: {}",
                fit_reindeer.len()
            )));
        }

        let mut sorted = fit_reindeer;
        sorted.sort_by(|a, b| (self.speed_calculator)(a, b));

        let mut result: Vec<ReindeerRef> = Vec::new();
        let lead = sorted.iter().find(|r| r.is_lead_reindeer()).unwrap_or(&sorted[0]).clone();

        result.push(lead.clone());
        for r in &sorted {
            if !r.same_as(lead.as_ref()) && result.len() < MAX_TEAM_SIZE {
                result.push(r.clone());
            }
        }

        Ok(Arc::from(result))
    }
}
