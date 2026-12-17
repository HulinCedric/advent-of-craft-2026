from elf_payroll import contract, on_call_pay
from elf_payroll.elf import Elf
from elf_payroll.payout import Payout
from elf_payroll.week import Week


def payout_for(elf: Elf, week: Week) -> Payout | None:
    return (
        contract.refusal_for(elf)
        or on_call_pay.payout_for(elf, week)
    )
