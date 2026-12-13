using ChristmasTown.Payroll.Rules;

namespace ChristmasTown.Payroll.Payruns;

/// <summary>Regular weekly run for the day-shift elves.</summary>
public class StandardPayrun() : Payrun(new StandardRules())
{
    private sealed class StandardRules : PayRules
    {
        protected override void CheckPrerequisites(Elf elf)
        {
            Refuse.WithoutAValidContract(elf);
            Refuse.AboveTheWeeklyCap(elf);
        }

        protected override WorkCalendar Calendar => WorkCalendar.Standard();

        protected override double Rate(Elf elf) => elf.BaseRate;

        protected override string Label => Pay.Regular;
    }
}
