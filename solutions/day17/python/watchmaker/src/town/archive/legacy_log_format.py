import calendar
from datetime import date

from town.registry.station_registry import StationRegistry

_WIRE = {"W": "WATCH", "T": "TRIP", "C": "CLEAR"}


class LegacyLogFormat:
    def __init__(self, registry: StationRegistry, century: int):
        self._registry = registry
        self._century = century

    def convert(self, notebook: list[str], station: str, observation: str) -> str:
        day = None
        events = []
        for line in notebook:
            cells = line.split()
            if len(cells) < 3:
                raise ValueError(f"Unreadable notebook line: {line}")
            day = self._date(cells[0])
            events.append(f"{cells[1]} {self._command(cells[2], cells[3] if len(cells) > 3 else '')}")
        if day is None:
            raise ValueError("Empty notebook page")
        return f"{day.isoformat()} | {station} | {', '.join(events)} | {observation}"

    def _date(self, cell: str) -> date:
        dd, mm, yy = cell.split("/")
        if len(dd) != 2 or len(mm) != 2 or len(yy) != 2:
            raise ValueError(f"Expected dd/MM/yy, got {cell}")
        parsed = date(2000 + int(yy), int(mm), int(dd))
        year = self._century * 100 + parsed.year % 100
        return parsed.replace(year=year, day=min(parsed.day, calendar.monthrange(year, parsed.month)[1]))

    def _command(self, code: str, operand: str) -> str:
        match code:
            case "IN":
                return f"SHIFT {operand}"
            case "OUT":
                return "OFF"
            case "SIG":
                return f"ACK {self._station(operand)}"
            case "PERMIT":
                return f"WORK {self._station(operand)}"
            case "DONE":
                return f"END {self._station(operand)}"
            case _:
                return self._wire(code)

    def _wire(self, code: str) -> str:
        parts = code.split("-")
        if len(parts) != 2:
            raise ValueError(f"Unknown notebook code {code}")
        if parts[1] not in _WIRE:
            raise ValueError(f"Unknown signal {parts[1]}")
        return f"{_WIRE[parts[1]]} {self._station(parts[0])}"

    def _station(self, code: str) -> str:
        station = self._registry.by_code(code)
        if station is None:
            raise ValueError(f"Unknown station code {code}")
        return station.name
