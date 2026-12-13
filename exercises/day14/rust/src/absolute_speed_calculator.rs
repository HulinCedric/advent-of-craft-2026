use crate::reindeer::Reindeer;
use crate::speed_calculator::SpeedCalculator;

/// Default speed calculator that uses the reindeer's base speed rating.
#[derive(Debug)]
pub struct AbsoluteSpeedCalculator {
    _singleton: (),
}

static INSTANCE: AbsoluteSpeedCalculator = AbsoluteSpeedCalculator { _singleton: () };

impl AbsoluteSpeedCalculator {
    /// Returns the singleton instance.
    pub fn instance() -> &'static AbsoluteSpeedCalculator {
        &INSTANCE
    }
}

impl SpeedCalculator for AbsoluteSpeedCalculator {
    fn calculate_effective_speed(&self, reindeer: &dyn Reindeer) -> f64 {
        reindeer.speed_rating()
    }
}
