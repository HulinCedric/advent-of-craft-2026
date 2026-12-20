"""The town archive keeps Alberon's night notes. It belongs to another team; this is a local stand-in for it."""

import time
from threading import Lock

INDEX_REBUILD_SECONDS = 0.8


class TownArchive:
    def __init__(self, *, indexed: bool) -> None:
        self._notes: dict[str, str] = {}
        self._indexed = indexed
        self._index_lock = Lock()

    def notes_of(self, system_id: str) -> str:
        return self._notes.get(system_id, "")

    def write(self, system_id: str, text: str) -> None:
        with self._index_lock:
            needs_index, self._indexed = not self._indexed, True
        if needs_index:
            time.sleep(INDEX_REBUILD_SECONDS)
        self._notes[system_id] = text
