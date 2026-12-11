use crate::model::Sleigh;
use crate::services::{DepartureBoard, FlightControl, WeatherStation};

pub const MAX_LOAD_KG: u32 = 1_200;
pub const MIN_REINDEER: u32 = 8;

pub struct SleighDispatcher<W, C, B> {
    weather: W,
    control: C,
    board: B,
}

impl<W: WeatherStation, C: FlightControl, B: DepartureBoard> SleighDispatcher<W, C, B> {
    pub fn new(weather: W, control: C, board: B) -> Self {
        Self { weather, control, board }
    }

    pub fn dispatch(&self, sleigh: &Sleigh) -> bool {
        if sleigh.load_kg > MAX_LOAD_KG {
            return false;
        }

        let forecast = self.weather.forecast_for(sleigh.route);
        if forecast.stormy {
            return false;
        }

        let reindeer_needed = if forecast.foggy { MIN_REINDEER + 1 } else { MIN_REINDEER };
        if sleigh.reindeer < reindeer_needed {
            return false;
        }

        let cleared = self.control.clear(&sleigh.call_sign, sleigh.route);
        if cleared {
            self.board.announce(&sleigh.call_sign, sleigh.route);
        }
        cleared
    }
}
