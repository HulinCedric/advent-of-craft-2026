from elf_payroll.elf import Elf
from elf_payroll.payout import Refused

HOURS = 48


def refusal_for(elf: Elf) -> Refused | None:
    return Refused(f"Timesheet above weekly cap for {elf.id}") if elf.logged_hours > HOURS else None
