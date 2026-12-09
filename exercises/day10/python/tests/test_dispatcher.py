from unittest.mock import ANY, create_autospec

import pytest

from sleigh_dispatch.dispatcher import SleighDispatcher
from sleigh_dispatch.model import Forecast, Route, Sleigh
from sleigh_dispatch.services import DepartureBoard, FlightControl, WeatherStation


@pytest.fixture
def weather():
    weather = create_autospec(WeatherStation, instance=True)
    weather.forecast_for.return_value = Forecast.clear()
    return weather


@pytest.fixture
def control():
    control = create_autospec(FlightControl, instance=True)
    control.clear.return_value = True
    return control


@pytest.fixture
def board():
    return create_autospec(DepartureBoard, instance=True)


@pytest.fixture
def dispatcher(weather, control, board):
    return SleighDispatcher(weather, control, board)


def test_dispatches_a_ready_sleigh_and_announces_it(dispatcher, weather, control, board):
    sleigh = Sleigh("RUDOLPH-1", 300, 9, Route.NORTH_ATLANTIC)

    assert dispatcher.dispatch(sleigh) is True

    weather.forecast_for.assert_called_with(ANY)
    control.clear.assert_called_with(ANY, ANY)
    board.announce.assert_called_with(ANY, ANY)


def test_grounds_an_overloaded_sleigh(dispatcher, board):
    sleigh = Sleigh("DASHER-2", 5_000, 9, Route.NORTH_ATLANTIC)

    assert dispatcher.dispatch(sleigh) is False

    board.announce.assert_not_called()


def test_grounds_a_sleigh_in_a_storm(dispatcher, weather, board):
    weather.forecast_for.return_value = Forecast.storm()
    sleigh = Sleigh("COMET-3", 300, 9, Route.ARCTIC_CIRCLE)

    assert dispatcher.dispatch(sleigh) is False

    board.announce.assert_not_called()


def test_flies_through_fog(dispatcher, weather, board):
    weather.forecast_for.return_value = Forecast.fog()
    sleigh = Sleigh("VIXEN-4", 300, 10, Route.SOUTH_PACIFIC)

    assert dispatcher.dispatch(sleigh) is True

    board.announce.assert_called_with(ANY, ANY)


def test_grounds_a_sleigh_short_of_reindeer(dispatcher, board):
    sleigh = Sleigh("CUPID-5", 300, 3, Route.NORTH_ATLANTIC)

    assert dispatcher.dispatch(sleigh) is False

    board.announce.assert_not_called()
