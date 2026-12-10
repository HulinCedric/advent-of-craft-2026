from datetime import date

import pytest

from builders import a_destination, a_digital_gift, a_parcel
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


def ledger_lines_of(gift: Gift, *codes: str) -> list[str]:
    return [f"2026-12-24;{gift.id};{code}" for code in codes]


def test_sends_a_digital_gift_by_email(ledger, planner):
    planner.choose_delivery_method(Gift("G001", "E-book", 0, True), Destination("Paris", 2400, False, False))

    assert "2026-12-24;G001;EML" in ledger.lines()


def test_sends_a_light_gift_to_a_near_city_by_classic_sleigh(ledger, planner):
    parcel = a_parcel().weighing(1200).build()

    planner.choose_delivery_method(parcel, a_destination().at(120).build())

    assert ledger.lines() == ledger_lines_of(parcel, "SLG", "TRK_MAGIC")


def test_sends_a_gift_across_the_ocean_by_magic_sleigh(ledger, planner):
    planner.choose_delivery_method(Gift("G003", "Kite", 900, False), Destination("Montréal", 4200, False, True))

    assert ledger.find_last_code("G003") is not None
    assert "2026-12-24;G003;SLG_MAGIC" in ledger.lines()


def test_flies_a_parcel_under_1_kg_to_a_near_city_by_drone(ledger, planner):
    parcel = a_parcel().weighing(600).build()

    planner.choose_delivery_method(parcel, a_destination().at(120).build())

    assert ledger.lines() == ledger_lines_of(parcel, "DRN", "TRK_MAGIC")


def test_flies_a_parcel_of_999_g_to_kiruna_at_exactly_500_km(ledger, planner):
    parcel = a_parcel().weighing(999).build()

    planner.choose_delivery_method(parcel, a_destination().at(500).build())

    assert ledger.lines() == ledger_lines_of(parcel, "DRN", "TRK_MAGIC")


def test_flies_a_parcel_of_0_g_by_drone(ledger, planner):
    parcel = a_parcel().weighing(0).build()

    planner.choose_delivery_method(parcel, a_destination().at(120).build())

    assert ledger.lines() == ledger_lines_of(parcel, "DRN", "TRK_MAGIC")


def test_keeps_the_classic_sleigh_for_a_parcel_of_exactly_1_kg(ledger, planner):
    parcel = a_parcel().weighing(1000).build()

    planner.choose_delivery_method(parcel, a_destination().at(120).build())

    assert ledger.lines() == ledger_lines_of(parcel, "SLG", "TRK_MAGIC")


def test_does_not_fly_a_digital_gift(ledger, planner):
    gift = a_digital_gift().weighing(600).build()

    planner.choose_delivery_method(gift, a_destination().at(120).build())

    assert ledger.lines() == ledger_lines_of(gift, "EML", "SLG", "TRK_MAGIC")


def test_does_not_fly_a_parcel_to_a_destination_that_is_not_near(ledger, planner):
    parcel = a_parcel().weighing(600).build()

    planner.choose_delivery_method(parcel, a_destination().at(501).build())

    assert ledger.lines() == ledger_lines_of(parcel, "TRK_MAGIC")


def test_flies_a_parcel_across_the_sea_and_adds_the_magic_sleigh(ledger, planner):
    parcel = a_parcel().weighing(600).build()

    planner.choose_delivery_method(parcel, a_destination().at(400).across_the_sea().build())

    assert ledger.lines() == ledger_lines_of(parcel, "DRN", "SLG_MAGIC", "TRK_MAGIC")
