from dataclasses import dataclass, field
from datetime import UTC, datetime

from town.desk.tile import Tile


@dataclass(frozen=True)
class Frame:
    painted_at: datetime
    tiles: list[Tile] = field(default_factory=list)

    @staticmethod
    def blank() -> "Frame":
        return Frame(datetime.min.replace(tzinfo=UTC))
