from typing import Protocol

from elf_payroll.elf import Elf
from elf_payroll.payout import Payout
from elf_payroll.week import Week


class Payrun(Protocol):
    def payout_for(self, elf: Elf, week: Week) -> Payout: ...
