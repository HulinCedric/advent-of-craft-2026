namespace ChristmasTown.Payroll;

internal sealed class RegularPayrun(WorkCalendar calendar, Func<Elf, double> rate) : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        Refuse.WithoutAValidContract(elf);
        Refuse.AboveTheWeeklyCap(elf);

        return Pay.For(elf, week, calendar.HoursWorked(elf), rate(elf), Pay.Regular);
    }
}
