import math

from elf_payroll.elf import Elf


class WorkCalendar:
    def __init__(self, weekly_limit: float):
        self._weekly_limit = weekly_limit

    @classmethod
    def standard(cls) -> "WorkCalendar":
        return cls(40)

    @classmethod
    def peak(cls) -> "WorkCalendar":
        return cls(48)

    @classmethod
    def workshop(cls) -> "WorkCalendar":
        return cls(math.inf)

    def hours_worked(self, elf: Elf) -> float:
        return min(elf.logged_hours, self._weekly_limit)
