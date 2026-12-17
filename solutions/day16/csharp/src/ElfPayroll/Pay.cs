namespace ChristmasTown.Payroll;

public record Pay(string ElfId, Week Week, double Amount, string Kind)
{
    public double Amount { get; } = Math.Floor(Amount * 100.0 + 0.5) / 100.0;
}
