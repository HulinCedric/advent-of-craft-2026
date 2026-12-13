namespace ChristmasTown.Payroll;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun() : Payrun(new StandardRules())
{
    private sealed class StandardRules : RegularRules
    {
        protected override WorkCalendar Calendar => WorkCalendar.Standard();

        protected override double Rate(Elf elf) => elf.BaseRate;
    }
}
