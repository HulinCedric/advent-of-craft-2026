import sqlite3
from pathlib import Path

from .db import connect, count, routes_file
from .seed import write_chimneys
from .world import build_world


def _quote(path: Path | str) -> str:
    return "'" + str(path).replace("'", "''") + "'"


# The sleigh lands on every roof of its route and checks each flue it sees against the registry.
# A BRICKED flue is skipped. A flue the registry does not know is tried, and Santa gets stuck in it.
def replay_routes(db: sqlite3.Connection) -> bool:
    db.execute(f"ATTACH DATABASE {_quote(routes_file())} AS routes")
    try:
        known = "(SELECT address, flue FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)"
        results = db.execute(
            f"""SELECT s.route, COUNT(*), SUM(k.address IS NULL)
                  FROM routes.stop s LEFT JOIN {known} k ON k.address = s.address AND k.flue = s.flue
                 GROUP BY s.route ORDER BY s.route"""
        ).fetchall()
        examples = db.execute(
            f"""SELECT s.address, s.flue
                  FROM routes.stop s LEFT JOIN {known} k ON k.address = s.address AND k.flue = s.flue
                 WHERE k.address IS NULL ORDER BY s.route, s.seq LIMIT 5"""
        ).fetchall()

        total = sum(stops for _, stops, _ in results)
        print(f"Replaying tonight's routes ({len(results)} routes, {count(total)} roof stops)")
        for route, stops, stuck in results:
            verdict = "OK" if stuck == 0 else f"STUCK in {count(stuck)} chimneys"
            print(f"  route {route:<10} {count(stops):>8} stops   {verdict}")
        for address, flue in examples:
            print(f"  stuck: {address}: flue {flue} is on the roof, not in the registry")

        (duplicates,) = db.execute(
            """SELECT COALESCE(SUM(n - 1), 0) FROM
                 (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue HAVING COUNT(*) > 1)"""
        ).fetchone()
        print(f"duplicates left (same address + same flue): {count(duplicates)}")

        return all(stuck == 0 for _, _, stuck in results)
    finally:
        db.execute("DETACH DATABASE routes")


# Last night's registry is rebuilt in memory and compared with this one, ignoring deleted_at.
def restore_check(registry_path: Path) -> bool:
    original = connect(":memory:")
    write_chimneys(original, build_world().chimneys)
    original.execute(f"ATTACH DATABASE {_quote(registry_path)} AS current")
    columns = "id, address, flue, status, surveyed_in"

    def difference(source: str, minus: str) -> int:
        (n,) = original.execute(
            f"SELECT COUNT(*) FROM (SELECT {columns} FROM {source}.chimney EXCEPT SELECT {columns} FROM {minus}.chimney)"
        ).fetchone()
        return n

    missing = difference("main", "current")
    extra = difference("current", "main")
    original.close()

    if missing == 0 and extra == 0:
        print("restore check: every chimney of last night's registry can be brought back")
        return True
    print(f"restore check: {count(missing)} chimneys of last night's registry are gone for good")
    if extra > 0:
        print(f"restore check: {count(extra)} rows were not in last night's registry")
    return False
