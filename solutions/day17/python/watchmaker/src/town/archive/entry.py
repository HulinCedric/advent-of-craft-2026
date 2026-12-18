import re
from dataclasses import dataclass
from datetime import UTC, date, datetime, time

_CLOCK = re.compile(r"\d{2}:\d{2}:\d{2}")
_CLERK = re.compile(r"[A-Z][a-z]+")


def stamp(day: date, clock: str) -> datetime:
    if not _CLOCK.fullmatch(clock):
        raise ValueError(f"Expected HH:mm:ss, got {clock}")
    return datetime.combine(day, time.fromisoformat(clock), UTC)


@dataclass(frozen=True)
class Entry:
    at: datetime
    action: str
    subject: str

    @staticmethod
    def parse(day: date, line: str) -> "Entry":
        parts = line.split()
        if len(parts) < 2 or len(parts) != (2 if parts[1] == "OFF" else 3):
            raise ValueError(f"Expected a time, command and operand (OFF has no operand): {line}")
        if parts[1] == "SHIFT" and not _CLERK.fullmatch(parts[2]):
            raise ValueError("Expected a clerk's name, e.g. Ivy")
        return Entry(stamp(day, parts[0]), parts[1], parts[2] if len(parts) == 3 else "")
