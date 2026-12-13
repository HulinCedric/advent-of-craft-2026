use std::cmp::Ordering;

use crate::reindeer::{Reindeer, ReindeerRef};

/// Strategy for calculating the effective speed of a reindeer.
///
/// Different scheduling scenarios may require different speed calculation
/// approaches (e.g., accounting for wind, altitude, or gift load).
pub trait SpeedCalculator: Send + Sync {
    /// Calculates the effective speed for the given reindeer.
    fn calculate_effective_speed(&self, reindeer: &dyn Reindeer) -> f64;

    /// Creates a comparator that orders reindeer by effective speed, fastest first.
    fn to_comparator(&self) -> impl Fn(&ReindeerRef, &ReindeerRef) -> Ordering + '_
    where
        Self: Sized,
    {
        |a, b| {
            self.calculate_effective_speed(b.as_ref())
                .total_cmp(&self.calculate_effective_speed(a.as_ref()))
        }
    }
}

impl<F> SpeedCalculator for F
where
    F: Fn(&dyn Reindeer) -> f64 + Send + Sync,
{
    fn calculate_effective_speed(&self, reindeer: &dyn Reindeer) -> f64 {
        self(reindeer)
    }
}
