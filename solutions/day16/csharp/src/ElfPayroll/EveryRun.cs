namespace ChristmasTown.Payroll;

internal static class EveryRun
{
    public static Payout? PayoutFor(Elf elf, Week week) =>
        Contract.RefusalFor(elf)
        ?? OnCallPay.PayoutFor(elf, week);
}
