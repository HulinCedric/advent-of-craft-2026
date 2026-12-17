namespace ChristmasTown.Payroll;

internal static class NightRest
{
    private const double MinimumRestHours = 8;

    public static Payout? RefusalFor(Elf elf, Week week) =>
        week.HasChristmasEve() && elf.WorksNights && elf.RestHours < MinimumRestHours
            ? new Payout.Refused("Not enough night rest for " + elf.Id)
            : null;
}
