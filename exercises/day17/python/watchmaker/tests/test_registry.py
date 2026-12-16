from town.registry.settings import Settings
from town.registry.station_registry import StationRegistry
from town.station import Station


def test_every_station_has_a_profile():
    registry = StationRegistry.load()
    for station in Station:
        assert registry.profile(station) is not None, station.name


def test_stations_are_found_by_telegraph_code():
    assert StationRegistry.load().by_code("RE") is Station.RESERVOIR


def test_settings_are_read_from_the_package():
    assert not Settings.load().flag("telegraph.enabled")
