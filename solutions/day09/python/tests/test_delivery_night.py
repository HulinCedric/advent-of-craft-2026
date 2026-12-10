from datetime import date
from pathlib import Path

import pytest

from xmastown_delivery.delivery_ledger import DeliveryLedger
from xmastown_delivery.delivery_planner import DeliveryPlanner
from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift

APPROVED = Path(__file__).with_name("test_delivery_night.approved.txt")
RECEIVED = Path(__file__).with_name("test_delivery_night.received.txt")

WEIGHTS = (0, 600, 999, 1000, 1200, 30000, 30001)
DISTANCES = (120, 499, 500, 501, 4200)
WATERS = ((False, False), (True, False), (False, True), (True, True))


def destinations() -> list[Destination | None]:
    return [None] + [
        Destination("City", distance, sea, ocean) for distance in DISTANCES for sea, ocean in WATERS
    ]


def describe(destination: Destination | None) -> str:
    if destination is None:
        return "nowhere"
    return f"{destination.distance_km}km sea={destination.crosses_sea} ocean={destination.crosses_ocean}"


def verify(received: str) -> None:
    approved = APPROVED.read_text(encoding="utf-8") if APPROVED.exists() else ""
    if approved != received:
        RECEIVED.write_text(received, encoding="utf-8", newline="\n")
        pytest.fail(f"The night changed: compare {RECEIVED} with {APPROVED}")
    RECEIVED.unlink(missing_ok=True)


def test_pins_the_deliveries_of_the_night():
    ledger = DeliveryLedger(date(2026, 12, 24))
    planner = DeliveryPlanner(ledger)
    report = []
    number = 0

    for digital in (False, True):
        for weight in WEIGHTS:
            for destination in destinations():
                number += 1
                gift = Gift(f"G{number:03d}", "Gift", weight, digital)
                before = len(ledger.lines())
                planner.choose_delivery_method(gift, destination)
                codes = ",".join(line.split(";")[2] for line in ledger.lines()[before:])
                report.append(f"{gift.id} digital={digital} weight={weight} -> {describe(destination)} : {codes}\n")
    report.append(", ".join(f"{code}={count}" for code, count in ledger.count_by_code().items()) + "\n")

    verify("".join(report))
