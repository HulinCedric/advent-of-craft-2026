namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun() : Payrun(new RegularPayrun(WorkCalendar.Peak(), Rate))
{
    private const double SeasonalBonus = 1.1;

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
