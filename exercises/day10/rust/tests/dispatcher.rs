use mockall::mock;
use sleigh_dispatch::{DepartureBoard, FlightControl, Forecast, Route, Sleigh, SleighDispatcher, WeatherStation};

mock! {
    Weather {}
    impl WeatherStation for Weather {
        fn forecast_for(&self, route: Route) -> Forecast;
    }
}

mock! {
    Control {}
    impl FlightControl for Control {
        fn clear(&self, call_sign: &str, route: Route) -> bool;
    }
}

mock! {
    Board {}
    impl DepartureBoard for Board {
        fn announce(&self, call_sign: &str, route: Route);
    }
}

fn dispatcher_on_a_night(forecast: Forecast, announcements: usize) -> SleighDispatcher<MockWeather, MockControl, MockBoard> {
    let mut weather = MockWeather::new();
    weather.expect_forecast_for().returning(move |_| forecast);
    let mut control = MockControl::new();
    control.expect_clear().returning(|_, _| true);
    let mut board = MockBoard::new();
    board.expect_announce().times(announcements).returning(|_, _| ());
    SleighDispatcher::new(weather, control, board)
}

#[test]
fn dispatches_a_ready_sleigh_and_announces_it() {
    let dispatcher = dispatcher_on_a_night(Forecast::clear(), 1);
    let sleigh = Sleigh::new("RUDOLPH-1", 300, 9, Route::NorthAtlantic);

    assert!(dispatcher.dispatch(&sleigh));
}

#[test]
fn grounds_an_overloaded_sleigh() {
    let dispatcher = dispatcher_on_a_night(Forecast::clear(), 0);
    let sleigh = Sleigh::new("DASHER-2", 5_000, 9, Route::NorthAtlantic);

    assert!(!dispatcher.dispatch(&sleigh));
}

#[test]
fn grounds_a_sleigh_in_a_storm() {
    let dispatcher = dispatcher_on_a_night(Forecast::storm(), 0);
    let sleigh = Sleigh::new("COMET-3", 300, 9, Route::ArcticCircle);

    assert!(!dispatcher.dispatch(&sleigh));
}

#[test]
fn flies_through_fog() {
    let dispatcher = dispatcher_on_a_night(Forecast::fog(), 1);
    let sleigh = Sleigh::new("VIXEN-4", 300, 10, Route::SouthPacific);

    assert!(dispatcher.dispatch(&sleigh));
}

#[test]
fn grounds_a_sleigh_short_of_reindeer() {
    let dispatcher = dispatcher_on_a_night(Forecast::clear(), 0);
    let sleigh = Sleigh::new("CUPID-5", 300, 3, Route::NorthAtlantic);

    assert!(!dispatcher.dispatch(&sleigh));
}
