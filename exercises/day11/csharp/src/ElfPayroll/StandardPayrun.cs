namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun() : Payrun(new RegularPayrun(WorkCalendar.Standard(), elf => elf.BaseRate));
