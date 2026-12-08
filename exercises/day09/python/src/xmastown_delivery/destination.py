class Destination:

    def __init__(self, city: str, distance_km: int, crosses_sea: bool, crosses_ocean: bool):
        self._city = city
        self._distance_km = distance_km
        self._crosses_sea = crosses_sea
        self._crosses_ocean = crosses_ocean

    def get_city(self) -> str:
        return self._city

    def set_city(self, city: str) -> None:
        self._city = city

    def get_distance_km(self) -> int:
        return self._distance_km

    def set_distance_km(self, distance_km: int) -> None:
        self._distance_km = distance_km

    def is_crosses_sea(self) -> bool:
        return self._crosses_sea

    def set_crosses_sea(self, crosses_sea: bool) -> None:
        self._crosses_sea = crosses_sea

    def is_crosses_ocean(self) -> bool:
        return self._crosses_ocean

    def set_crosses_ocean(self, crosses_ocean: bool) -> None:
        self._crosses_ocean = crosses_ocean

    def is_near(self) -> bool:
        return self._distance_km < 500

    def __eq__(self, other):
        if self is other:
            return True
        if not isinstance(other, Destination):
            return False
        return (self._distance_km == other._distance_km and self._crosses_sea == other._crosses_sea
                and self._crosses_ocean == other._crosses_ocean and self._city == other._city)

    def __hash__(self):
        return hash((self._city, self._distance_km, self._crosses_sea, self._crosses_ocean))
