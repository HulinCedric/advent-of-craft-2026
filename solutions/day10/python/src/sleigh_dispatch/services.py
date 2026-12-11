from typing import Protocol

from sleigh_dispatch.model import Forecast, Route


class WeatherStation(Protocol):
    def forecast_for(self, route: Route) -> Forecast: ...


class FlightControl(Protocol):
    def clear(self, call_sign: str, route: Route) -> bool: ...


class DepartureBoard(Protocol):
    def announce(self, call_sign: str, route: Route) -> None: ...
