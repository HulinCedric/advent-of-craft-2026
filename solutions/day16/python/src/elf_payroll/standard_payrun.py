from elf_payroll import christmas_supplement, regular_run
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.payout import Payout
from elf_payroll.week import Week

HOURS_PER_WEEK = 40


class StandardPayrun:
    """Regular weekly run."""

    def payout_for(self, elf: Elf, week: Week) -> Payout:
        return regular_run.payout_for(elf, week, _regular_pay)


def _regular_pay(elf: Elf, week: Week) -> Pay:
    hours = min(elf.logged_hours, HOURS_PER_WEEK)
    amount = hours * elf.base_rate + christmas_supplement.for_hours(hours, week)
    return Pay(elf.id, week, amount, "REG")
