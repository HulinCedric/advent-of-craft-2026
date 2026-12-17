from elf_payroll.elf import Elf
from elf_payroll.payout import Refused


def refusal_for(elf: Elf) -> Refused | None:
    return Refused(f"No valid contract for {elf.id}") if elf.base_rate <= 0 else None
