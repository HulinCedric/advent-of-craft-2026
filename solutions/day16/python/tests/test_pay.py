from datetime import date

import pytest

from elf_payroll.pay import Pay
from elf_payroll.week import Week

ANY_WEEK = Week(date(2026, 12, 7))


@pytest.mark.parametrize(("amount", "rounded"), [(0.125, 0.13), (0.124, 0.12), (456.0, 456.0)])
def test_a_pay_is_rounded_half_up_to_the_cent(amount, rounded):
    assert Pay("e11", ANY_WEEK, amount, "REG").amount == rounded
