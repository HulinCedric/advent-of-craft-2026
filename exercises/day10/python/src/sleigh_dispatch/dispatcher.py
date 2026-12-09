from sleigh_dispatch.model import Sleigh
from sleigh_dispatch.services import DepartureBoard, FlightControl, WeatherStation

MAX_LOAD_KG = 1_200
MIN_REINDEER = 8


class SleighDispatcher:
    def __init__(self, weather: WeatherStation, control: FlightControl, board: DepartureBoard) -> None:
        self._weather = weather
        self._control = control
        self._board = board

    def dispatch(self, sleigh: Sleigh) -> bool:
        if sleigh.load_kg > MAX_LOAD_KG:
            return False

        forecast = self._weather.forecast_for(sleigh.route)
        if forecast.stormy:
            return False

        reindeer_needed = MIN_REINDEER + 1 if forecast.foggy else MIN_REINDEER
        if sleigh.reindeer < reindeer_needed:
            return False

        cleared = self._control.clear(sleigh.call_sign, sleigh.route)
        if cleared:
            self._board.announce(sleigh.call_sign, sleigh.route)
        return cleared
