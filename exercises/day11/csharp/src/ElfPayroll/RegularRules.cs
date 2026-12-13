namespace ChristmasTown.Payroll;

internal abstract class RegularRules : IPayRules
{
    public Pay PayFor(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);

        return Pay.For(elf, week, Calendar.HoursWorked(elf), Rate(elf), Pay.Regular);
    }

    protected abstract WorkCalendar Calendar { get; }

    protected abstract double Rate(Elf elf);
}
