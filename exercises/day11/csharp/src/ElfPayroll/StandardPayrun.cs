namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun : IPayrun
{
    private readonly RegularPayrun _run = new(WorkCalendar.Standard(), elf => elf.BaseRate);

    public Pay Run(Elf elf, Week week) => _run.Run(elf, week);
}
