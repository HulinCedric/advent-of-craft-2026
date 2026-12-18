from town.registry.station_registry import StationRegistry
from town.station import Station


class Topology:
    def __init__(self, registry: StationRegistry):
        self._suppliers: dict[Station, Station] = {}
        for profile in registry.all():
            if profile.feeds is not None:
                self._suppliers[profile.feeds] = profile.station

    def supplier_of(self, station: Station) -> Station | None:
        return self._suppliers.get(station)
