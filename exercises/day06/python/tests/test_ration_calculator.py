from ration_calculator import daily_ration_litres
from roster import Elf, Workshop

TOY_ASSEMBLY = Workshop("Toy Assembly", "ASSEMBLY", 2000)


def test_a_day_shift_elf_gets_3_litres():
    pip = Elf("Pip", "Toy Assembly", "CRAFTSPERSON", "DAY")

    assert daily_ration_litres(pip, TOY_ASSEMBLY, 1800) == 3.0
