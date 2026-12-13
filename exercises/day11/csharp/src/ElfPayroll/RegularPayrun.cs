namespace ChristmasTown.Payroll;

internal sealed class RegularPayrun(WorkCalendar calendar, Func<Elf, double> rate) : IPayRules
{
    public Pay PayFor(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);

        return Pay.For(elf, week, calendar.HoursWorked(elf), rate(elf), Pay.Regular);
    }
}
