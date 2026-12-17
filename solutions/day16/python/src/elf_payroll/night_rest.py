from elf_payroll.elf import Elf
from elf_payroll.payout import Refused
from elf_payroll.week import Week

MINIMUM_REST_HOURS = 8


def refusal_for(elf: Elf, week: Week) -> Refused | None:
    if week.has_christmas_eve() and elf.works_nights and elf.rest_hours < MINIMUM_REST_HOURS:
        return Refused(f"Not enough night rest for {elf.id}")
    return None
