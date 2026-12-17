from elf_payroll.week import Week

PER_PAID_HOUR = 0.50
ON_FIRST_PAID_HOURS = 20


def for_hours(paid_hours: float, week: Week) -> float:
    return PER_PAID_HOUR * min(paid_hours, ON_FIRST_PAID_HOURS) if week.has_christmas_eve() else 0.0
