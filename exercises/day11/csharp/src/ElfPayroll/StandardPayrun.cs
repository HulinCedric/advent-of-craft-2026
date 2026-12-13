namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);
        var hours = WorkCalendar.Standard().HoursWorked(elf);
        return Pay.For(elf, week, hours, elf.BaseRate, Pay.Regular);
    }
}
