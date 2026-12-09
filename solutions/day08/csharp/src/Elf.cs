namespace ChristmasTown.LeakAlerts;

public record Elf(string Name, int Shift)
{
    private static readonly int[] NightShifts = [3, 4];

    public bool IsOnNightShift() => NightShifts.Contains(Shift);
}
