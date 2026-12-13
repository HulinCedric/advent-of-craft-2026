namespace ChristmasTown.Payroll;

/// <summary>Weekly run for the elves working nights, outside the peak season.</summary>
public class NightShiftPayrun() : Payrun(new NightShiftRules())
{
    private sealed class NightShiftRules : RegularRules
    {
        protected override WorkCalendar Calendar => WorkCalendar.Standard();

        protected override double Rate(Elf elf) => elf.BaseRate + Rates.NightDifferential;
    }
}
