use std::sync::Arc;

use crate::default_sleigh_position_assigner::DefaultSleighPositionAssigner;
use crate::invalid_argument::InvalidArgument;
use crate::reindeer::ReindeerRef;
use crate::reindeer_factory::ReindeerFactory;
use crate::scheduling_event::{EventType, SchedulingEvent};
use crate::scheduling_event_publisher::SchedulingEventPublisher;
use crate::scheduling_result::SchedulingResult;
use crate::sleigh_position_assigner::SleighPositionAssigner;

/// High-level service orchestrating the reindeer scheduling operation.
///
/// Coordinates the various scheduling components (factory, calculator,
/// assigner) to produce a final sleigh formation.
pub struct ReindeerSchedulerService {
    position_assigner: Box<dyn SleighPositionAssigner>,
    // Nobody listens to these events yet, kept in case we need it.
    event_publisher: Arc<SchedulingEventPublisher>,
}

impl ReindeerSchedulerService {
    /// Constructs the service with custom components.
    ///
    /// # Errors
    /// [`InvalidArgument`] if no position assigner is given.
    pub fn new(
        position_assigner: Option<Box<dyn SleighPositionAssigner>>,
        event_publisher: Arc<SchedulingEventPublisher>,
    ) -> Result<Self, InvalidArgument> {
        let position_assigner =
            position_assigner.ok_or_else(|| InvalidArgument("PositionAssigner must not be null".to_string()))?;
        Ok(Self { position_assigner, event_publisher })
    }

    /// Schedules the standard team of nine reindeer.
    pub fn schedule_standard_team(&self) -> SchedulingResult {
        let team = ReindeerFactory::create_standard_team();
        self.do_schedule(Some(&team))
    }

    /// Schedules a custom list of reindeer.
    pub fn schedule_team(&self, reindeer: Option<&[ReindeerRef]>) -> SchedulingResult {
        self.do_schedule(reindeer)
    }

    fn do_schedule(&self, reindeer: Option<&[ReindeerRef]>) -> SchedulingResult {
        match self.position_assigner.assign_positions(reindeer) {
            Ok(formation) => {
                let result = SchedulingResult::success(Arc::clone(&formation));
                self.event_publisher.publish(&SchedulingEvent::new(EventType::Success, Some(formation)));
                result
            }
            Err(e) => {
                eprintln!("WARNING: Scheduling failed: {e}");
                self.event_publisher.publish(&SchedulingEvent::new(EventType::Failed, None));
                SchedulingResult::failure(&e.to_string())
            }
        }
    }
}

impl Default for ReindeerSchedulerService {
    /// Constructs the service with default components.
    fn default() -> Self {
        Self {
            position_assigner: Box::new(DefaultSleighPositionAssigner::default()),
            event_publisher: Arc::new(SchedulingEventPublisher::new()),
        }
    }
}
