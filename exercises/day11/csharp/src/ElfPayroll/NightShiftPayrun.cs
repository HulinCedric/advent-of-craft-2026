namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun()
    : Payrun(new RegularPayrun(WorkCalendar.Standard(), elf => elf.BaseRate + Rates.NightDifferential));
