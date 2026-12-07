# One test per rule of the missing-specs report, with its source.
import pytest

from ration_calculator import daily_ration_litres
from roster import Elf, Workshop
from tank import Tank

TOY_ASSEMBLY = Workshop("Toy Assembly", "ASSEMBLY", 2000)
FORGE = Workshop("Forge", "FORGE", 5000)
PACKING_HALL = Workshop("Packing Hall", "PACKING", 1000)


def ration(role, shift, stock, workshop=TOY_ASSEMBLY):
    return daily_ration_litres(Elf("Any", workshop.name, role, shift), workshop, Tank(workshop.capacity_litres, stock))


# Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
def test_a_craftsperson_gets_3_litres_per_shift():
    assert ration("CRAFTSPERSON", "DAY", 1800) == 3.0


# Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
def test_the_night_shift_gets_50_percent_more():
    assert ration("CRAFTSPERSON", "NIGHT", 1800) == 4.5


# Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
@pytest.mark.parametrize("shift, expected", [("DAY", 2.0), ("NIGHT", 3.0)])
def test_an_apprentice_gets_2_litres_per_shift(shift, expected):
    assert ration("APPRENTICE", shift, 1800) == expected


# Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
def test_no_reduction_at_30_percent_of_capacity_or_above():
    assert ration("CRAFTSPERSON", "DAY", 600) == 3.0


# Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
def test_below_30_percent_the_ration_is_reduced_proportionally():
    assert ration("CRAFTSPERSON", "DAY", 300) == 1.5


# Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
def test_the_night_bonus_is_reduced_too():
    assert ration("CRAFTSPERSON", "NIGHT", 300) == 2.2


# Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
@pytest.mark.parametrize("stock", [60, 0])
def test_never_below_the_survival_floor(stock):
    assert ration("CRAFTSPERSON", "DAY", stock) == 1.5


# Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
@pytest.mark.parametrize("shift, expected", [("DAY", 3.0), ("NIGHT", 4.5)])
def test_the_forge_is_exempt_from_the_reduction(shift, expected):
    assert ration("CRAFTSPERSON", shift, 100, FORGE) == expected


# Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
def test_rounded_down_to_one_tenth_of_a_litre():
    assert ration("CRAFTSPERSON", "DAY", 299, PACKING_HALL) == 2.9


# Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
def test_a_negative_stock_is_refused():
    with pytest.raises(ValueError):
        ration("CRAFTSPERSON", "DAY", -5)
