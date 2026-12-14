use chrono::TimeDelta;

use crate::clock::Clock;
use crate::model::Reindeer;

const MAX_FLIGHT_TIME: TimeDelta = TimeDelta::hours(8);
const REST_WINDOW: TimeDelta = TimeDelta::hours(24);

pub struct ReindeerFitness<C: Clock> {
    clock: C,
}

impl<C: Clock> ReindeerFitness<C> {
    pub fn new(clock: C) -> Self {
        Self { clock }
    }

    pub fn can_fly(&self, reindeer: &Reindeer) -> bool {
        reindeer.healthy && !self.needs_rest(reindeer)
    }

    fn needs_rest(&self, reindeer: &Reindeer) -> bool {
        self.flight_time_in_rest_window(reindeer) > MAX_FLIGHT_TIME
    }

    fn flight_time_in_rest_window(&self, reindeer: &Reindeer) -> TimeDelta {
        let now = self.clock.now();
        let window_start = now - REST_WINDOW;
        reindeer
            .flights
            .iter()
            .map(|flight| flight.time_within(window_start, now))
            .fold(TimeDelta::zero(), |total, time| total + time)
    }
}
