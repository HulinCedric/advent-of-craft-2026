namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        PayCalculator.CheckContract(elf);
        PayCalculator.CheckWeeklyCap(elf);
        var hours = WorkCalendar.Standard().HoursWorked(elf);
        return new Pay(elf.Id, week, PayCalculator.Round(hours * elf.BaseRate), "REG");
    }
}
