from toy_workshop_quota.adjustment import Adjustment
from toy_workshop_quota.workshop_quota import workshops_under_quota


def adj(workshop, units):
    return Adjustment(workshop, units)


def test_a_workshop_that_produced_less_than_fifty_units_is_under_quota():
    assert workshops_under_quota([adj("Doll Shop", 30)]) == ["Doll Shop"]


def test_a_workshop_that_produced_fifty_units_is_not_under_quota():
    assert workshops_under_quota([adj("Doll Shop", 50)]) == []


def test_workshops_under_quota_come_out_sorted_by_name():
    result = workshops_under_quota([adj("Train Shop", 10), adj("Doll Shop", 20), adj("Kite Shop", 30)])

    assert result == ["Doll Shop", "Kite Shop", "Train Shop"]


def test_adjustments_of_the_same_workshop_are_added_up_returns_included():
    result = workshops_under_quota([adj("Train Shop", 30), adj("Kite Shop", 60), adj("Train Shop", 30), adj("Kite Shop", -25)])

    assert result == ["Kite Shop"]
