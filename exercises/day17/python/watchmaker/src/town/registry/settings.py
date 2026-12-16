import re
from datetime import timedelta
from importlib.resources import files

_ISO_DURATION = re.compile(r"PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?")


class Settings:
    FILE = "watchmaker.properties"

    def __init__(self, values: dict[str, str]):
        self._values = values

    @classmethod
    def load(cls) -> "Settings":
        resource = files("town.resources").joinpath(cls.FILE)
        if not resource.is_file():
            raise RuntimeError(f"Missing {cls.FILE} in town.resources")
        values = {}
        for line in resource.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#") or "=" not in line:
                continue
            key, value = line.split("=", 1)
            values[key.strip()] = value.strip()
        return cls(values)

    def duration(self, key: str) -> timedelta:
        match = _ISO_DURATION.fullmatch(self.text(key))
        if not match or not any(match.groups()):
            raise ValueError(f"Not an ISO-8601 duration: {self.text(key)}")
        hours, minutes, seconds = (int(part or 0) for part in match.groups())
        return timedelta(hours=hours, minutes=minutes, seconds=seconds)

    def flag(self, key: str) -> bool:
        return self.text(key).lower() == "true"

    def number(self, key: str) -> int:
        return int(self.text(key))

    def text(self, key: str) -> str:
        value = self._values.get(key)
        if value is None or not value.strip():
            raise RuntimeError(f"No setting {key}")
        return value.strip()
