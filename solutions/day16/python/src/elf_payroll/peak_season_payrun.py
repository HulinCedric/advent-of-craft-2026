from elf_payroll import christmas_supplement, regular_run
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.payout import Payout
from elf_payroll.week import Week

HOURS_PER_WEEK = 48
SEASONAL_BONUS = 1.1
NIGHT_DIFFERENTIAL = 0.8


class PeakSeasonPayrun:
    """Weekly run during the peak season (November and December)."""

    def payout_for(self, elf: Elf, week: Week) -> Payout:
        return regular_run.payout_for(elf, week, _regular_pay)


def _regular_pay(elf: Elf, week: Week) -> Pay:
    hours = min(elf.logged_hours, HOURS_PER_WEEK)
    rate = elf.base_rate * SEASONAL_BONUS
    if elf.works_nights:
        rate += NIGHT_DIFFERENTIAL
    amount = hours * rate + christmas_supplement.for_hours(hours, week)
    return Pay(elf.id, week, amount, "REG")
