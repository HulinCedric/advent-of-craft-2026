namespace ChristmasTown.Payroll;

public abstract class Payrun : IPayrun
{
    public Pay Run(Elf elf, Week week)
    {
        CheckPrerequisites(elf);
        var hours = Calendar.HoursWorked(elf);
        return Pay.For(elf, week, hours, Rate(elf), Label);
    }

    protected abstract void CheckPrerequisites(Elf elf);

    protected abstract WorkCalendar Calendar { get; }

    protected abstract double Rate(Elf elf);

    protected abstract string Label { get; }
}
