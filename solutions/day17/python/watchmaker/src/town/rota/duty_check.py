from datetime import datetime

from town.history.ledger_export import stamp
from town.rota.rota import Rota


class DutyCheck:
    def __init__(self, rota: Rota):
        self._rota = rota
        self._remarks: list[str] = []

    def signed_in(self, at: datetime, clerk: str) -> None:
        planned = self._rota.planned_at(at)
        if planned is not None and planned != clerk:
            self._remarks.append(f"{stamp(at)} {clerk} took the desk, rota says {planned}")

    def left_desk(self, at: datetime) -> None:
        planned = self._rota.planned_at(at)
        if planned is not None:
            self._remarks.append(f"{stamp(at)} desk empty, rota says {planned}")

    def remarks(self) -> list[str]:
        return list(self._remarks)
