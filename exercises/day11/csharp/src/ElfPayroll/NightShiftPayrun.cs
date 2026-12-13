namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun : IPayrun
{
    private readonly RegularPayrun _run = new(WorkCalendar.Standard(), elf => elf.BaseRate + Rates.NightDifferential);

    public Pay Run(Elf elf, Week week) => _run.Run(elf, week);
}
