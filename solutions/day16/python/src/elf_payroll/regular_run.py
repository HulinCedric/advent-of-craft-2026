from collections.abc import Callable

from elf_payroll import every_run, night_rest, weekly_cap
from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.payout import Paid, Payout
from elf_payroll.week import Week


def payout_for(elf: Elf, week: Week, regular_pay: Callable[[Elf, Week], Pay]) -> Payout:
    return (
        every_run.payout_for(elf, week)
        or night_rest.refusal_for(elf, week)
        or weekly_cap.refusal_for(elf)
        or Paid(regular_pay(elf, week))
    )
