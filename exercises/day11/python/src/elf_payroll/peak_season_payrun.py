from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.pay_calculator import PayCalculator
from elf_payroll.week import Week


class PeakSeasonPayrun:
    """Weekly run during the peak season (November and December)."""

    def __init__(self):
        self._calculator = PayCalculator()

    def pay(self, elf: Elf, week: Week) -> Pay:
        return self._calculator.compute_pay(elf, week, False, elf.works_nights, True)
