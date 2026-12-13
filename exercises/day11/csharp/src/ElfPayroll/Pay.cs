namespace ChristmasTown.Payroll;

public record Pay(string ElfId, Week Week, double Amount, string Kind)
{
    public const string Regular = "REG";
    public const string Overtime = "OT";
    public const string OnCall = "ON-CALL";

    internal static Pay For(Elf elf, Week week, double hours, double rate, string kind) =>
        new(elf.Id, week, RoundedToTheCent(hours * rate), kind);

    private static double RoundedToTheCent(double amount) => Math.Floor(amount * 100.0 + 0.5) / 100.0;
}
