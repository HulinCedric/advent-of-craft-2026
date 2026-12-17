namespace ChristmasTown.Payroll;

internal static class OnCallPay
{
    private const double MinimumRestHours = 11;
    private const double DayMultiplier = 2.0;
    private const double NightMultiplier = 3.0;

    public static Payout? PayoutFor(Elf elf, Week week)
    {
        if (!(elf.OnCall && week.HasChristmasEve()))
        {
            return null;
        }
        if (elf.RestHours < MinimumRestHours)
        {
            return new Payout.Refused("Not enough rest for " + elf.Id);
        }
        return new Payout.Paid(OnCall(elf, week));
    }

    private static Pay OnCall(Elf elf, Week week)
    {
        var multiplier = elf.WorksNights ? NightMultiplier : DayMultiplier;
        return new Pay(elf.Id, week, elf.LoggedHours * elf.BaseRate * multiplier, "ON-CALL");
    }
}
