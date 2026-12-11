use crate::model::{Forecast, Route};

pub trait WeatherStation {
    fn forecast_for(&self, route: Route) -> Forecast;
}

pub trait FlightControl {
    fn clear(&self, call_sign: &str, route: Route) -> bool;
}

pub trait DepartureBoard {
    fn announce(&self, call_sign: &str, route: Route);
}
