import sqlite3
from contextlib import closing
from pathlib import Path


def initialize_database(database_path: str | Path) -> None:
    path = Path(database_path)
    path.parent.mkdir(parents=True, exist_ok=True)

    with closing(sqlite3.connect(path)) as connection:
        connection.executescript(
            """
            CREATE TABLE IF NOT EXISTS zones (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                requested_litres INTEGER NOT NULL,
                priority INTEGER NOT NULL
            );
            CREATE TABLE IF NOT EXISTS allocations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                zone_id TEXT NOT NULL,
                zone_name TEXT NOT NULL,
                litres INTEGER NOT NULL,
                priority INTEGER NOT NULL
            );
            """
        )

        zone_count = connection.execute("SELECT COUNT(*) FROM zones").fetchone()[0]
        if zone_count == 0:
            connection.executemany(
                """
                INSERT INTO zones (id, name, requested_litres, priority)
                VALUES (?, ?, ?, ?)
                """,
                [
                    ("decorations", "Atelier de décorations", 40, 0),
                    ("network-repair", "Atelier de réparation du réseau", 20, 1),
                ],
            )

        connection.commit()
