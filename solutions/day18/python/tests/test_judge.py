# Alberon's judge. It rebuilds last night's registry in a temporary folder, runs your tidy on it
# (`python registry.py tidy` with your tidy-rules.sql), then checks the result with its own queries.
import os
import sqlite3
import subprocess
import sys
from pathlib import Path

import pytest

from chimney_registry.world import build_world

PROJECT = Path(__file__).resolve().parent.parent


def run(data: Path, *args: str) -> None:
    result = subprocess.run(
        [sys.executable, "registry.py", *args],
        cwd=PROJECT,
        env={**os.environ, "REGISTRY_DATA": str(data)},
        capture_output=True,
        text=True,
    )
    assert result.returncode == 0, f"registry {' '.join(args)} failed:\n{result.stdout}{result.stderr}"


def scalar(db: sqlite3.Connection, sql: str) -> int:
    return db.execute(sql).fetchone()[0]


@pytest.fixture(scope="module")
def registry(tmp_path_factory):
    data = tmp_path_factory.mktemp("chimney-registry-")
    run(data, "seed")
    run(data, "tidy")
    db = sqlite3.connect(data / "registry.db")
    routes = str(data / "routes.db").replace("'", "''")
    db.execute(f"ATTACH DATABASE '{routes}' AS routes")
    yield db
    db.close()


def test_tonights_sleigh_routes_no_flue_on_a_roof_is_missing_from_the_registry(registry):
    stuck = scalar(
        registry,
        """SELECT COUNT(*) FROM routes.stop s
             LEFT JOIN (SELECT DISTINCT address, flue FROM chimney WHERE deleted_at IS NULL) c
               ON c.address = s.address AND c.flue = s.flue
            WHERE c.address IS NULL""",
    )
    assert stuck == 0, "roof stops where Santa would get stuck"


def test_the_real_duplicates_are_gone_same_address_and_same_flue(registry):
    duplicates = scalar(
        registry,
        """SELECT COALESCE(SUM(n - 1), 0) FROM
             (SELECT COUNT(*) AS n FROM chimney WHERE deleted_at IS NULL GROUP BY address, flue)""",
    )
    assert duplicates == 0, "duplicate rows still live"


def test_every_chimney_of_last_nights_registry_can_still_be_brought_back(registry):
    rows = registry.execute("SELECT id, address, flue, status, surveyed_in FROM chimney ORDER BY id").fetchall()
    now = {row[0]: row for row in rows}
    original = build_world().chimneys
    gone_for_good = [
        c for c in original if now.get(c.id) != (c.id, c.address, c.flue, c.status, c.surveyed_in)
    ]
    assert len(gone_for_good) == 0, "chimneys of last night's registry that are gone for good"
    assert len(rows) == len(original), "rows in the registry"
