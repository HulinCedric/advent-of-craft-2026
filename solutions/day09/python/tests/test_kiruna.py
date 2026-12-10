from datetime import date

from builders import a_destination
from xmastown_delivery.delivery_ledger import DeliveryLedger
from xmastown_delivery.delivery_planner import DeliveryPlanner
from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift


def test_loads_a_sleigh_for_a_parcel_to_kiruna_at_exactly_500_km():
    ledger = DeliveryLedger(date(2026, 12, 24))
    planner = DeliveryPlanner(ledger)

    planner.choose_delivery_method(Gift("G042", "Wooden train", 1200, False), Destination("Kiruna", 500, False, False))

    assert ledger.lines() == ["2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC"]


def test_destination_is_near_keeps_the_workshop_map_limit():
    assert not Destination("Kiruna", 500, False, False).is_near()


def test_kiruna_is_near_for_deliveries():
    assert a_destination().at(500).build().is_near_for_deliveries
