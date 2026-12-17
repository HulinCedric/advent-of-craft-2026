from elf_payroll import every_run
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.payout import Paid, Payout
from elf_payroll.week import Week

DAY_MULTIPLIER = 1.5
NIGHT_MULTIPLIER = 2.0


class OvertimePayrun:
    """Pays the timesheets that the regular runs refuse because they are above the weekly cap."""

    def payout_for(self, elf: Elf, week: Week) -> Payout:
        return every_run.payout_for(elf, week) or Paid(_overtime_pay(elf, week))


def _overtime_pay(elf: Elf, week: Week) -> Pay:
    rate = elf.base_rate * (NIGHT_MULTIPLIER if elf.works_nights else DAY_MULTIPLIER)
    return Pay(elf.id, week, elf.logged_hours * rate, "OT")
