from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.payout import Paid, Payout, Refused
from elf_payroll.week import Week

MINIMUM_REST_HOURS = 11
DAY_MULTIPLIER = 2.0
NIGHT_MULTIPLIER = 3.0


def payout_for(elf: Elf, week: Week) -> Payout | None:
    if not (elf.on_call and week.has_christmas_eve()):
        return None
    if elf.rest_hours < MINIMUM_REST_HOURS:
        return Refused(f"Not enough rest for {elf.id}")
    return Paid(_on_call(elf, week))


def _on_call(elf: Elf, week: Week) -> Pay:
    multiplier = NIGHT_MULTIPLIER if elf.works_nights else DAY_MULTIPLIER
    return Pay(elf.id, week, elf.logged_hours * elf.base_rate * multiplier, "ON-CALL")
