import sqlite3
from collections.abc import Sequence
from contextlib import closing
from pathlib import Path

from town_xmas.application.ports import ZoneRepository
from town_xmas.domain.models import WaterAllocation, WaterZone, ZonePriority


class SqlZoneRepository(ZoneRepository):
    def __init__(self, database_path: str | Path) -> None:
        self._database_path = database_path

    def list_demanding_zones(self) -> list[WaterZone]:
        with closing(sqlite3.connect(self._database_path)) as connection:
            rows = connection.execute(
                """
                SELECT id, name, requested_litres, priority
                FROM zones
                WHERE requested_litres > 0
                ORDER BY priority DESC
                """
            ).fetchall()

        return [
            WaterZone(
                id=row[0],
                name=row[1],
                requested_litres=row[2],
                priority=ZonePriority.from_value(row[3]),
            )
            for row in rows
        ]

    def save_allocations(self, allocations: Sequence[WaterAllocation]) -> None:
        with closing(sqlite3.connect(self._database_path)) as connection:
            with connection:
                connection.executemany(
                    """
                    INSERT INTO allocations (zone_id, zone_name, litres, priority)
                    VALUES (?, ?, ?, ?)
                    """,
                    [
                        (
                            allocation.zone_id,
                            allocation.zone_name,
                            allocation.litres,
                            allocation.priority.value,
                        )
                        for allocation in allocations
                    ],
                )
