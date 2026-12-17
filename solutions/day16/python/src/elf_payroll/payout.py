from dataclasses import dataclass

from elf_payroll.pay import Pay


@dataclass(frozen=True)
class Paid:
    pay: Pay


@dataclass(frozen=True)
class Refused:
    reason: str


Payout = Paid | Refused
