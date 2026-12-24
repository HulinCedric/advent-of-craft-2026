using ChristmasTown.Payroll.Rules;

namespace ChristmasTown.Payroll.Payruns;

/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun() : Payrun(new PeakSeasonRules())
{
    private sealed class PeakSeasonRules : PayRules
    {
        private const double SeasonalBonus = 1.1;

        protected override void CheckPrerequisites(Elf elf)
        {
            Refuse.WithoutAValidContract(elf);
            Refuse.AboveTheWeeklyCap(elf);
        }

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

        protected override string Label => Pay.Regular;
    }
}
