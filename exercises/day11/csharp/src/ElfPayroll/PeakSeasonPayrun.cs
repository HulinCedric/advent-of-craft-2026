namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private const double SeasonalBonus = 1.1;

    public Pay Run(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);
        var hours = WorkCalendar.Peak().HoursWorked(elf);
        var rate = elf.BaseRate * SeasonalBonus;
        if (elf.WorksNights)
        {
            rate += Rates.NightDifferential;
        }
        return Pay.For(elf, week, hours, rate, Pay.Regular);
    }
}
