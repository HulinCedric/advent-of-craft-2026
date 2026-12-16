from datetime import UTC, datetime, time
from importlib.resources import files

from town.rota.rota_line import RotaLine


class Rota:
    def __init__(self, lines: list[RotaLine]):
        self._lines = list(lines)

    @classmethod
    def load(cls, resource: str) -> "Rota":
        path = files("town.resources").joinpath(resource.lstrip("/"))
        if not path.is_file():
            return cls([])
        lines = []
        for line in path.read_text(encoding="utf-8").splitlines():
            if not line.strip() or line.startswith("#"):
                continue
            cells = line.split()
            lines.append(RotaLine(time.fromisoformat(cells[0]), time.fromisoformat(cells[1]), cells[2]))
        return cls(lines)

    def planned_at(self, at: datetime) -> str | None:
        clock = at.astimezone(UTC).time()
        return next((line.clerk for line in self._lines if line.covers(clock)), None)
