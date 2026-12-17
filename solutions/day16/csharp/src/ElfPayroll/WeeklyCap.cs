namespace ChristmasTown.Payroll;

internal static class WeeklyCap
{
    public const double Hours = 48;

    public static Payout? RefusalFor(Elf elf) =>
        elf.LoggedHours > Hours ? new Payout.Refused("Timesheet above weekly cap for " + elf.Id) : null;
}
