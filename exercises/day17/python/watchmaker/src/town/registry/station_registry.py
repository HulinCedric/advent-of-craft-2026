from datetime import timedelta
from importlib.resources import files

from town.registry.station_profile import StationProfile
from town.station import Station


class StationRegistry:
    FILE = "stations.tsv"

    def __init__(self, profiles: dict[Station, StationProfile]):
        self._profiles = profiles

    @classmethod
    def load(cls) -> "StationRegistry":
        resource = files("town.resources").joinpath(cls.FILE)
        if not resource.is_file():
            raise RuntimeError(f"Missing {cls.FILE} in town.resources")
        profiles = {}
        for line in resource.read_text(encoding="utf-8").splitlines():
            if not line.strip() or line.startswith("#"):
                continue
            profile = cls._parse(line)
            profiles[profile.station] = profile
        for station in Station:
            if station not in profiles:
                raise RuntimeError(f"No profile for {station.name}")
        return cls({station: profiles[station] for station in Station})

    @staticmethod
    def _parse(line: str) -> StationProfile:
        cells = line.split()
        if len(cells) != 7:
            raise RuntimeError(f"Expected 7 columns: {line}")
        return StationProfile(
            station=Station.named(cells[0]),
            intake=timedelta(seconds=int(cells[1])),
            hold=None if cells[2] == "-" else timedelta(seconds=int(cells[2])),
            feeds=None if cells[3] == "-" else Station.named(cells[3]),
            code=cells[4],
            peal=cells[5],
            since=int(cells[6]),
        )

    def profile(self, station: Station) -> StationProfile:
        return self._profiles[station]

    def all(self) -> list[StationProfile]:
        return list(self._profiles.values())

    def by_code(self, code: str) -> Station | None:
        return next((p.station for p in self._profiles.values() if p.code == code), None)
