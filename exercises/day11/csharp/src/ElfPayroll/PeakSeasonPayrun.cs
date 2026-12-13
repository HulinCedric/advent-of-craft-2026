namespace ChristmasTown.Payroll;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun() : Payrun(new PeakSeasonRules())
{
    private sealed class PeakSeasonRules : RegularRules
    {
        private const double SeasonalBonus = 1.1;

        protected override WorkCalendar Calendar => WorkCalendar.Peak();

        protected override double Rate(Elf elf)
        {
            var rate = elf.BaseRate * SeasonalBonus;
            if (elf.WorksNights)
            {
                rate += Rates.NightDifferential;
            }
            return rate;
        }
    }
}
