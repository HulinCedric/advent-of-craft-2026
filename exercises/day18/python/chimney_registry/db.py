import os
import sqlite3
from pathlib import Path


def data_dir() -> Path:
    return Path(os.environ.get("REGISTRY_DATA") or Path.cwd() / "data")


def registry_file() -> Path:
    return data_dir() / "registry.db"


def routes_file() -> Path:
    return data_dir() / "routes.db"


CHIMNEY_SCHEMA = """
  CREATE TABLE chimney (
    id          INTEGER PRIMARY KEY,
    address     TEXT    NOT NULL,
    flue        TEXT    NOT NULL,
    status      TEXT    NOT NULL,
    surveyed_in INTEGER NOT NULL,
    deleted_at  TEXT
  );
"""


def connect(path: Path | str) -> sqlite3.Connection:
    return sqlite3.connect(path, isolation_level=None)


def open_registry() -> sqlite3.Connection:
    if not registry_file().exists():
        raise SystemExit(f'No registry in {data_dir()}. Run "python registry.py seed" first.')
    return connect(registry_file())


def count(n: int) -> str:
    return f"{n:,}"
