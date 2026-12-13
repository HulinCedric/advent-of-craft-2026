namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private const double SeasonalBonus = 1.1;

    private readonly RegularPayrun _run = new(WorkCalendar.Peak(), Rate);

    public Pay Run(Elf elf, Week week) => _run.Run(elf, week);

    private static double Rate(Elf elf)
    {
        var rate = elf.BaseRate * SeasonalBonus;
        if (elf.WorksNights)
        {
            rate += Rates.NightDifferential;
        }
        return rate;
    }
}
