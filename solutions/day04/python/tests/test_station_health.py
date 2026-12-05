from datetime import UTC, datetime
from uuid import uuid4

from water_network.models import Measurement, Station, StationHealth
from water_network.repository import FakeStationRepository
from water_network.scenario import create_scenario
from water_network.service import get_health_report


def test_builds_a_health_report_for_every_station_in_order():
    repository = FakeStationRepository(*create_scenario(3))
    recorded_at = datetime(2026, 12, 24, 8, tzinfo=UTC)

    assert get_health_report(repository) == [
        StationHealth(f"Station {number}", 4.2, recorded_at) for number in (1, 2, 3)
    ]


def test_keeps_station_names_and_order_when_only_some_have_measurements():
    dry = Station(uuid4(), "Dry station")
    pumping = Station(uuid4(), "Pumping station")
    recorded_at = datetime(2026, 12, 24, 8, tzinfo=UTC)
    repository = FakeStationRepository(
        [dry, pumping], {pumping.id: Measurement(pumping.id, 4.2, recorded_at)}
    )

    assert get_health_report(repository) == [
        StationHealth("Dry station", 0.0, None),
        StationHealth("Pumping station", 4.2, recorded_at),
    ]


def test_keeps_zero_pressure_when_a_measurement_is_missing():
    repository = FakeStationRepository([Station(uuid4(), "Dry station")], {})

    assert get_health_report(repository) == [StationHealth("Dry station", 0.0, None)]
