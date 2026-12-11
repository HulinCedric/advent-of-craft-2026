use mockall::mock;
use mockall::predicate::eq;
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

type Dispatcher = SleighDispatcher<MockWeather, MockControl, MockBoard>;

fn weather_on(route: Route, forecast: Forecast) -> MockWeather {
    let mut weather = MockWeather::new();
    weather.expect_forecast_for().with(eq(route)).return_const(forecast);
    weather
}

fn control_answering(call_sign: &'static str, route: Route, cleared: bool) -> MockControl {
    let mut control = MockControl::new();
    control
        .expect_clear()
        .withf(move |c, r| c == call_sign && *r == route)
        .return_const(cleared);
    control
}

fn board_expecting(announcements: usize) -> MockBoard {
    let mut board = MockBoard::new();
    board
        .expect_announce()
        .withf(|c, r| c == "RUDOLPH-1" && *r == Route::NorthAtlantic)
        .times(announcements)
        .return_const(());
    board
}

fn night(forecast: Forecast, cleared: bool, announcements: usize) -> Dispatcher {
    SleighDispatcher::new(
        weather_on(Route::NorthAtlantic, forecast),
        control_answering("RUDOLPH-1", Route::NorthAtlantic, cleared),
        board_expecting(announcements),
    )
}

fn sleigh(load_kg: u32, reindeer: u32) -> Sleigh {
    Sleigh::new("RUDOLPH-1", load_kg, reindeer, Route::NorthAtlantic)
}

#[test]
fn dispatches_a_ready_sleigh_and_announces_it_on_its_own_route() {
    for route in Route::ALL {
        let mut board = MockBoard::new();
        board
            .expect_announce()
            .withf(move |c, r| c == "COMET-3" && *r == route)
            .times(1)
            .return_const(());
        let dispatcher = SleighDispatcher::new(
            weather_on(route, Forecast::clear()),
            control_answering("COMET-3", route, true),
            board,
        );

        assert!(dispatcher.dispatch(&Sleigh::new("COMET-3", 300, 8, route)), "{route:?}");
    }
}

#[test]
fn grounds_a_sleigh_flight_control_refuses_without_announcing_it() {
    let dispatcher = night(Forecast::clear(), false, 0);

    assert!(!dispatcher.dispatch(&sleigh(300, 8)));
}

mod load {
    use super::*;

    #[test]
    fn a_sleigh_loaded_exactly_to_the_limit_flies() {
        let dispatcher = night(Forecast::clear(), true, 1);

        assert!(dispatcher.dispatch(&sleigh(1_200, 8)));
    }

    #[test]
    fn one_kilo_over_the_limit_grounds_the_sleigh_before_asking_anyone() {
        let dispatcher = SleighDispatcher::new(MockWeather::new(), MockControl::new(), MockBoard::new());

        assert!(!dispatcher.dispatch(&sleigh(1_201, 8)));
    }
}

mod weather {
    use super::*;

    #[test]
    fn a_storm_on_the_route_grounds_the_sleigh() {
        let dispatcher = night(Forecast::storm(), true, 0);

        assert!(!dispatcher.dispatch(&sleigh(300, 9)));
    }

    #[test]
    fn in_fog_nine_reindeer_fly() {
        let dispatcher = night(Forecast::fog(), true, 1);

        assert!(dispatcher.dispatch(&sleigh(300, 9)));
    }

    #[test]
    fn in_fog_eight_reindeer_stay_on_the_ground() {
        let dispatcher = night(Forecast::fog(), true, 0);

        assert!(!dispatcher.dispatch(&sleigh(300, 8)));
    }
}

mod reindeer {
    use super::*;

    #[test]
    fn seven_reindeer_stay_on_the_ground() {
        let dispatcher = night(Forecast::clear(), true, 0);

        assert!(!dispatcher.dispatch(&sleigh(300, 7)));
    }
}
