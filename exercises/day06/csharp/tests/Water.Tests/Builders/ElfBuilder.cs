namespace Water.Tests.Builders;

public class ElfBuilder
{
    private Shift _shift = Shift.Day;

    public static ElfBuilder AnElf() => new();

    public ElfBuilder OnTheDayShift() => OnThe(Shift.Day);

    public ElfBuilder OnTheNightShift() => OnThe(Shift.Night);

    public ElfBuilder OnThe(Shift shift)
    {
        _shift = shift;
        return this;
    }

    public Elf Build() => new("Pip", "Toy Assembly", Role.Craftsperson, _shift);
}
