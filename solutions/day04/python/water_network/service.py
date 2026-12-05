from .models import StationHealth
from .repository import StationRepository


def get_health_report(repository: StationRepository) -> list[StationHealth]:
    stations = repository.get_all()
    measurements = repository.get_latest_measurements([station.id for station in stations])
    report = []
    for station in stations:
        latest = measurements.get(station.id)
        report.append(StationHealth(
            station.name,
            latest.pressure if latest is not None else 0.0,
            latest.recorded_at if latest is not None else None,
        ))
    return report
