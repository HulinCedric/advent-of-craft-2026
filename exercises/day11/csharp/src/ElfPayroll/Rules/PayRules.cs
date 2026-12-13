namespace ChristmasTown.Payroll.Rules;

internal abstract class PayRules : IPayRules
{
    public Pay PayFor(Elf elf, Week week)
    {
        CheckPrerequisites(elf);

        return Pay.For(elf, week, Calendar.HoursWorked(elf), Rate(elf), Label);
    }

    protected abstract void CheckPrerequisites(Elf elf);

    protected abstract WorkCalendar Calendar { get; }

    protected abstract double Rate(Elf elf);

    protected abstract string Label { get; }
}
