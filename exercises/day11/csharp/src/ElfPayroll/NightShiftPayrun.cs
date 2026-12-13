namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        PayCalculator.CheckContract(elf);
        PayCalculator.CheckWeeklyCap(elf);
        var hours = WorkCalendar.Standard().HoursWorked(elf);
        var rate = elf.BaseRate + 0.8;
        return Pay.For(elf, week, hours, rate, "REG");
    }
}
