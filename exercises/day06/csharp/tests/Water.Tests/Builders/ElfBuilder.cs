namespace Water.Tests.Builders;

public class ElfBuilder
{
    private Shift _shift = Shift.Day;

    public static ElfBuilder AnElf() => new();

    public ElfBuilder OnADayShift()
    {
        _shift = Shift.Day;
        return this;
    }

    public ElfBuilder OnANightShift()
    {
        _shift = Shift.Night;
        return this;
    }

    public Elf Build() => new("Pip", "Toy Assembly", Role.Craftsperson, _shift);
}