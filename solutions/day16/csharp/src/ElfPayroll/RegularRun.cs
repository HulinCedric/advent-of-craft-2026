namespace ChristmasTown.Payroll;

internal static class RegularRun
{
    public static Payout PayoutFor(Elf elf, Week week, Func<Elf, Week, Pay> regularPay) =>
        EveryRun.PayoutFor(elf, week)
        ?? NightRest.RefusalFor(elf, week)
        ?? WeeklyCap.RefusalFor(elf)
        ?? new Payout.Paid(regularPay(elf, week));
}
