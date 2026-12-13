namespace ChristmasTown.Payroll.Setup;

public enum Shift
{
    Day,
    Night
}

internal sealed class ElfBuilder
{
    private double _baseRate = 12.00;
    private double _timesheet = 38;
    private double _rest = 14;
    private Shift _shift = Shift.Day;
    private bool _onCall;

    internal static ElfBuilder AnElf() => new();

    internal ElfBuilder AtBaseRate(double baseRate)
    {
        _baseRate = baseRate;
        return this;
    }

    internal ElfBuilder WithTimesheetOf(double hours)
    {
        _timesheet = hours;
        return this;
    }

    internal ElfBuilder WithRestOf(double hours)
    {
        _rest = hours;
        return this;
    }

    internal ElfBuilder On(Shift shift)
    {
        _shift = shift;
        return this;
    }

    internal ElfBuilder OnCall()
    {
        _onCall = true;
        return this;
    }

    public static implicit operator Elf(ElfBuilder elf) =>
        new("e01", "Pip", elf._baseRate, elf._timesheet, elf._rest, elf._shift == Shift.Night, elf._onCall);
}
