using ChristmasTown.Payroll.Rules;

namespace ChristmasTown.Payroll.Payruns;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun() : Payrun(new NightShiftRules())
{
    private sealed class NightShiftRules : PayRules
    {
        protected override void CheckPrerequisites(Elf elf)
        {
            Refuse.WithoutAValidContract(elf);
            Refuse.AboveTheWeeklyCap(elf);
        }

        protected override WorkCalendar Calendar => WorkCalendar.Standard();

        protected override double Rate(Elf elf) => elf.BaseRate + Rates.NightDifferential;

        protected override string Label => Pay.Regular;
    }
}
