from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.pay_calculator import PayCalculator
from elf_payroll.week import Week


class OvertimePayrun:
    """Pays the timesheets that the regular runs refuse because they are above the weekly cap."""

    def __init__(self):
        self._calculator = PayCalculator()

    def pay(self, elf: Elf, week: Week) -> Pay:
        return self._calculator.compute_pay(elf, week, True, elf.works_nights, False)
