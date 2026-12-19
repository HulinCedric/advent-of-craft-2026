import sqlite3

from .db import CHIMNEY_SCHEMA, connect, count, data_dir, registry_file, routes_file
from .world import ChimneyRow, build_world


def write_chimneys(db: sqlite3.Connection, chimneys: list[ChimneyRow]) -> None:
    db.execute(CHIMNEY_SCHEMA)
    db.execute("BEGIN")
    db.executemany(
        "INSERT INTO chimney (id, address, flue, status, surveyed_in) VALUES (?, ?, ?, ?, ?)",
        ((c.id, c.address, c.flue, c.status, c.surveyed_in) for c in chimneys),
    )
    db.execute("COMMIT")


def seed() -> None:
    data_dir().mkdir(parents=True, exist_ok=True)
    registry_file().unlink(missing_ok=True)
    routes_file().unlink(missing_ok=True)

    world = build_world()

    registry = connect(registry_file())
    write_chimneys(registry, world.chimneys)
    registry.close()

    routes = connect(routes_file())
    routes.execute("CREATE TABLE stop (route TEXT NOT NULL, seq INTEGER NOT NULL, address TEXT NOT NULL, flue TEXT NOT NULL)")
    routes.execute("BEGIN")
    routes.executemany(
        "INSERT INTO stop (route, seq, address, flue) VALUES (?, ?, ?, ?)",
        ((s.route, s.seq, s.address, s.flue) for s in world.stops),
    )
    routes.execute("COMMIT")
    routes.close()

    print(f"Registry restored: {count(len(world.chimneys))} chimneys in {registry_file()}")
    print(f"Tonight's routes: {count(len(world.stops))} roof stops in {routes_file()}")
