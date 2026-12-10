from elf_payroll.elf import Elf
from elf_payroll.pay import Pay
from elf_payroll.week import Week
from elf_payroll.work_calendar import WorkCalendar

WEEKLY_CAP = 48


class PayCalculator:
    def compute_pay(self, e: Elf, w: Week, overtime: bool, night_shift: bool, seasonal: bool) -> Pay:
        self._check_contract(e)
        if not overtime:
            self._check_weekly_cap(e)
        cal = (
            WorkCalendar.workshop()
            if overtime
            else (WorkCalendar.peak() if seasonal else WorkCalendar.standard())
        )
        hours = cal.hours_worked(e)
        rate = e.base_rate
        if overtime:
            rate *= 2.0 if night_shift else 1.5
        if seasonal and not overtime:
            rate *= 1.1
        if night_shift and not overtime:
            rate += 0.8
        return Pay(e.id, w, self._round(hours * rate), "OT" if overtime else "REG")

    def _check_contract(self, e: Elf) -> None:
        if e.base_rate <= 0:
            raise ValueError(f"No valid contract for {e.id}")

    def _check_weekly_cap(self, e: Elf) -> None:
        if e.logged_hours > WEEKLY_CAP:
            raise RuntimeError(f"Timesheet above weekly cap for {e.id}")

    def _round(self, amount: float) -> float:
        return round(amount, 2)
