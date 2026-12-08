from datetime import date

import pytest

from xmastown_delivery.delivery_ledger import DeliveryLedger
from xmastown_delivery.delivery_planner import DeliveryPlanner
from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift


@pytest.fixture
def ledger():
    return DeliveryLedger(date(2026, 12, 24))


@pytest.fixture
def planner(ledger):
    return DeliveryPlanner(ledger)


def test_sends_a_digital_gift_by_email(ledger, planner):
    planner.choose_delivery_method(Gift("G001", "E-book", 0, True), Destination("Paris", 2400, False, False))

    assert "2026-12-24;G001;EML" in ledger.lines()


def test_sends_a_light_gift_to_a_near_city_by_classic_sleigh(ledger, planner):
    planner.choose_delivery_method(Gift("G002", "Teddy bear", 600, False), Destination("Rovaniemi", 120, False, False))

    assert "2026-12-24;G002;SLG" in ledger.lines()


def test_sends_a_gift_across_the_ocean_by_magic_sleigh(ledger, planner):
    planner.choose_delivery_method(Gift("G003", "Kite", 900, False), Destination("Montréal", 4200, False, True))

    assert ledger.find_last_code("G003") is not None
    assert "2026-12-24;G003;SLG_MAGIC" in ledger.lines()
