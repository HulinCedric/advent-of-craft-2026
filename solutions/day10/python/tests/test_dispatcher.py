from unittest.mock import create_autospec

import pytest

from sleigh_dispatch.dispatcher import SleighDispatcher
from sleigh_dispatch.model import Forecast, Route, Sleigh
from sleigh_dispatch.services import DepartureBoard, FlightControl, WeatherStation


@pytest.fixture
def weather():
    return create_autospec(WeatherStation, instance=True)


@pytest.fixture
def control():
    return create_autospec(FlightControl, instance=True)


@pytest.fixture
def board():
    return create_autospec(DepartureBoard, instance=True)


@pytest.fixture
def dispatcher(weather, control, board):
    return SleighDispatcher(weather, control, board)


@pytest.fixture
def night(weather, control):
    def set_up(forecast: Forecast, cleared: bool) -> None:
        weather.forecast_for.return_value = forecast
        control.clear.return_value = cleared

    return set_up


def sleigh(load_kg: int, reindeer: int) -> Sleigh:
    return Sleigh("RUDOLPH-1", load_kg, reindeer, Route.NORTH_ATLANTIC)


@pytest.mark.parametrize("route", list(Route))
def test_dispatches_a_ready_sleigh_and_announces_it_on_its_own_route(dispatcher, night, weather, control, board, route):
    night(Forecast.clear(), True)

    assert dispatcher.dispatch(Sleigh("COMET-3", 300, 8, route)) is True

    weather.forecast_for.assert_called_once_with(route)
    control.clear.assert_called_once_with("COMET-3", route)
    board.announce.assert_called_once_with("COMET-3", route)


def test_grounds_a_sleigh_flight_control_refuses_without_announcing_it(dispatcher, night, board):
    night(Forecast.clear(), False)

    assert dispatcher.dispatch(sleigh(300, 8)) is False

    board.announce.assert_not_called()


class TestLoad:
    def test_a_sleigh_loaded_exactly_to_the_limit_flies(self, dispatcher, night):
        night(Forecast.clear(), True)

        assert dispatcher.dispatch(sleigh(1_200, 8)) is True

    def test_one_kilo_over_the_limit_grounds_the_sleigh_before_asking_anyone(self, dispatcher, weather, control, board):
        assert dispatcher.dispatch(sleigh(1_201, 8)) is False

        weather.forecast_for.assert_not_called()
        control.clear.assert_not_called()
        board.announce.assert_not_called()


class TestWeather:
    def test_a_storm_on_the_route_grounds_the_sleigh(self, dispatcher, night, board):
        night(Forecast.storm(), True)

        assert dispatcher.dispatch(sleigh(300, 9)) is False

        board.announce.assert_not_called()

    def test_in_fog_nine_reindeer_fly(self, dispatcher, night):
        night(Forecast.fog(), True)

        assert dispatcher.dispatch(sleigh(300, 9)) is True

    def test_in_fog_eight_reindeer_stay_on_the_ground(self, dispatcher, night, board):
        night(Forecast.fog(), True)

        assert dispatcher.dispatch(sleigh(300, 8)) is False

        board.announce.assert_not_called()


class TestReindeer:
    def test_seven_reindeer_stay_on_the_ground(self, dispatcher, night, board):
        night(Forecast.clear(), True)

        assert dispatcher.dispatch(sleigh(300, 7)) is False

        board.announce.assert_not_called()
