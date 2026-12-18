from datetime import datetime
from typing import TextIO

from town.history.alarm import Alarm


def stamp(at: datetime | None) -> str:
    return at.strftime("%Y-%m-%dT%H:%M:%SZ") if at is not None else ""


def write(ledger: list[Alarm], out: TextIO) -> None:
    print("station,opened,level,red_since,signed,signed_until,closed", file=out)
    for alarm in ledger:
        print(",".join([
            alarm.station.name,
            stamp(alarm.opened_at),
            alarm.level.name,
            stamp(alarm.red_since),
            stamp(alarm.signature.at if alarm.signature else None),
            stamp(alarm.signature.until if alarm.signature else None),
            stamp(alarm.closed_at),
        ]), file=out)
