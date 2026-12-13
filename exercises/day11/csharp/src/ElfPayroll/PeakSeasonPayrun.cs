namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        PayCalculator.CheckContract(elf);
        PayCalculator.CheckWeeklyCap(elf);
        var hours = WorkCalendar.Peak().HoursWorked(elf);
        var rate = elf.BaseRate * 1.1;
        if (elf.WorksNights)
        {
            rate += 0.8;
        }
        return new Pay(elf.Id, week, PayCalculator.Round(hours * rate), "REG");
    }
}
