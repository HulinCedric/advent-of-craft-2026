namespace ChristmasTown.Payroll;

internal abstract class RegularRules : IPayRules
{
    public Pay PayFor(Elf elf, Week week)
    {
        CheckPrerequisites(elf);

        return Pay.For(elf, week, Calendar.HoursWorked(elf), Rate(elf), Label);
    }

    private static void CheckPrerequisites(Elf elf)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);
    }

    protected abstract WorkCalendar Calendar { get; }

    protected abstract double Rate(Elf elf);

    private static string Label => Pay.Regular;
}
