namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);
        var hours = WorkCalendar.Standard().HoursWorked(elf);
        var rate = elf.BaseRate + Rates.NightDifferential;
        return Pay.For(elf, week, hours, rate, Pay.Regular);
    }
}
