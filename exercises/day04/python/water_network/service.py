from .models import StationHealth
from .repository import StationRepository


def get_health_report(repository: StationRepository) -> list[StationHealth]:
    report = []
    for station in repository.get_all():
        latest = repository.get_latest_measurement(station.id)
        report.append(StationHealth(
            station.name,
            latest.pressure if latest is not None else 0.0,
            latest.recorded_at if latest is not None else None,
        ))
    return report
