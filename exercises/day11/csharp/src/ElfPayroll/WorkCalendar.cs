namespace ChristmasTown.Payroll;

public sealed class WorkCalendar
{
    private readonly double _weeklyLimit;

    private WorkCalendar(double weeklyLimit)
    {
        _weeklyLimit = weeklyLimit;
    }

    public static WorkCalendar Standard() => new(40);

    public static WorkCalendar Peak() => new(48);

    public static WorkCalendar Workshop() => new(double.MaxValue);

    public double HoursWorked(Elf elf) => Math.Min(elf.LoggedHours, _weeklyLimit);
}
